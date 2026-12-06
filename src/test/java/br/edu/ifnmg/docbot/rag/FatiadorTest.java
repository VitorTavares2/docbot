package br.edu.ifnmg.docbot.rag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.ifnmg.docbot.modelo.Trecho;

class FatiadorTest {

    private static final int TAMANHO = 800;
    private static final int SOBREPOSICAO = 100;

    private final Fatiador fatiador = new Fatiador();

    @Test
    void textoDeDoisMilCaracteresViraTresTrechos() {
        List<String> paginas = new ArrayList<>();
        paginas.add("a".repeat(2000));

        List<Trecho> trechos = fatiador.fatiar(paginas, TAMANHO, SOBREPOSICAO);

        assertEquals(3, trechos.size());
        for (Trecho trecho : trechos) {
            assertEquals(1, trecho.getPagina());
        }
    }

    @Test
    void cadaTrechoGuardaAPaginaDeOndeVeio() {
        List<String> paginas = new ArrayList<>();
        paginas.add("Texto da primeira página.");
        paginas.add("   ");
        paginas.add("Texto da terceira página.");

        List<Trecho> trechos = fatiador.fatiar(paginas, TAMANHO, SOBREPOSICAO);

        assertEquals(2, trechos.size());
        assertEquals(1, trechos.get(0).getPagina());
        assertEquals(3, trechos.get(1).getPagina());
    }

    @Test
    void naoCortaPalavraNoMeio() {
        List<String> paginas = new ArrayList<>();
        paginas.add("palavra ".repeat(250));

        List<Trecho> trechos = fatiador.fatiar(paginas, TAMANHO, SOBREPOSICAO);

        for (Trecho trecho : trechos) {
            assertTrue(trecho.getTexto().endsWith("palavra"), "Trecho cortado: " + trecho.getTexto());
        }
    }
}
