package br.edu.ifnmg.docbot.rag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SimilaridadeTest {

    private static final double TOLERANCIA = 0.001;

    @Test
    void vetoresParecidosDaoPontuacaoAlta() {
        double[] vetorA = {1, 2, 0};
        double[] vetorB = {2, 3, 1};
        assertEquals(0.956, Similaridade.calcularCosseno(vetorA, vetorB), TOLERANCIA);
    }

    @Test
    void vetoresDiferentesDaoPontuacaoBaixa() {
        double[] vetorA = {1, 2, 0};
        double[] vetorB = {0, 1, 4};
        assertEquals(0.217, Similaridade.calcularCosseno(vetorA, vetorB), TOLERANCIA);
    }

    @Test
    void vetoresIguaisDaoUm() {
        double[] vetor = {3, 4, 5};
        assertEquals(1.0, Similaridade.calcularCosseno(vetor, vetor), TOLERANCIA);
    }

    @Test
    void vetorZeradoDaZero() {
        double[] vetorZerado = {0, 0, 0};
        double[] outroVetor = {1, 2, 3};
        assertEquals(0.0, Similaridade.calcularCosseno(vetorZerado, outroVetor), TOLERANCIA);
    }
}
