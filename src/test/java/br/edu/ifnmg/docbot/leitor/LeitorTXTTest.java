package br.edu.ifnmg.docbot.leitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LeitorTXTTest {

    @TempDir
    File pastaTemporaria;

    @Test
    void leTextoComAcentosEmUtf8() throws IOException, LeituraException {
        File arquivo = criarArquivo("notas.txt", "Herança e polimorfismo", StandardCharsets.UTF_8);

        List<String> paginas = FabricaLeitor.criarLeitorPara(arquivo).extrairPaginas(arquivo);

        assertEquals(1, paginas.size());
        assertEquals("Herança e polimorfismo", paginas.get(0));
    }

    @Test
    void leTextoSalvoEmLatin1() throws IOException, LeituraException {
        File arquivo = criarArquivo("antigo.txt", "Encapsulação", StandardCharsets.ISO_8859_1);

        List<String> paginas = new LeitorTXT().extrairPaginas(arquivo);

        assertTrue(paginas.get(0).contains("Encapsulação"));
    }

    @Test
    void recusaTipoDeArquivoDesconhecido() {
        assertThrows(LeituraException.class, () -> FabricaLeitor.criarLeitorPara(new File("planilha.xlsx")));
    }

    private File criarArquivo(String nome, String conteudo, java.nio.charset.Charset codificacao) throws IOException {
        File arquivo = new File(pastaTemporaria, nome);
        Files.write(arquivo.toPath(), conteudo.getBytes(codificacao));
        return arquivo;
    }
}
