package br.edu.ifnmg.docbot.rag;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifnmg.docbot.modelo.Trecho;

/** Divide o texto das páginas em trechos menores, com um pedaço repetido entre um trecho e o próximo. */
public class Fatiador {

    /** Até quantos caracteres vale a pena voltar para não cortar uma palavra no meio. */
    private static final int RECUO_MAXIMO_PARA_ACHAR_ESPACO = 50;
    /** Com trechos menores que isso, o recuo acima poderia engolir o trecho inteiro. */
    private static final int TAMANHO_MINIMO_DO_TRECHO = 200;

    /**
     * Fatia página por página, para cada trecho saber de qual página veio.
     * A sobreposição repete o fim de um trecho no começo do próximo, para não perder frases cortadas.
     */
    public List<Trecho> fatiar(List<String> paginas, int tamanho, int sobreposicao) {
        validarParametros(tamanho, sobreposicao);
        List<Trecho> trechos = new ArrayList<>();
        for (int i = 0; i < paginas.size(); i++) {
            int numeroDaPagina = i + 1;
            trechos.addAll(fatiarUmaPagina(paginas.get(i), numeroDaPagina, tamanho, sobreposicao));
        }
        numerarNaOrdem(trechos);
        return trechos;
    }

    private void validarParametros(int tamanho, int sobreposicao) {
        if (tamanho < TAMANHO_MINIMO_DO_TRECHO) {
            throw new IllegalArgumentException("O tamanho do trecho precisa ser de pelo menos "
                    + TAMANHO_MINIMO_DO_TRECHO + " caracteres.");
        }
        if (sobreposicao < 0 || sobreposicao > tamanho / 2) {
            throw new IllegalArgumentException("A sobreposição precisa ficar entre 0 e a metade do tamanho do trecho.");
        }
    }

    private List<Trecho> fatiarUmaPagina(String textoDaPagina, int numeroDaPagina, int tamanho, int sobreposicao) {
        String texto = juntarEspacos(textoDaPagina);
        List<Trecho> trechosDaPagina = new ArrayList<>();
        int inicio = 0;
        while (inicio < texto.length()) {
            int fim = acharFimDoTrecho(texto, inicio, tamanho);
            trechosDaPagina.add(new Trecho(numeroDaPagina, 0, texto.substring(inicio, fim).trim()));
            if (fim == texto.length()) {
                break;
            }
            // O próximo trecho começa um pouco antes do fim deste: essa é a sobreposição.
            inicio = fim - sobreposicao;
        }
        return trechosDaPagina;
    }

    /** O PDF traz quebras de linha e espaços repetidos; um espaço só deixa os trechos mais limpos. */
    private String juntarEspacos(String texto) {
        return texto.replaceAll("\\s+", " ").trim();
    }

    private int acharFimDoTrecho(String texto, int inicio, int tamanho) {
        int fim = inicio + tamanho;
        if (fim >= texto.length()) {
            return texto.length();
        }
        return acharUltimoEspacoAntesDe(texto, fim);
    }

    /** Volta até o último espaço antes da posição, se ele estiver perto. Se não estiver, corta na posição. */
    private int acharUltimoEspacoAntesDe(String texto, int posicao) {
        int posicaoDoEspaco = texto.lastIndexOf(' ', posicao);
        boolean espacoEstaPerto = posicaoDoEspaco >= posicao - RECUO_MAXIMO_PARA_ACHAR_ESPACO;
        if (posicaoDoEspaco > 0 && espacoEstaPerto) {
            return posicaoDoEspaco;
        }
        return posicao;
    }

    private void numerarNaOrdem(List<Trecho> trechos) {
        for (int i = 0; i < trechos.size(); i++) {
            trechos.get(i).setOrdem(i + 1);
        }
    }
}
