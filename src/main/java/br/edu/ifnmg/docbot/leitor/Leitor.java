package br.edu.ifnmg.docbot.leitor;

import java.io.File;
import java.util.List;

/** Base de todos os leitores: cada tipo de arquivo (PDF, TXT) sabe tirar o texto do seu jeito. */
public abstract class Leitor {

    /** Devolve o texto de cada página do arquivo, na ordem. */
    public abstract List<String> extrairPaginas(File arquivo) throws LeituraException;

    /** Junta todas as páginas em um texto só. */
    public String extrairTexto(File arquivo) throws LeituraException {
        return String.join("\n", extrairPaginas(arquivo));
    }

    /** Usado pelas subclasses antes de abrir o arquivo, para dar uma mensagem clara. */
    protected void verificarSeExiste(File arquivo) throws LeituraException {
        if (!arquivo.isFile()) {
            throw new LeituraException("O arquivo " + arquivo.getPath() + " não foi encontrado. Ele pode ter sido apagado ou movido.");
        }
    }
}
