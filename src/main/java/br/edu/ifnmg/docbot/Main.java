package br.edu.ifnmg.docbot;

import java.io.File;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.edu.ifnmg.docbot.dao.ConexaoSQLite;
import br.edu.ifnmg.docbot.modelo.Configuracao;
import br.edu.ifnmg.docbot.rag.ServicoRAG;
import br.edu.ifnmg.docbot.ui.TelaPrincipal;

/** Ponto de entrada do DocBot: abre a tela principal. A versão de console fica em MainConsole. */
public class Main {

    public static void main(String[] args) {
        usarAparenciaDoSistema();
        SwingUtilities.invokeLater(() -> abrirTela());
    }

    private static void abrirTela() {
        try {
            ServicoRAG servicoRAG = new ServicoRAG(new Configuracao(), new ConexaoSQLite(),
                    new File(ServicoRAG.PASTA_PADRAO));
            TelaPrincipal tela = new TelaPrincipal(servicoRAG);
            tela.setVisible(true);
            tela.atualizarDocumentos();
        } catch (RuntimeException erro) {
            JOptionPane.showMessageDialog(null, erro.getMessage(), "DocBot", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Deixa os botões e janelas com a cara do Windows (ou do Linux), em vez do visual padrão do Java. */
    private static void usarAparenciaDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception erro) {
            // Se não der, o Java usa o visual padrão. Não é um problema.
        }
    }
}
