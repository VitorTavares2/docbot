package br.edu.ifnmg.docbot.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TrechoEncontradoTest {

    @Test
    void fonteMostraDocumentoPaginaENotaComVirgula() {
        Trecho trecho = new Trecho(4, 2, "Polimorfismo é...");
        trecho.setNomeDoDocumento("apostila_poo_exemplo.pdf");

        TrechoEncontrado encontrado = new TrechoEncontrado(trecho, 0.7712);

        assertEquals("apostila_poo_exemplo.pdf, p. 4 (0,77)", encontrado.descreverFonte());
        assertEquals(encontrado.descreverFonte(), encontrado.toString());
    }
}
