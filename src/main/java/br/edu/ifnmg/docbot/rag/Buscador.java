package br.edu.ifnmg.docbot.rag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.modelo.TrechoEncontrado;

/** Acha os trechos mais parecidos com a pergunta, comparando os embeddings um por um. */
public class Buscador {

    /** Dá uma pontuação para cada trecho, ordena e devolve só os melhores. */
    public List<TrechoEncontrado> buscarTrechosMaisParecidos(double[] embeddingDaPergunta, List<Trecho> trechos, int quantidade) {
        List<TrechoEncontrado> trechosComPontuacao = calcularPontuacoes(embeddingDaPergunta, trechos);
        ordenarDoMaiorParaOMenor(trechosComPontuacao);
        return pegarOsPrimeiros(trechosComPontuacao, quantidade);
    }

    private List<TrechoEncontrado> calcularPontuacoes(double[] embeddingDaPergunta, List<Trecho> trechos) {
        List<TrechoEncontrado> trechosComPontuacao = new ArrayList<>();
        for (Trecho trecho : trechos) {
            double pontuacao = Similaridade.calcularCosseno(embeddingDaPergunta, trecho.getEmbedding());
            trechosComPontuacao.add(new TrechoEncontrado(trecho, pontuacao));
        }
        return trechosComPontuacao;
    }

    private void ordenarDoMaiorParaOMenor(List<TrechoEncontrado> trechosComPontuacao) {
        // O segundo vem antes do primeiro na comparação para a ordem ficar decrescente.
        Collections.sort(trechosComPontuacao,
                (primeiro, segundo) -> Double.compare(segundo.getPontuacao(), primeiro.getPontuacao()));
    }

    private List<TrechoEncontrado> pegarOsPrimeiros(List<TrechoEncontrado> trechosOrdenados, int quantidade) {
        int limite = Math.min(quantidade, trechosOrdenados.size());
        return new ArrayList<>(trechosOrdenados.subList(0, limite));
    }
}
