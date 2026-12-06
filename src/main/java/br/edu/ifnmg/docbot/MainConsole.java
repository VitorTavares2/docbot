package br.edu.ifnmg.docbot;

import java.io.Console;
import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import br.edu.ifnmg.docbot.ia.ProvedorIndisponivelException;
import br.edu.ifnmg.docbot.ia.ProvedorLLM;
import br.edu.ifnmg.docbot.ia.ProvedorOllama;
import br.edu.ifnmg.docbot.leitor.LeitorPDF;
import br.edu.ifnmg.docbot.leitor.LeituraException;
import br.edu.ifnmg.docbot.modelo.Configuracao;
import br.edu.ifnmg.docbot.modelo.Mensagem;
import br.edu.ifnmg.docbot.modelo.RespostaDoBot;
import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.modelo.TrechoEncontrado;
import br.edu.ifnmg.docbot.rag.Buscador;
import br.edu.ifnmg.docbot.rag.Fatiador;
import br.edu.ifnmg.docbot.rag.MontadorDePrompt;

/** Versão de console do DocBot: indexa um PDF na memória e responde perguntas sobre ele. */
public class MainConsole {

    private static final String COMANDO_PARA_SAIR = "sair";

    private final Configuracao configuracao = new Configuracao();
    private final ProvedorLLM provedor = new ProvedorOllama(configuracao);
    private final Fatiador fatiador = new Fatiador();
    private final Buscador buscador = new Buscador();
    private final MontadorDePrompt montadorDePrompt = new MontadorDePrompt();
    private final Scanner teclado = criarLeitorDoTeclado();
    private List<Trecho> trechosIndexados = new ArrayList<>();

    public static void main(String[] args) {
        new MainConsole().executar();
    }

    /** Confere o Ollama, indexa o PDF escolhido e responde perguntas até o usuário digitar "sair". */
    public void executar() {
        System.out.println("=== DocBot (console) ===");
        if (!provedor.estaDisponivel()) {
            System.out.println("O Ollama não está ligado. Abra o Ollama e tente de novo.");
            return;
        }
        try {
            indexarPdf(pedirCaminhoDoPdf());
            responderPerguntasAteSair();
        } catch (LeituraException | ProvedorIndisponivelException erro) {
            System.out.println("Erro: " + erro.getMessage());
        }
    }

    private File pedirCaminhoDoPdf() {
        while (true) {
            System.out.print("Caminho do PDF: ");
            File arquivo = new File(tirarAspas(teclado.nextLine().trim()));
            if (arquivo.isFile()) {
                return arquivo;
            }
            System.out.println("Não achei esse arquivo. Confira o caminho e tente de novo.");
        }
    }

    /** Ao arrastar o arquivo para o terminal, o caminho chega entre aspas. */
    private String tirarAspas(String caminho) {
        if (caminho.length() >= 2 && caminho.startsWith("\"") && caminho.endsWith("\"")) {
            return caminho.substring(1, caminho.length() - 1);
        }
        return caminho;
    }

    private void indexarPdf(File arquivo) throws LeituraException, ProvedorIndisponivelException {
        List<String> paginas = new LeitorPDF().extrairPaginas(arquivo);
        trechosIndexados = fatiador.fatiar(paginas, configuracao.getTamanhoDoTrecho(), configuracao.getSobreposicao());
        System.out.println("Li " + paginas.size() + " páginas e criei " + trechosIndexados.size() + " trechos.");
        gerarEmbeddings(arquivo.getName());
        System.out.println("Pronto! Pode perguntar.");
    }

    private void gerarEmbeddings(String nomeDoDocumento) throws ProvedorIndisponivelException {
        int total = trechosIndexados.size();
        for (int i = 0; i < total; i++) {
            Trecho trecho = trechosIndexados.get(i);
            trecho.setNomeDoDocumento(nomeDoDocumento);
            trecho.setEmbedding(provedor.gerarEmbedding(trecho.getTexto()));
            mostrarProgresso(i + 1, total);
        }
        System.out.println();
    }

    /** O \r volta para o começo da linha, então o número é atualizado no mesmo lugar. */
    private void mostrarProgresso(int feitos, int total) {
        System.out.print("\rGerando embeddings: trecho " + feitos + " de " + total);
    }

    private void responderPerguntasAteSair() {
        while (true) {
            System.out.print("\nSua pergunta (ou \"" + COMANDO_PARA_SAIR + "\"): ");
            String pergunta = teclado.nextLine().trim();
            if (pergunta.equalsIgnoreCase(COMANDO_PARA_SAIR)) {
                return;
            }
            if (!pergunta.isEmpty()) {
                tentarResponder(pergunta);
            }
        }
    }

    /** Um erro numa pergunta (ex.: Ollama demorou) não encerra o programa: a próxima pode dar certo. */
    private void tentarResponder(String pergunta) {
        try {
            mostrarResposta(responder(pergunta));
        } catch (ProvedorIndisponivelException erro) {
            System.out.println("Erro: " + erro.getMessage());
        }
    }

    private RespostaDoBot responder(String pergunta) throws ProvedorIndisponivelException {
        System.out.println("Pensando...");
        double[] embeddingDaPergunta = provedor.gerarEmbedding(pergunta);
        List<TrechoEncontrado> trechosParecidos = buscador.buscarTrechosMaisParecidos(
                embeddingDaPergunta, trechosIndexados, configuracao.getQuantidadeDeTrechosNaBusca());
        List<Mensagem> mensagens = montadorDePrompt.montarMensagens(pergunta, trechosParecidos, new ArrayList<Mensagem>());
        String textoDaResposta = provedor.conversar(mensagens);
        return new RespostaDoBot(textoDaResposta, trechosParecidos);
    }

    private void mostrarResposta(RespostaDoBot resposta) {
        System.out.println();
        System.out.println(resposta.getTexto());
        System.out.println();
        System.out.println("Fontes:");
        for (TrechoEncontrado fonte : resposta.getFontes()) {
            System.out.println("  - " + fonte.descreverFonte());
        }
    }

    /** O terminal do Windows não usa UTF-8; ler na codificação dele evita acentos quebrados na pergunta. */
    private static Scanner criarLeitorDoTeclado() {
        Console console = System.console();
        if (console == null) {
            return new Scanner(System.in, Charset.defaultCharset());
        }
        return new Scanner(System.in, console.charset());
    }
}
