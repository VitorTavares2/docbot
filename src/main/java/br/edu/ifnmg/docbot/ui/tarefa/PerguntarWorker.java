package br.edu.ifnmg.docbot.ui.tarefa;

import java.util.concurrent.ExecutionException;

import javax.swing.SwingWorker;

import br.edu.ifnmg.docbot.modelo.RespostaDoBot;
import br.edu.ifnmg.docbot.rag.ServicoRAG;
import br.edu.ifnmg.docbot.ui.TelaPrincipal;

/** Faz a pergunta ao DocBot fora da thread da tela, porque o modelo pode levar um minuto para responder. */
public class PerguntarWorker extends SwingWorker<RespostaDoBot, Void> {

    private final ServicoRAG servicoRAG;
    private final TelaPrincipal tela;
    private final String pergunta;

    public PerguntarWorker(ServicoRAG servicoRAG, TelaPrincipal tela, String pergunta) {
        this.servicoRAG = servicoRAG;
        this.tela = tela;
        this.pergunta = pergunta;
    }

    @Override
    protected RespostaDoBot doInBackground() throws Exception {
        return servicoRAG.perguntar(pergunta);
    }

    /** O done() já roda na thread da tela. */
    @Override
    protected void done() {
        try {
            tela.mostrarResposta(get());
        } catch (ExecutionException erro) {
            tela.falharPergunta(erro.getCause().getMessage());
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            tela.falharPergunta("A pergunta foi interrompida.");
        }
    }
}
