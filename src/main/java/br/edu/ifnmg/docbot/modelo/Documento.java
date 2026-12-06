package br.edu.ifnmg.docbot.modelo;

/** Um arquivo da pasta de documentos (PDF ou TXT) que já foi lido e dividido em trechos. */
public class Documento {

    private int id;
    private String nome;
    private int paginas;
    private int quantidadeDeTrechos;
    private String assinatura;

    public Documento() {
    }

    public Documento(String nome, int paginas, String assinatura) {
        this.nome = nome;
        this.paginas = paginas;
        this.assinatura = assinatura;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        this.paginas = paginas;
    }

    /** Não fica na tabela documento: é contado na hora da consulta. */
    public int getQuantidadeDeTrechos() {
        return quantidadeDeTrechos;
    }

    public void setQuantidadeDeTrechos(int quantidadeDeTrechos) {
        this.quantidadeDeTrechos = quantidadeDeTrechos;
    }

    /** Tamanho e data do arquivo. Se mudar, o arquivo foi alterado e precisa ser lido de novo. */
    public String getAssinatura() {
        return assinatura;
    }

    public void setAssinatura(String assinatura) {
        this.assinatura = assinatura;
    }

    /** Texto mostrado na lista da tela, por exemplo: "apostila.pdf (6 p., 7 trechos)". */
    @Override
    public String toString() {
        return nome + " (" + paginas + " p., " + quantidadeDeTrechos + " trechos)";
    }
}
