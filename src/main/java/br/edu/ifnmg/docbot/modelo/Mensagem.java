package br.edu.ifnmg.docbot.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Uma fala da conversa: do usuário, do assistente ou do sistema (as instruções para o modelo). */
public class Mensagem implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String PAPEL_USUARIO = "user";
    public static final String PAPEL_ASSISTENTE = "assistant";
    public static final String PAPEL_SISTEMA = "system";

    private int id;
    private int conversaId;
    private String papel;
    private String conteudo;
    private String fontes;
    private LocalDateTime criadaEm;

    public Mensagem() {
    }

    public Mensagem(String papel, String conteudo) {
        this.papel = papel;
        this.conteudo = conteudo;
        this.criadaEm = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getConversaId() {
        return conversaId;
    }

    public void setConversaId(int conversaId) {
        this.conversaId = conversaId;
    }

    /** "user", "assistant" ou "system": são os nomes que o Ollama espera. */
    public String getPapel() {
        return papel;
    }

    public void setPapel(String papel) {
        this.papel = papel;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }

    /** Ids dos trechos usados na resposta, separados por vírgula. */
    public String getFontes() {
        return fontes;
    }

    public void setFontes(String fontes) {
        this.fontes = fontes;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public void setCriadaEm(LocalDateTime criadaEm) {
        this.criadaEm = criadaEm;
    }

    @Override
    public String toString() {
        return "Mensagem{papel=" + papel + ", conteudo='" + conteudo + "'}";
    }
}
