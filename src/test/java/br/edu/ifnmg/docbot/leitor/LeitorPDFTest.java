package br.edu.ifnmg.docbot.leitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Lê os PDFs de exemplo que vão junto no Git, na pasta documentos. */
class LeitorPDFTest {

    private final LeitorPDF leitor = new LeitorPDF();

    @Test
    void apostilaDePOOTemSeisPaginasEPolimorfismoNaQuarta() throws LeituraException {
        List<String> paginas = leitor.extrairPaginas(new File("documentos/apostila_poo_exemplo.pdf"));

        assertEquals(6, paginas.size());
        assertTrue(paginas.get(3).contains("Polimorfismo"));
    }

    @Test
    void apostilaDeEstruturasTemHashMapNaTerceiraPagina() throws LeituraException {
        List<String> paginas = leitor.extrairPaginas(new File("documentos/estruturas_de_dados_java.pdf"));

        assertEquals(4, paginas.size());
        assertTrue(paginas.get(2).contains("HashMap"));
    }

    @Test
    void arquivoQueNaoExisteLancaLeituraException() {
        assertThrows(LeituraException.class, () -> leitor.extrairPaginas(new File("documentos/nao_existe.pdf")));
    }

    @Test
    void fabricaEscolheOLeitorPelaExtensaoSemOlharMaiusculas() throws LeituraException {
        assertInstanceOf(LeitorPDF.class, FabricaLeitor.criarLeitorPara(new File("APOSTILA.PDF")));
        assertInstanceOf(LeitorTXT.class, FabricaLeitor.criarLeitorPara(new File("notas.Txt")));
        assertTrue(FabricaLeitor.ehSuportado(new File("manual.TXT")));
    }
}
