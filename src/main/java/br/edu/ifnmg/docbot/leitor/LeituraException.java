package br.edu.ifnmg.docbot.leitor;

/** Erro ao ler um arquivo: não existe, está corrompido, não tem texto ou o tipo não é suportado. */
public class LeituraException extends Exception {

    private static final long serialVersionUID = 1L;

    public LeituraException(String mensagem) {
        super(mensagem);
    }

    public LeituraException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
