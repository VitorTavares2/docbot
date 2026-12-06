package br.edu.ifnmg.docbot.rag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.modelo.TrechoEncontrado;

class BuscadorTest {

    private final Buscador buscador = new Buscador();

    @Test
    void devolveOTrechoMaisParecidoPrimeiro() {
        List<Trecho> trechos = new ArrayList<>();
        trechos.add(criarTrecho("sobre gatos", new double[] {0, 1, 0}));
        trechos.add(criarTrecho("sobre polimorfismo", new double[] {1, 0.1, 0}));
        trechos.add(criarTrecho("sobre receitas", new double[] {0, 0, 1}));
        double[] embeddingDaPergunta = {1, 0, 0};

        List<TrechoEncontrado> encontrados = buscador.buscarTrechosMaisParecidos(embeddingDaPergunta, trechos, 2);

        assertEquals(2, encontrados.size());
        assertEquals("sobre polimorfismo", encontrados.get(0).getTrecho().getTexto());
    }

    @Test
    void naoQuebraSePedirMaisTrechosDoQueExistem() {
        List<Trecho> trechos = new ArrayList<>();
        trechos.add(criarTrecho("único trecho", new double[] {1, 0, 0}));

        List<TrechoEncontrado> encontrados = buscador.buscarTrechosMaisParecidos(new double[] {1, 0, 0}, trechos, 4);

        assertEquals(1, encontrados.size());
    }

    private Trecho criarTrecho(String texto, double[] embedding) {
        Trecho trecho = new Trecho(1, 1, texto);
        trecho.setEmbedding(embedding);
        return trecho;
    }
}
