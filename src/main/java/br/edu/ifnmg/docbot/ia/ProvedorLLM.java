package br.edu.ifnmg.docbot.ia;

import java.util.List;

import br.edu.ifnmg.docbot.modelo.Mensagem;

/** O que o DocBot precisa de uma IA. Hoje só o Ollama implementa, mas dá para trocar sem mexer no resto. */
public interface ProvedorLLM {

    /** Transforma um texto num vetor de números que representa o seu significado. */
    double[] gerarEmbedding(String texto) throws ProvedorIndisponivelException;

    /** Envia a conversa para o modelo de chat e devolve o texto da resposta. */
    String conversar(List<Mensagem> mensagens) throws ProvedorIndisponivelException;

    /** Diz se a IA está ligada e respondendo. */
    boolean estaDisponivel();

    /** Nomes dos modelos que já foram baixados. */
    List<String> listarModelosInstalados() throws ProvedorIndisponivelException;

    /** Nome do provedor, para mostrar na tela. */
    String getNome();
}
