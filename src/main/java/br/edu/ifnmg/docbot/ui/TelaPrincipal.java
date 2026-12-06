package br.edu.ifnmg.docbot.ui;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.Font;
import java.io.IOException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import br.edu.ifnmg.docbot.modelo.Documento;
import br.edu.ifnmg.docbot.modelo.RespostaDoBot;
import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.modelo.TrechoEncontrado;
import br.edu.ifnmg.docbot.rag.ServicoRAG;
import br.edu.ifnmg.docbot.ui.tarefa.AtualizarDocumentosWorker;
import br.edu.ifnmg.docbot.ui.tarefa.PerguntarWorker;

/**
 * Janela única do DocBot: documentos à esquerda, conversa no centro e fontes da resposta à direita.
 * As tarefas demoradas rodam em SwingWorker, então a janela nunca trava.
 */
public class TelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int LARGURA_DA_JANELA = 1150;
    private static final int ALTURA_DA_JANELA = 720;
    private static final int LARGURA_DAS_LATERAIS = 300;
    private static final int TAMANHO_DA_FONTE = 14;
    private static final String SEPARADOR = "------------------------------------------------------------\n";

    private final ServicoRAG servicoRAG;

    private DefaultListModel<Documento> modeloDosDocumentos;
    private JList<Documento> listaDeDocumentos;
    private JButton botaoAtualizar;
    private JButton botaoAbrirPasta;
    private JTextArea areaDaConversa;
    private JTextField campoDaPergunta;
    private JButton botaoEnviar;
    private DefaultListModel<TrechoEncontrado> modeloDasFontes;
    private JList<TrechoEncontrado> listaDeFontes;
    private JTextArea areaDoTrecho;
    private JLabel rotuloDeStatus;
    private JProgressBar barraDeProgresso;

    public TelaPrincipal(ServicoRAG servicoRAG) {
        this.servicoRAG = servicoRAG;
        configurarJanela();
        criarComponentes();
        montarLayout();
        configurarEventos();
        carregarListaDeDocumentos();
    }

    private void configurarJanela() {
        setTitle("DocBot - assistente de estudos");
        setSize(LARGURA_DA_JANELA, ALTURA_DA_JANELA);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    // ---------- Criar os componentes ----------

    private void criarComponentes() {
        criarComponentesDosDocumentos();
        criarComponentesDaConversa();
        criarComponentesDasFontes();
        rotuloDeStatus = new JLabel("Pronto.");
        barraDeProgresso = new JProgressBar();
        barraDeProgresso.setStringPainted(true);
        barraDeProgresso.setVisible(false);
    }

    private void criarComponentesDosDocumentos() {
        modeloDosDocumentos = new DefaultListModel<>();
        listaDeDocumentos = new JList<>(modeloDosDocumentos);
        listaDeDocumentos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        botaoAtualizar = new JButton("Atualizar documentos");
        botaoAbrirPasta = new JButton("Abrir pasta");
    }

    private void criarComponentesDaConversa() {
        areaDaConversa = criarAreaDeTextoSoDeLeitura();
        areaDaConversa.setText("Faça uma pergunta sobre os documentos da lista.\n\n");
        campoDaPergunta = new JTextField();
        campoDaPergunta.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, TAMANHO_DA_FONTE));
        botaoEnviar = new JButton("Enviar");
    }

    private void criarComponentesDasFontes() {
        modeloDasFontes = new DefaultListModel<>();
        listaDeFontes = new JList<>(modeloDasFontes);
        listaDeFontes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        areaDoTrecho = criarAreaDeTextoSoDeLeitura();
        areaDoTrecho.setText("Clique numa fonte para ver o trecho usado na resposta.");
    }

    private JTextArea criarAreaDeTextoSoDeLeitura() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, TAMANHO_DA_FONTE));
        area.setMargin(new Insets(8, 8, 8, 8));
        return area;
    }

    // ---------- Montar o layout ----------

    private void montarLayout() {
        setLayout(new BorderLayout(8, 8));
        add(montarPainelDosDocumentos(), BorderLayout.WEST);
        add(montarPainelDaConversa(), BorderLayout.CENTER);
        add(montarPainelDasFontes(), BorderLayout.EAST);
        add(montarBarraDeStatus(), BorderLayout.SOUTH);
    }

    private JPanel montarPainelDosDocumentos() {
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botaoAtualizar);
        botoes.add(botaoAbrirPasta);
        JPanel painel = new JPanel(new BorderLayout(4, 4));
        painel.setBorder(BorderFactory.createTitledBorder("Documentos (pasta " + servicoRAG.getPastaDosDocumentos().getName() + ")"));
        painel.setPreferredSize(new Dimension(LARGURA_DAS_LATERAIS, 0));
        painel.add(new JScrollPane(listaDeDocumentos), BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarPainelDaConversa() {
        JPanel linhaDaPergunta = new JPanel(new BorderLayout(4, 4));
        linhaDaPergunta.add(campoDaPergunta, BorderLayout.CENTER);
        linhaDaPergunta.add(botaoEnviar, BorderLayout.EAST);
        JPanel painel = new JPanel(new BorderLayout(4, 4));
        painel.setBorder(BorderFactory.createTitledBorder("Conversa"));
        painel.add(new JScrollPane(areaDaConversa), BorderLayout.CENTER);
        painel.add(linhaDaPergunta, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarPainelDasFontes() {
        JScrollPane rolagemDasFontes = new JScrollPane(listaDeFontes);
        rolagemDasFontes.setPreferredSize(new Dimension(LARGURA_DAS_LATERAIS, 130));
        JPanel painel = new JPanel(new BorderLayout(4, 4));
        painel.setBorder(BorderFactory.createTitledBorder("Fontes da última resposta"));
        painel.setPreferredSize(new Dimension(LARGURA_DAS_LATERAIS, 0));
        painel.add(rolagemDasFontes, BorderLayout.NORTH);
        painel.add(new JScrollPane(areaDoTrecho), BorderLayout.CENTER);
        return painel;
    }

    private JPanel montarBarraDeStatus() {
        JPanel painel = new JPanel(new BorderLayout(8, 0));
        painel.setBorder(BorderFactory.createEmptyBorder(2, 8, 4, 8));
        painel.add(rotuloDeStatus, BorderLayout.CENTER);
        painel.add(barraDeProgresso, BorderLayout.EAST);
        return painel;
    }

    // ---------- Eventos ----------

    private void configurarEventos() {
        botaoAtualizar.addActionListener(e -> atualizarDocumentos());
        botaoAbrirPasta.addActionListener(e -> abrirPastaDosDocumentos());
        botaoEnviar.addActionListener(e -> enviarPergunta());
        campoDaPergunta.addActionListener(e -> enviarPergunta());
        listaDeFontes.addListSelectionListener(e -> mostrarTrechoSelecionado());
    }

    /** Lê a pasta de documentos em segundo plano e indexa o que for novo. */
    public void atualizarDocumentos() {
        habilitarBotoes(false);
        rotuloDeStatus.setText("Verificando a pasta de documentos...");
        barraDeProgresso.setVisible(true);
        barraDeProgresso.setIndeterminate(true);
        new AtualizarDocumentosWorker(servicoRAG, this).execute();
    }

    private void abrirPastaDosDocumentos() {
        try {
            Desktop.getDesktop().open(servicoRAG.getPastaDosDocumentos());
        } catch (IOException | UnsupportedOperationException erro) {
            mostrarErro("Não consegui abrir a pasta. Ela fica em: "
                    + servicoRAG.getPastaDosDocumentos().getAbsolutePath());
        }
    }

    private void enviarPergunta() {
        String pergunta = campoDaPergunta.getText().trim();
        if (pergunta.isEmpty() || !botaoEnviar.isEnabled()) {
            return;
        }
        campoDaPergunta.setText("");
        habilitarBotoes(false);
        areaDaConversa.append("Você: " + pergunta + "\n\nDocBot: pensando...");
        rotuloDeStatus.setText("Pensando... sem placa de vídeo, a resposta pode levar até um minuto.");
        new PerguntarWorker(servicoRAG, this, pergunta).execute();
    }

    private void mostrarTrechoSelecionado() {
        TrechoEncontrado fonte = listaDeFontes.getSelectedValue();
        if (fonte == null) {
            return;
        }
        Trecho trecho = fonte.getTrecho();
        areaDoTrecho.setText(fonte.descreverFonte() + "\n\n" + trecho.getTexto());
        areaDoTrecho.setCaretPosition(0);
    }

    // ---------- Chamados pelos workers (já na thread da tela) ----------

    public void mostrarProgresso(String mensagem, int feitos, int total) {
        barraDeProgresso.setIndeterminate(false);
        barraDeProgresso.setMaximum(total);
        barraDeProgresso.setValue(feitos);
        barraDeProgresso.setString(feitos + " de " + total);
        rotuloDeStatus.setText(mensagem + ": trecho " + feitos + " de " + total);
    }

    public void terminarAtualizacao(List<String> erros) {
        barraDeProgresso.setVisible(false);
        habilitarBotoes(true);
        carregarListaDeDocumentos();
        rotuloDeStatus.setText(montarResumoDosDocumentos());
        if (!erros.isEmpty()) {
            mostrarErro("Alguns arquivos não foram lidos:\n\n" + String.join("\n", erros));
        }
    }

    public void falharAtualizacao(String mensagem) {
        barraDeProgresso.setVisible(false);
        habilitarBotoes(true);
        rotuloDeStatus.setText(mensagem);
        mostrarErro(mensagem);
    }

    public void mostrarResposta(RespostaDoBot resposta) {
        trocarPensandoPor(resposta.getTexto() + "\n\n" + montarLinhaDeFontes(resposta) + SEPARADOR + "\n");
        modeloDasFontes.clear();
        for (TrechoEncontrado fonte : resposta.getFontes()) {
            modeloDasFontes.addElement(fonte);
        }
        if (!modeloDasFontes.isEmpty()) {
            listaDeFontes.setSelectedIndex(0);
        }
        terminarPergunta();
    }

    public void falharPergunta(String mensagem) {
        trocarPensandoPor("(erro) " + mensagem + "\n\n" + SEPARADOR + "\n");
        terminarPergunta();
        mostrarErro(mensagem);
    }

    // ---------- Ajudantes ----------

    private void terminarPergunta() {
        habilitarBotoes(true);
        rotuloDeStatus.setText(montarResumoDosDocumentos());
        campoDaPergunta.requestFocusInWindow();
    }

    /** Troca o "pensando..." do fim da conversa pelo texto final. */
    private void trocarPensandoPor(String texto) {
        String conversa = areaDaConversa.getText();
        String marcador = "pensando...";
        if (conversa.endsWith(marcador)) {
            conversa = conversa.substring(0, conversa.length() - marcador.length());
        }
        areaDaConversa.setText(conversa + texto);
        areaDaConversa.setCaretPosition(areaDaConversa.getDocument().getLength());
    }

    private String montarLinhaDeFontes(RespostaDoBot resposta) {
        if (resposta.getFontes().isEmpty()) {
            return "";
        }
        StringBuilder linha = new StringBuilder("Fontes:");
        for (TrechoEncontrado fonte : resposta.getFontes()) {
            linha.append("\n  - ").append(fonte.descreverFonte());
        }
        return linha.append("\n").toString();
    }

    private void carregarListaDeDocumentos() {
        modeloDosDocumentos.clear();
        for (Documento documento : servicoRAG.listarDocumentos()) {
            modeloDosDocumentos.addElement(documento);
        }
    }

    /** Exemplo: "3 documentos, 412 trechos indexados". */
    private String montarResumoDosDocumentos() {
        int totalDeTrechos = 0;
        for (int i = 0; i < modeloDosDocumentos.size(); i++) {
            totalDeTrechos += modeloDosDocumentos.get(i).getQuantidadeDeTrechos();
        }
        return modeloDosDocumentos.size() + " documento(s), " + totalDeTrechos + " trechos indexados.";
    }

    private void habilitarBotoes(boolean habilitar) {
        botaoEnviar.setEnabled(habilitar);
        botaoAtualizar.setEnabled(habilitar);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "DocBot", JOptionPane.WARNING_MESSAGE);
    }
}
