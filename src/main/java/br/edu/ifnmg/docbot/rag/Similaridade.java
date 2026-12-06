package br.edu.ifnmg.docbot.rag;

/** Conta de similaridade entre dois embeddings. Classe só de métodos estáticos, por isso não tem objeto. */
public final class Similaridade {

    private Similaridade() {
    }

    /** Compara dois vetores e diz o quanto eles apontam para a mesma direção (1 = iguais, 0 = sem relação). */
    public static double calcularCosseno(double[] vetorA, double[] vetorB) {
        if (vetorA.length != vetorB.length) {
            throw new IllegalArgumentException("Os vetores precisam ter o mesmo tamanho.");
        }

        double produtoEscalar = 0;
        double somaDosQuadradosDeA = 0;
        double somaDosQuadradosDeB = 0;

        for (int i = 0; i < vetorA.length; i++) {
            produtoEscalar += vetorA[i] * vetorB[i];
            somaDosQuadradosDeA += vetorA[i] * vetorA[i];
            somaDosQuadradosDeB += vetorB[i] * vetorB[i];
        }

        if (somaDosQuadradosDeA == 0 || somaDosQuadradosDeB == 0) {
            return 0;
        }
        return produtoEscalar / (Math.sqrt(somaDosQuadradosDeA) * Math.sqrt(somaDosQuadradosDeB));
    }
}
