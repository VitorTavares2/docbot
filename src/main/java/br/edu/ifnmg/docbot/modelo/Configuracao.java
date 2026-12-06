package br.edu.ifnmg.docbot.modelo;

/** Opções do DocBot: onde está o Ollama, quais modelos usar e o tamanho dos trechos. */
public class Configuracao {

    public static final String ENDERECO_OLLAMA_PADRAO = "http://localhost:11434";
    public static final String MODELO_EMBEDDING_PADRAO = "nomic-embed-text";
    public static final String MODELO_CHAT_PADRAO = "llama3.2";
    public static final int TAMANHO_DO_TRECHO_PADRAO = 800;
    public static final int SOBREPOSICAO_PADRAO = 100;
    public static final int QUANTIDADE_DE_TRECHOS_NA_BUSCA_PADRAO = 4;

    private String enderecoOllama;
    private String modeloEmbedding;
    private String modeloChat;
    private int tamanhoDoTrecho;
    private int sobreposicao;
    private int quantidadeDeTrechosNaBusca;

    /** Cria a configuração com os valores padrão. */
    public Configuracao() {
        this.enderecoOllama = ENDERECO_OLLAMA_PADRAO;
        this.modeloEmbedding = MODELO_EMBEDDING_PADRAO;
        this.modeloChat = MODELO_CHAT_PADRAO;
        this.tamanhoDoTrecho = TAMANHO_DO_TRECHO_PADRAO;
        this.sobreposicao = SOBREPOSICAO_PADRAO;
        this.quantidadeDeTrechosNaBusca = QUANTIDADE_DE_TRECHOS_NA_BUSCA_PADRAO;
    }

    /** Cria a configuração com outro Ollama ou outros modelos; o resto fica no padrão. */
    public Configuracao(String enderecoOllama, String modeloEmbedding, String modeloChat) {
        this();
        this.enderecoOllama = enderecoOllama;
        this.modeloEmbedding = modeloEmbedding;
        this.modeloChat = modeloChat;
    }

    public String getEnderecoOllama() {
        return enderecoOllama;
    }

    public void setEnderecoOllama(String enderecoOllama) {
        this.enderecoOllama = enderecoOllama;
    }

    public String getModeloEmbedding() {
        return modeloEmbedding;
    }

    public void setModeloEmbedding(String modeloEmbedding) {
        this.modeloEmbedding = modeloEmbedding;
    }

    public String getModeloChat() {
        return modeloChat;
    }

    public void setModeloChat(String modeloChat) {
        this.modeloChat = modeloChat;
    }

    public int getTamanhoDoTrecho() {
        return tamanhoDoTrecho;
    }

    public void setTamanhoDoTrecho(int tamanhoDoTrecho) {
        this.tamanhoDoTrecho = tamanhoDoTrecho;
    }

    public int getSobreposicao() {
        return sobreposicao;
    }

    public void setSobreposicao(int sobreposicao) {
        this.sobreposicao = sobreposicao;
    }

    public int getQuantidadeDeTrechosNaBusca() {
        return quantidadeDeTrechosNaBusca;
    }

    public void setQuantidadeDeTrechosNaBusca(int quantidadeDeTrechosNaBusca) {
        this.quantidadeDeTrechosNaBusca = quantidadeDeTrechosNaBusca;
    }

    @Override
    public String toString() {
        return "Configuracao{ollama=" + enderecoOllama + ", embedding=" + modeloEmbedding
                + ", chat=" + modeloChat + ", trecho=" + tamanhoDoTrecho
                + ", sobreposicao=" + sobreposicao + ", busca=" + quantidadeDeTrechosNaBusca + "}";
    }
}
