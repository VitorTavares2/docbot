package br.edu.ifnmg.docbot.rag;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.edu.ifnmg.docbot.ia.ProvedorIndisponivelException;
import br.edu.ifnmg.docbot.ia.ProvedorLLM;
import br.edu.ifnmg.docbot.modelo.Mensagem;

/**
 * IA de mentira para os testes: não precisa do Ollama ligado.
 * O embedding conta as palavras do texto (cada palavra cai numa posição do vetor),
 * então textos com as mesmas palavras ficam com vetores parecidos.
 */
class ProvedorFalso implements ProvedorLLM {

    private static final int DIMENSOES = 256;

    private boolean ligado = true;
    private int embeddingsGerados = 0;
    private List<Mensagem> ultimaConversa = new ArrayList<>();

    @Override
    public double[] gerarEmbedding(String texto) throws ProvedorIndisponivelException {
        verificarSeEstaLigado();
        embeddingsGerados++;
        double[] vetor = new double[DIMENSOES];
        for (String palavra : texto.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (palavra.length() >= 3) {
                vetor[Math.floorMod(palavra.hashCode(), DIMENSOES)]++;
            }
        }
        return vetor;
    }

    @Override
    public String conversar(List<Mensagem> mensagens) throws ProvedorIndisponivelException {
        verificarSeEstaLigado();
        ultimaConversa = mensagens;
        return "resposta de teste";
    }

    @Override
    public boolean estaDisponivel() {
        return ligado;
    }

    @Override
    public List<String> listarModelosInstalados() {
        return new ArrayList<>();
    }

    @Override
    public String getNome() {
        return "IA falsa";
    }

    void desligar() {
        ligado = false;
    }

    int getEmbeddingsGerados() {
        return embeddingsGerados;
    }

    List<Mensagem> getUltimaConversa() {
        return ultimaConversa;
    }

    private void verificarSeEstaLigado() throws ProvedorIndisponivelException {
        if (!ligado) {
            throw new ProvedorIndisponivelException("IA falsa desligada.");
        }
    }
}
