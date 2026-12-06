package br.edu.ifnmg.docbot.modelo;

import java.util.ArrayList;
import java.util.List;

/** O que o DocBot devolve para uma pergunta: o texto da resposta e os trechos que ele usou. */
public class RespostaDoBot {

    private String texto;
    private List<TrechoEncontrado> fontes;

    public RespostaDoBot() {
        this.fontes = new ArrayList<>();
    }

    public RespostaDoBot(String texto, List<TrechoEncontrado> fontes) {
        this.texto = texto;
        this.fontes = fontes;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public List<TrechoEncontrado> getFontes() {
        return fontes;
    }

    public void setFontes(List<TrechoEncontrado> fontes) {
        this.fontes = fontes;
    }

    @Override
    public String toString() {
        return "RespostaDoBot{texto='" + texto + "', fontes=" + fontes.size() + "}";
    }
}
