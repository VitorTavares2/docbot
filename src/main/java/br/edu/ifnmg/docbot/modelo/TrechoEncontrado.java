package br.edu.ifnmg.docbot.modelo;

import java.util.Locale;

/** Um trecho que apareceu na busca, junto com o quanto ele se parece com a pergunta. */
public class TrechoEncontrado {

    /** Fixo em português para a pontuação sair com vírgula (0,87) em qualquer PC. */
    private static final Locale PORTUGUES_DO_BRASIL = Locale.forLanguageTag("pt-BR");

    private Trecho trecho;
    private double pontuacao;

    public TrechoEncontrado() {
    }

    public TrechoEncontrado(Trecho trecho, double pontuacao) {
        this.trecho = trecho;
        this.pontuacao = pontuacao;
    }

    public Trecho getTrecho() {
        return trecho;
    }

    public void setTrecho(Trecho trecho) {
        this.trecho = trecho;
    }

    /** Similaridade de cosseno com a pergunta: quanto mais perto de 1, mais parecido. */
    public double getPontuacao() {
        return pontuacao;
    }

    public void setPontuacao(double pontuacao) {
        this.pontuacao = pontuacao;
    }

    /** Texto curto para mostrar ao usuário, por exemplo: "Apostila_POO.pdf, p. 12 (0,87)". */
    public String descreverFonte() {
        return String.format(PORTUGUES_DO_BRASIL, "%s, p. %d (%.2f)",
                trecho.getNomeDoDocumento(), trecho.getPagina(), pontuacao);
    }

    @Override
    public String toString() {
        return "TrechoEncontrado{" + descreverFonte() + "}";
    }
}
