package br.edu.ifnmg.docbot.rag;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifnmg.docbot.modelo.Mensagem;
import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.modelo.TrechoEncontrado;

/** Monta o que vai para o modelo de chat: as instruções, os trechos encontrados e a pergunta. */
public class MontadorDePrompt {

    /** Junta as mensagens na ordem: instruções, conversa anterior e a pergunta nova com os trechos. */
    public List<Mensagem> montarMensagens(String pergunta, List<TrechoEncontrado> trechos, List<Mensagem> historicoRecente) {
        List<Mensagem> mensagens = new ArrayList<>();
        mensagens.add(new Mensagem(Mensagem.PAPEL_SISTEMA, montarInstrucoes()));
        mensagens.addAll(historicoRecente);
        mensagens.add(new Mensagem(Mensagem.PAPEL_USUARIO, montarPerguntaComTrechos(pergunta, trechos)));
        return mensagens;
    }

    /** Regras que o modelo precisa seguir em toda resposta. */
    public String montarInstrucoes() {
        StringBuilder instrucoes = new StringBuilder();
        instrucoes.append("Você é um assistente de estudos. Responda em português, usando SOMENTE\n");
        instrucoes.append("os trechos enviados junto com a pergunta. Se a resposta não estiver nos trechos, diga que não\n");
        instrucoes.append("encontrou no material. Cite a página entre colchetes, por exemplo [p. 12].");
        return instrucoes.toString();
    }

    /** Lista os trechos numerados, com documento e página, e coloca a pergunta no fim. */
    public String montarPerguntaComTrechos(String pergunta, List<TrechoEncontrado> trechos) {
        StringBuilder texto = new StringBuilder();
        texto.append("Trechos:\n");
        for (int i = 0; i < trechos.size(); i++) {
            texto.append(descreverTrecho(i + 1, trechos.get(i).getTrecho()));
            texto.append("\n");
        }
        texto.append("\n");
        texto.append("Pergunta: ").append(pergunta);
        return texto.toString();
    }

    /** Exemplo: [1] (Apostila_POO.pdf, p. 12) texto do trecho... */
    private String descreverTrecho(int numero, Trecho trecho) {
        return "[" + numero + "] (" + trecho.getNomeDoDocumento() + ", p. " + trecho.getPagina() + ") "
                + trecho.getTexto();
    }
}
