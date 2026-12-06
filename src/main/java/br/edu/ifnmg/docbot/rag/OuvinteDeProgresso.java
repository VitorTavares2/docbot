package br.edu.ifnmg.docbot.rag;

/** Quem quer acompanhar a indexação (por exemplo, a barra de progresso da tela) implementa esta interface. */
public interface OuvinteDeProgresso {

    /** Avisa o que está sendo feito e quanto já foi feito, por exemplo: "apostila.pdf", 3 de 7. */
    void avisarProgresso(String mensagem, int feitos, int total);
}
