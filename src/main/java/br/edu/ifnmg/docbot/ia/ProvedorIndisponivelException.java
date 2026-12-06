package br.edu.ifnmg.docbot.ia;

/** Erro ao falar com a IA: o Ollama está desligado, o modelo não está instalado ou demorou demais. */
public class ProvedorIndisponivelException extends Exception {

    private static final long serialVersionUID = 1L;

    public ProvedorIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public ProvedorIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
