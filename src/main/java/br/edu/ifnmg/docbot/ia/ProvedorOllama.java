package br.edu.ifnmg.docbot.ia;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import br.edu.ifnmg.docbot.modelo.Configuracao;
import br.edu.ifnmg.docbot.modelo.Mensagem;

/** Fala com o Ollama rodando no próprio PC, pela API HTTP dele. */
public class ProvedorOllama implements ProvedorLLM {

    private static final int SEGUNDOS_PARA_CONECTAR = 5;
    /** Modelos locais podem ser lentos sem placa de vídeo, então a espera é longa. */
    private static final int SEGUNDOS_PARA_RESPONDER = 120;
    private static final int STATUS_OK = 200;
    private static final int STATUS_NAO_ENCONTRADO = 404;

    private final Configuracao configuracao;
    private final HttpClient clienteHttp;

    public ProvedorOllama(Configuracao configuracao) {
        this.configuracao = configuracao;
        this.clienteHttp = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(SEGUNDOS_PARA_CONECTAR))
                .build();
    }

    @Override
    public double[] gerarEmbedding(String texto) throws ProvedorIndisponivelException {
        String modelo = configuracao.getModeloEmbedding();
        String resposta = enviarPost("/api/embed", montarCorpoDoEmbedding(texto), modelo);
        return lerEmbeddingDaResposta(resposta);
    }

    @Override
    public String conversar(List<Mensagem> mensagens) throws ProvedorIndisponivelException {
        String modelo = configuracao.getModeloChat();
        String resposta = enviarPost("/api/chat", montarCorpoDoChat(mensagens), modelo);
        return lerTextoDaResposta(resposta);
    }

    @Override
    public boolean estaDisponivel() {
        try {
            enviarGet("/api/tags");
            return true;
        } catch (ProvedorIndisponivelException erro) {
            return false;
        }
    }

    @Override
    public List<String> listarModelosInstalados() throws ProvedorIndisponivelException {
        JsonArray modelos = lerJson(enviarGet("/api/tags")).getAsJsonArray("models");
        List<String> nomesDosModelos = new ArrayList<>();
        for (JsonElement modelo : modelos) {
            nomesDosModelos.add(modelo.getAsJsonObject().get("name").getAsString());
        }
        return nomesDosModelos;
    }

    @Override
    public String getNome() {
        return "Ollama";
    }

    // ---------- Montar o corpo dos pedidos ----------

    private String montarCorpoDoEmbedding(String texto) {
        JsonObject corpo = new JsonObject();
        corpo.addProperty("model", configuracao.getModeloEmbedding());
        corpo.addProperty("input", texto);
        return corpo.toString();
    }

    private String montarCorpoDoChat(List<Mensagem> mensagens) {
        JsonArray listaDeMensagens = new JsonArray();
        for (Mensagem mensagem : mensagens) {
            listaDeMensagens.add(converterMensagemEmJson(mensagem));
        }
        JsonObject corpo = new JsonObject();
        corpo.addProperty("model", configuracao.getModeloChat());
        corpo.add("messages", listaDeMensagens);
        // Sem stream, o Ollama devolve a resposta inteira de uma vez só.
        corpo.addProperty("stream", false);
        return corpo.toString();
    }

    private JsonObject converterMensagemEmJson(Mensagem mensagem) {
        JsonObject mensagemJson = new JsonObject();
        mensagemJson.addProperty("role", mensagem.getPapel());
        mensagemJson.addProperty("content", mensagem.getConteudo());
        return mensagemJson;
    }

    // ---------- Enviar os pedidos ----------

    private String enviarPost(String caminho, String corpoJson, String nomeDoModelo) throws ProvedorIndisponivelException {
        HttpRequest requisicao = HttpRequest.newBuilder(montarEndereco(caminho))
                .timeout(Duration.ofSeconds(SEGUNDOS_PARA_RESPONDER))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpoJson, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> resposta = enviar(requisicao);
        verificarModeloInstalado(resposta, nomeDoModelo);
        verificarStatus(resposta);
        return resposta.body();
    }

    private String enviarGet(String caminho) throws ProvedorIndisponivelException {
        HttpRequest requisicao = HttpRequest.newBuilder(montarEndereco(caminho))
                .timeout(Duration.ofSeconds(SEGUNDOS_PARA_CONECTAR))
                .GET()
                .build();
        HttpResponse<String> resposta = enviar(requisicao);
        verificarStatus(resposta);
        return resposta.body();
    }

    private URI montarEndereco(String caminho) throws ProvedorIndisponivelException {
        String endereco = configuracao.getEnderecoOllama();
        if (endereco.endsWith("/")) {
            endereco = endereco.substring(0, endereco.length() - 1);
        }
        try {
            return URI.create(endereco + caminho);
        } catch (IllegalArgumentException erro) {
            throw new ProvedorIndisponivelException("O endereço do Ollama está errado: " + endereco, erro);
        }
    }

    private HttpResponse<String> enviar(HttpRequest requisicao) throws ProvedorIndisponivelException {
        try {
            return clienteHttp.send(requisicao, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpConnectTimeoutException erro) {
            throw criarErroDeOllamaDesligado(erro);
        } catch (HttpTimeoutException erro) {
            throw new ProvedorIndisponivelException("O Ollama demorou demais para responder. "
                    + "Tente de novo ou escolha um modelo mais leve nas configurações.", erro);
        } catch (IOException erro) {
            throw criarErroDeOllamaDesligado(erro);
        } catch (InterruptedException erro) {
            // Mantém o aviso de interrupção para quem pediu o cancelamento (ex.: botão Cancelar).
            Thread.currentThread().interrupt();
            throw new ProvedorIndisponivelException("A operação foi cancelada.", erro);
        }
    }

    private ProvedorIndisponivelException criarErroDeOllamaDesligado(IOException causa) {
        return new ProvedorIndisponivelException("Não consegui falar com o Ollama em "
                + configuracao.getEnderecoOllama() + ". Ele está aberto?", causa);
    }

    // ---------- Conferir e ler as respostas ----------

    private void verificarModeloInstalado(HttpResponse<String> resposta, String nomeDoModelo) throws ProvedorIndisponivelException {
        boolean modeloNaoEncontrado = resposta.statusCode() == STATUS_NAO_ENCONTRADO
                && resposta.body().contains("not found");
        if (modeloNaoEncontrado) {
            throw new ProvedorIndisponivelException("O modelo " + nomeDoModelo
                    + " não está instalado. Rode: ollama pull " + nomeDoModelo);
        }
    }

    private void verificarStatus(HttpResponse<String> resposta) throws ProvedorIndisponivelException {
        if (resposta.statusCode() != STATUS_OK) {
            throw new ProvedorIndisponivelException("O Ollama respondeu com erro "
                    + resposta.statusCode() + ": " + resposta.body());
        }
    }

    private double[] lerEmbeddingDaResposta(String respostaJson) throws ProvedorIndisponivelException {
        JsonArray embeddings = lerJson(respostaJson).getAsJsonArray("embeddings");
        if (embeddings == null || embeddings.isEmpty()) {
            throw new ProvedorIndisponivelException("O Ollama não devolveu o embedding. Confira o modelo "
                    + configuracao.getModeloEmbedding() + ".");
        }
        JsonArray numeros = embeddings.get(0).getAsJsonArray();
        double[] embedding = new double[numeros.size()];
        for (int i = 0; i < numeros.size(); i++) {
            embedding[i] = numeros.get(i).getAsDouble();
        }
        return embedding;
    }

    private String lerTextoDaResposta(String respostaJson) throws ProvedorIndisponivelException {
        JsonObject mensagem = lerJson(respostaJson).getAsJsonObject("message");
        if (mensagem == null || !mensagem.has("content")) {
            throw new ProvedorIndisponivelException("O Ollama respondeu num formato inesperado.");
        }
        return mensagem.get("content").getAsString().trim();
    }

    private JsonObject lerJson(String textoJson) throws ProvedorIndisponivelException {
        try {
            return JsonParser.parseString(textoJson).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException erro) {
            throw new ProvedorIndisponivelException("O Ollama respondeu num formato inesperado.", erro);
        }
    }
}
