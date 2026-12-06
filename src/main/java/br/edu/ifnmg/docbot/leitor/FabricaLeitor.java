package br.edu.ifnmg.docbot.leitor;

import java.io.File;
import java.util.Locale;

/** Escolhe o leitor certo pela extensão do arquivo. */
public final class FabricaLeitor {

    private FabricaLeitor() {
    }

    /** Diz se o DocBot sabe ler este arquivo (PDF ou TXT). */
    public static boolean ehSuportado(File arquivo) {
        String nome = arquivo.getName().toLowerCase(Locale.ROOT);
        return nome.endsWith(".pdf") || nome.endsWith(".txt");
    }

    public static Leitor criarLeitorPara(File arquivo) throws LeituraException {
        String nome = arquivo.getName().toLowerCase(Locale.ROOT);
        if (nome.endsWith(".pdf")) {
            return new LeitorPDF();
        }
        if (nome.endsWith(".txt")) {
            return new LeitorTXT();
        }
        throw new LeituraException("Tipo de arquivo não suportado. Use PDF ou TXT.");
    }
}
