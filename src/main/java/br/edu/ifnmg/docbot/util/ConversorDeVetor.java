package br.edu.ifnmg.docbot.util;

import java.nio.ByteBuffer;

/** Converte o embedding (double[]) em bytes para guardar no banco, e volta de bytes para double[]. */
public final class ConversorDeVetor {

    private ConversorDeVetor() {
    }

    /** Cada double ocupa 8 bytes: 768 números viram 6.144 bytes. */
    public static byte[] paraBytes(double[] vetor) {
        ByteBuffer buffer = ByteBuffer.allocate(vetor.length * Double.BYTES);
        for (double numero : vetor) {
            buffer.putDouble(numero);
        }
        return buffer.array();
    }

    public static double[] paraVetor(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        double[] vetor = new double[bytes.length / Double.BYTES];
        for (int i = 0; i < vetor.length; i++) {
            vetor[i] = buffer.getDouble();
        }
        return vetor;
    }
}
