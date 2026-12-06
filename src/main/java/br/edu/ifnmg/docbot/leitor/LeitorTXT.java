package br.edu.ifnmg.docbot.leitor;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Lê um arquivo de texto. O arquivo inteiro conta como uma página só. */
public class LeitorTXT extends Leitor {

    @Override
    public List<String> extrairPaginas(File arquivo) throws LeituraException {
        verificarSeExiste(arquivo);
        String texto = lerTexto(arquivo);
        if (texto.isBlank()) {
            throw new LeituraException("O arquivo " + arquivo.getName() + " está vazio.");
        }
        List<String> paginas = new ArrayList<>();
        paginas.add(texto);
        return paginas;
    }

    private String lerTexto(File arquivo) throws LeituraException {
        try {
            return Files.readString(arquivo.toPath(), StandardCharsets.UTF_8);
        } catch (MalformedInputException erro) {
            // Não é UTF-8: o Bloco de Notas antigo do Windows grava em Latin-1.
            return lerComoLatin1(arquivo);
        } catch (IOException erro) {
            throw new LeituraException("Não consegui ler o arquivo " + arquivo.getName() + ".", erro);
        }
    }

    private String lerComoLatin1(File arquivo) throws LeituraException {
        try {
            return Files.readString(arquivo.toPath(), StandardCharsets.ISO_8859_1);
        } catch (IOException erro) {
            throw new LeituraException("Não consegui ler o arquivo " + arquivo.getName() + ".", erro);
        }
    }
}
