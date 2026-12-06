package br.edu.ifnmg.docbot.leitor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/** Lê o texto de um PDF página por página, usando o Apache PDFBox. */
public class LeitorPDF extends Leitor {

    /**
     * O PDFBox escreve avisos técnicos no terminal (cache de fontes, fonte sem acento mapeado).
     * Para o usuário eles só atrapalham, então mostramos apenas erros graves.
     */
    private static final Logger LOG_DO_PDFBOX = Logger.getLogger("org.apache.pdfbox");

    static {
        LOG_DO_PDFBOX.setLevel(Level.SEVERE);
    }

    @Override
    public List<String> extrairPaginas(File arquivo) throws LeituraException {
        verificarSeExiste(arquivo);
        List<String> paginas;
        try (PDDocument documentoPdf = Loader.loadPDF(arquivo)) {
            paginas = lerTodasAsPaginas(documentoPdf);
        } catch (IOException erro) {
            throw new LeituraException("Não consegui abrir o PDF " + arquivo.getName()
                    + ". Ele pode estar corrompido ou protegido por senha.", erro);
        }
        verificarSeTemTexto(paginas);
        return paginas;
    }

    private List<String> lerTodasAsPaginas(PDDocument documentoPdf) throws IOException {
        PDFTextStripper extratorDeTexto = new PDFTextStripper();
        List<String> paginas = new ArrayList<>();
        int totalDePaginas = documentoPdf.getNumberOfPages();
        for (int numeroDaPagina = 1; numeroDaPagina <= totalDePaginas; numeroDaPagina++) {
            // Início e fim na mesma página: o PDFBox devolve só o texto dela.
            extratorDeTexto.setStartPage(numeroDaPagina);
            extratorDeTexto.setEndPage(numeroDaPagina);
            paginas.add(extratorDeTexto.getText(documentoPdf));
        }
        return paginas;
    }

    private void verificarSeTemTexto(List<String> paginas) throws LeituraException {
        for (String pagina : paginas) {
            if (!pagina.isBlank()) {
                return;
            }
        }
        throw new LeituraException("Este PDF não tem texto. Ele pode ser escaneado (só imagem).");
    }
}
