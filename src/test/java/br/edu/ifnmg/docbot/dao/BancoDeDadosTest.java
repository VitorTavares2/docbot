package br.edu.ifnmg.docbot.dao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.edu.ifnmg.docbot.modelo.Documento;
import br.edu.ifnmg.docbot.modelo.Trecho;

/** Usa um banco novo numa pasta temporária em cada teste. */
class BancoDeDadosTest {

    @TempDir
    File pastaTemporaria;

    private DocumentoDAO documentoDAO;
    private TrechoDAO trechoDAO;

    @BeforeEach
    void criarBanco() {
        ConexaoSQLite conexao = new ConexaoSQLite(new File(pastaTemporaria, "teste.db").getPath());
        new CriadorDeTabelas(conexao).criarSeNaoExistirem();
        documentoDAO = new DocumentoDAO(conexao);
        trechoDAO = new TrechoDAO(conexao);
    }

    @Test
    void trechosVoltamDoBancoComEmbeddingENomeDoDocumento() {
        Documento documento = new Documento("apostila.pdf", 2, "100-1");
        documentoDAO.inserir(documento);
        trechoDAO.inserirVarios(documento.getId(), criarTrechos());

        List<Trecho> trechos = trechoDAO.listarTodos();

        assertEquals(2, trechos.size());
        assertEquals("apostila.pdf", trechos.get(0).getNomeDoDocumento());
        assertEquals(2, trechos.get(1).getPagina());
        assertArrayEquals(new double[] {0.5, 0.25}, trechos.get(1).getEmbedding());
        assertEquals(2, documentoDAO.buscarPorNome("apostila.pdf").getQuantidadeDeTrechos());
    }

    @Test
    void excluirDocumentoApagaOsTrechosJunto() {
        Documento documento = new Documento("apostila.pdf", 2, "100-1");
        documentoDAO.inserir(documento);
        trechoDAO.inserirVarios(documento.getId(), criarTrechos());

        documentoDAO.excluir(documento.getId());

        assertTrue(trechoDAO.listarTodos().isEmpty());
        assertNull(documentoDAO.buscarPorNome("apostila.pdf"));
    }

    private List<Trecho> criarTrechos() {
        Trecho primeiro = new Trecho(1, 1, "texto da página um");
        primeiro.setEmbedding(new double[] {1, 0});
        Trecho segundo = new Trecho(2, 2, "texto da página dois");
        segundo.setEmbedding(new double[] {0.5, 0.25});
        List<Trecho> trechos = new ArrayList<>();
        trechos.add(primeiro);
        trechos.add(segundo);
        return trechos;
    }
}
