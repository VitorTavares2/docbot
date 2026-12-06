package br.edu.ifnmg.docbot.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ConversorDeVetorTest {

    @Test
    void idaEVoltaDevolveOMesmoVetor() {
        double[] vetor = {0.016, -0.17, 3.5, 0, 1e-9};

        double[] devolvido = ConversorDeVetor.paraVetor(ConversorDeVetor.paraBytes(vetor));

        assertArrayEquals(vetor, devolvido);
    }

    @Test
    void cadaNumeroOcupaOitoBytes() {
        assertEquals(768 * 8, ConversorDeVetor.paraBytes(new double[768]).length);
    }
}
