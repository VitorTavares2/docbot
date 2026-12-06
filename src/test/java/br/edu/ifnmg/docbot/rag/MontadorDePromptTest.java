package br.edu.ifnmg.docbot.rag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.ifnmg.docbot.modelo.Mensagem;
import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.modelo.TrechoEncontrado;

class MontadorDePromptTest {

    private final MontadorDePrompt montador = new MontadorDePrompt();

    @Test
    void regrasVemPrimeiroEPerguntaPorUltimo() {
        List<Mensagem> mensagens = montador.montarMensagens("O que é herança?", criarTrechos(), new ArrayList<Mensagem>());

        assertEquals(2, mensagens.size());
        assertEquals(Mensagem.PAPEL_SISTEMA, mensagens.get(0).getPapel());
        assertTrue(mensagens.get(0).getConteudo().contains("SOMENTE"));
        assertEquals(Mensagem.PAPEL_USUARIO, mensagens.get(1).getPapel());
    }

    @Test
    void trechosVemNumeradosComDocumentoEPagina() {
        String texto = montador.montarPerguntaComTrechos("O que é herança?", criarTrechos());

        assertTrue(texto.contains("[1] (apostila.pdf, p. 3) Herança usa extends."));
        assertTrue(texto.contains("[2] (manual.txt, p. 1) Erro E1: reservatório vazio."));
        assertTrue(texto.endsWith("Pergunta: O que é herança?"));
    }

    private List<TrechoEncontrado> criarTrechos() {
        List<TrechoEncontrado> trechos = new ArrayList<>();
        trechos.add(new TrechoEncontrado(criarTrecho("apostila.pdf", 3, "Herança usa extends."), 0.9));
        trechos.add(new TrechoEncontrado(criarTrecho("manual.txt", 1, "Erro E1: reservatório vazio."), 0.2));
        return trechos;
    }

    private Trecho criarTrecho(String documento, int pagina, String texto) {
        Trecho trecho = new Trecho(pagina, 1, texto);
        trecho.setNomeDoDocumento(documento);
        return trecho;
    }
}
