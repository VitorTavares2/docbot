package br.edu.ifnmg.docbot.ui.tarefa;

import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import br.edu.ifnmg.docbot.ia.ProvedorIndisponivelException;
import br.edu.ifnmg.docbot.rag.OuvinteDeProgresso;
import br.edu.ifnmg.docbot.rag.ServicoRAG;
import br.edu.ifnmg.docbot.ui.TelaPrincipal;

/** Sincroniza a pasta de documentos fora da thread da tela e vai movendo a barra de progresso. */
public class AtualizarDocumentosWorker extends SwingWorker<List<String>, Void> implements OuvinteDeProgresso {

    private final ServicoRAG servicoRAG;
    private final TelaPrincipal tela;

    public AtualizarDocumentosWorker(ServicoRAG servicoRAG, TelaPrincipal tela) {
        this.servicoRAG = servicoRAG;
        this.tela = tela;
    }

    @Override
    protected List<String> doInBackground() throws Exception {
        if (!servicoRAG.ollamaEstaLigado()) {
            throw new ProvedorIndisponivelException("O Ollama não está ligado. Abra o Ollama (ou rode rodar.bat) e clique em Atualizar documentos.");
        }
        return servicoRAG.sincronizarDocumentos(this);
    }

    /** Chamado na thread do worker; a tela só pode ser mexida na thread dela, por isso o invokeLater. */
    @Override
    public void avisarProgresso(String mensagem, int feitos, int total) {
        SwingUtilities.invokeLater(() -> tela.mostrarProgresso(mensagem, feitos, total));
    }

    @Override
    protected void done() {
        try {
            tela.terminarAtualizacao(get());
        } catch (ExecutionException erro) {
            tela.falharAtualizacao(erro.getCause().getMessage());
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            tela.falharAtualizacao("A atualização foi interrompida.");
        }
    }
}
