package br.edu.ifnmg.docbot.modelo;

/** Um pedaço do texto de um documento, com a página de onde saiu e o seu embedding. */
public class Trecho {

    private static final int TAMANHO_DA_PREVIA = 40;

    private int id;
    private int documentoId;
    private String nomeDoDocumento;
    private int pagina;
    private int ordem;
    private String texto;
    private double[] embedding;

    public Trecho() {
    }

    public Trecho(int pagina, int ordem, String texto) {
        this.pagina = pagina;
        this.ordem = ordem;
        this.texto = texto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDocumentoId() {
        return documentoId;
    }

    public void setDocumentoId(int documentoId) {
        this.documentoId = documentoId;
    }

    /** Nome do arquivo de origem. Não fica na tabela trecho: vem do JOIN com documento. */
    public String getNomeDoDocumento() {
        return nomeDoDocumento;
    }

    public void setNomeDoDocumento(String nomeDoDocumento) {
        this.nomeDoDocumento = nomeDoDocumento;
    }

    public int getPagina() {
        return pagina;
    }

    public void setPagina(int pagina) {
        this.pagina = pagina;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public double[] getEmbedding() {
        return embedding;
    }

    public void setEmbedding(double[] embedding) {
        this.embedding = embedding;
    }

    @Override
    public String toString() {
        return "Trecho{pagina=" + pagina + ", ordem=" + ordem + ", texto='" + criarPrevia() + "'}";
    }

    private String criarPrevia() {
        if (texto == null || texto.length() <= TAMANHO_DA_PREVIA) {
            return texto;
        }
        return texto.substring(0, TAMANHO_DA_PREVIA) + "...";
    }
}
