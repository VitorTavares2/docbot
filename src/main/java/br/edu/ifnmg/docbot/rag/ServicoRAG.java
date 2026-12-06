package br.edu.ifnmg.docbot.rag;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import br.edu.ifnmg.docbot.dao.ConexaoSQLite;
import br.edu.ifnmg.docbot.dao.CriadorDeTabelas;
import br.edu.ifnmg.docbot.dao.DocumentoDAO;
import br.edu.ifnmg.docbot.dao.TrechoDAO;
import br.edu.ifnmg.docbot.ia.ProvedorIndisponivelException;
import br.edu.ifnmg.docbot.ia.ProvedorLLM;
import br.edu.ifnmg.docbot.ia.ProvedorOllama;
import br.edu.ifnmg.docbot.leitor.FabricaLeitor;
import br.edu.ifnmg.docbot.leitor.LeituraException;
import br.edu.ifnmg.docbot.modelo.Configuracao;
import br.edu.ifnmg.docbot.modelo.Documento;
import br.edu.ifnmg.docbot.modelo.Mensagem;
import br.edu.ifnmg.docbot.modelo.RespostaDoBot;
import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.modelo.TrechoEncontrado;

/**
 * Junta todas as partes do RAG: lê a pasta de documentos, indexa o que é novo
 * e responde perguntas usando os trechos guardados no banco.
 */
public class ServicoRAG {

    public static final String PASTA_PADRAO = "documentos";

    private final Configuracao configuracao;
    private final ProvedorLLM provedor;
    private final DocumentoDAO documentoDAO;
    private final TrechoDAO trechoDAO;
    private final File pastaDosDocumentos;
    private final Fatiador fatiador = new Fatiador();
    private final Buscador buscador = new Buscador();
    private final MontadorDePrompt montadorDePrompt = new MontadorDePrompt();

    /** Usa o Ollama como IA e cria as tabelas do banco, se ainda não existirem. */
    public ServicoRAG(Configuracao configuracao, ConexaoSQLite conexao, File pastaDosDocumentos) {
        this(configuracao, conexao, pastaDosDocumentos, new ProvedorOllama(configuracao));
    }

    /** Recebe a IA pronta: qualquer classe que implemente ProvedorLLM serve (os testes usam uma IA falsa). */
    public ServicoRAG(Configuracao configuracao, ConexaoSQLite conexao, File pastaDosDocumentos, ProvedorLLM provedor) {
        this.configuracao = configuracao;
        this.provedor = provedor;
        this.documentoDAO = new DocumentoDAO(conexao);
        this.trechoDAO = new TrechoDAO(conexao);
        this.pastaDosDocumentos = pastaDosDocumentos;
        new CriadorDeTabelas(conexao).criarSeNaoExistirem();
    }

    public boolean ollamaEstaLigado() {
        return provedor.estaDisponivel();
    }

    public List<Documento> listarDocumentos() {
        return documentoDAO.listarTodos();
    }

    public File getPastaDosDocumentos() {
        return pastaDosDocumentos;
    }

    /**
     * Deixa o banco igual à pasta: indexa arquivos novos ou alterados e apaga os que sumiram.
     * Devolve os erros de cada arquivo; um arquivo com erro não impede os outros.
     */
    public List<String> sincronizarDocumentos(OuvinteDeProgresso ouvinte) {
        List<File> arquivos = listarArquivosDaPasta();
        removerDocumentosQueSumiram(arquivos);
        List<String> erros = new ArrayList<>();
        for (File arquivo : arquivos) {
            tentarIndexar(arquivo, ouvinte, erros);
        }
        return erros;
    }

    /** Busca os trechos mais parecidos com a pergunta e pede a resposta ao modelo de chat. */
    public RespostaDoBot perguntar(String pergunta) throws ProvedorIndisponivelException {
        List<Trecho> trechos = trechoDAO.listarTodos();
        if (trechos.isEmpty()) {
            return new RespostaDoBot("Ainda não há documentos indexados. Coloque PDFs ou TXTs na pasta "
                    + pastaDosDocumentos.getName() + " e clique em Atualizar documentos.", new ArrayList<TrechoEncontrado>());
        }
        double[] embeddingDaPergunta = provedor.gerarEmbedding(pergunta);
        List<TrechoEncontrado> encontrados = buscador.buscarTrechosMaisParecidos(
                embeddingDaPergunta, trechos, configuracao.getQuantidadeDeTrechosNaBusca());
        List<Mensagem> mensagens = montadorDePrompt.montarMensagens(pergunta, encontrados, new ArrayList<Mensagem>());
        return new RespostaDoBot(provedor.conversar(mensagens), encontrados);
    }

    // ---------- Sincronizar a pasta ----------

    private List<File> listarArquivosDaPasta() {
        pastaDosDocumentos.mkdirs();
        File[] todosOsArquivos = pastaDosDocumentos.listFiles();
        List<File> arquivos = new ArrayList<>();
        if (todosOsArquivos == null) {
            return arquivos;
        }
        Arrays.sort(todosOsArquivos);
        for (File arquivo : todosOsArquivos) {
            if (arquivo.isFile() && FabricaLeitor.ehSuportado(arquivo)) {
                arquivos.add(arquivo);
            }
        }
        return arquivos;
    }

    private void removerDocumentosQueSumiram(List<File> arquivos) {
        List<String> nomesNaPasta = new ArrayList<>();
        for (File arquivo : arquivos) {
            nomesNaPasta.add(arquivo.getName());
        }
        for (Documento documento : documentoDAO.listarTodos()) {
            if (!nomesNaPasta.contains(documento.getNome())) {
                documentoDAO.excluir(documento.getId());
            }
        }
    }

    private void tentarIndexar(File arquivo, OuvinteDeProgresso ouvinte, List<String> erros) {
        try {
            indexarSePrecisar(arquivo, ouvinte);
        } catch (LeituraException | ProvedorIndisponivelException erro) {
            erros.add(arquivo.getName() + ": " + erro.getMessage());
        }
    }

    /** Pula o arquivo se ele já está no banco e não mudou desde a última vez. */
    private void indexarSePrecisar(File arquivo, OuvinteDeProgresso ouvinte)
            throws LeituraException, ProvedorIndisponivelException {
        String assinatura = calcularAssinatura(arquivo);
        Documento jaIndexado = documentoDAO.buscarPorNome(arquivo.getName());
        if (jaIndexado != null && estaAtualizado(jaIndexado, assinatura)) {
            return;
        }
        if (jaIndexado != null) {
            documentoDAO.excluir(jaIndexado.getId());
        }
        indexarArquivo(arquivo, assinatura, ouvinte);
    }

    private boolean estaAtualizado(Documento documento, String assinatura) {
        return assinatura.equals(documento.getAssinatura()) && documento.getQuantidadeDeTrechos() > 0;
    }

    /** Tamanho + data de modificação: muda sempre que o arquivo é salvo de novo. */
    private String calcularAssinatura(File arquivo) {
        return arquivo.length() + "-" + arquivo.lastModified();
    }

    private void indexarArquivo(File arquivo, String assinatura, OuvinteDeProgresso ouvinte)
            throws LeituraException, ProvedorIndisponivelException {
        List<String> paginas = FabricaLeitor.criarLeitorPara(arquivo).extrairPaginas(arquivo);
        List<Trecho> trechos = fatiador.fatiar(paginas, configuracao.getTamanhoDoTrecho(), configuracao.getSobreposicao());
        gerarEmbeddings(arquivo.getName(), trechos, ouvinte);
        // Só grava depois de todos os embeddings prontos: se o Ollama cair no meio, nada fica pela metade.
        Documento documento = new Documento(arquivo.getName(), paginas.size(), assinatura);
        documentoDAO.inserir(documento);
        trechoDAO.inserirVarios(documento.getId(), trechos);
    }

    private void gerarEmbeddings(String nomeDoDocumento, List<Trecho> trechos, OuvinteDeProgresso ouvinte)
            throws ProvedorIndisponivelException {
        for (int i = 0; i < trechos.size(); i++) {
            ouvinte.avisarProgresso("Lendo " + nomeDoDocumento, i, trechos.size());
            Trecho trecho = trechos.get(i);
            trecho.setNomeDoDocumento(nomeDoDocumento);
            trecho.setEmbedding(provedor.gerarEmbedding(trecho.getTexto()));
        }
        ouvinte.avisarProgresso("Lendo " + nomeDoDocumento, trechos.size(), trechos.size());
    }
}
