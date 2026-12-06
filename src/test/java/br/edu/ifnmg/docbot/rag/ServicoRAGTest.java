package br.edu.ifnmg.docbot.rag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.edu.ifnmg.docbot.dao.ConexaoSQLite;
import br.edu.ifnmg.docbot.ia.ProvedorIndisponivelException;
import br.edu.ifnmg.docbot.modelo.Configuracao;
import br.edu.ifnmg.docbot.modelo.Documento;
import br.edu.ifnmg.docbot.modelo.Mensagem;
import br.edu.ifnmg.docbot.modelo.RespostaDoBot;

/** Testa o fluxo inteiro (pasta -> banco -> pergunta) com a IA falsa e um banco temporário. */
class ServicoRAGTest {

    private static final OuvinteDeProgresso SEM_TELA = new OuvinteDeProgresso() {
        @Override
        public void avisarProgresso(String mensagem, int feitos, int total) {
        }
    };

    @TempDir
    File pastaTemporaria;

    private File pastaDosDocumentos;
    private ProvedorFalso provedor;
    private ServicoRAG servico;

    @BeforeEach
    void criarServico() {
        pastaDosDocumentos = new File(pastaTemporaria, "documentos");
        pastaDosDocumentos.mkdirs();
        provedor = new ProvedorFalso();
        ConexaoSQLite conexao = new ConexaoSQLite(new File(pastaTemporaria, "teste.db").getPath());
        servico = new ServicoRAG(new Configuracao(), conexao, pastaDosDocumentos, provedor);
    }

    @Test
    void indexaPdfETxtEIgnoraOutrosTipos() throws IOException {
        escrever("cafeteira.txt", "O erro E3 da cafeteira indica calcário acumulado.");
        escrever("planilha.xlsx", "não é lido");
        Files.copy(new File("documentos/apostila_poo_exemplo.pdf").toPath(),
                new File(pastaDosDocumentos, "apostila.pdf").toPath());

        List<String> erros = servico.sincronizarDocumentos(SEM_TELA);

        assertTrue(erros.isEmpty());
        List<Documento> documentos = servico.listarDocumentos();
        assertEquals(2, documentos.size());
        assertEquals("apostila.pdf", documentos.get(0).getNome());
        assertEquals(6, documentos.get(0).getPaginas());
    }

    @Test
    void segundaSincronizacaoNaoGeraEmbeddingsDeNovo() throws IOException {
        escrever("cafeteira.txt", "O erro E3 da cafeteira indica calcário acumulado.");
        servico.sincronizarDocumentos(SEM_TELA);
        int embeddingsDaPrimeiraVez = provedor.getEmbeddingsGerados();

        servico.sincronizarDocumentos(SEM_TELA);

        assertEquals(embeddingsDaPrimeiraVez, provedor.getEmbeddingsGerados());
    }

    @Test
    void arquivoAlteradoEhIndexadoDeNovo() throws IOException {
        escrever("biblioteca.txt", "Os alunos podem pegar 3 livros.");
        servico.sincronizarDocumentos(SEM_TELA);
        int embeddingsDaPrimeiraVez = provedor.getEmbeddingsGerados();

        escrever("biblioteca.txt", "Os alunos podem pegar 3 livros por 14 dias, com até 2 renovações.");
        servico.sincronizarDocumentos(SEM_TELA);

        assertTrue(provedor.getEmbeddingsGerados() > embeddingsDaPrimeiraVez);
        assertEquals(1, servico.listarDocumentos().size());
    }

    @Test
    void arquivoApagadoDaPastaSaiDoBanco() throws IOException {
        escrever("cafeteira.txt", "O erro E3 da cafeteira indica calcário acumulado.");
        escrever("biblioteca.txt", "Os alunos podem pegar 3 livros.");
        servico.sincronizarDocumentos(SEM_TELA);

        new File(pastaDosDocumentos, "cafeteira.txt").delete();
        servico.sincronizarDocumentos(SEM_TELA);

        assertEquals(1, servico.listarDocumentos().size());
        assertEquals("biblioteca.txt", servico.listarDocumentos().get(0).getNome());
    }

    @Test
    void arquivoComErroNaoImpedeOsOutros() throws IOException {
        escrever("quebrado.pdf", "isto não é um PDF de verdade");
        escrever("biblioteca.txt", "Os alunos podem pegar 3 livros.");

        List<String> erros = servico.sincronizarDocumentos(SEM_TELA);

        assertEquals(1, erros.size());
        assertTrue(erros.get(0).startsWith("quebrado.pdf"));
        assertEquals("biblioteca.txt", servico.listarDocumentos().get(0).getNome());
    }

    @Test
    void perguntaTrazComoPrimeiraFonteODocumentoCerto() throws Exception {
        escrever("cafeteira.txt", "O erro E3 da cafeteira indica calcário acumulado. Faça a descalcificação com vinagre.");
        escrever("biblioteca.txt", "Os alunos podem pegar 3 livros por 14 dias. A multa por atraso é de 1 real por dia.");
        servico.sincronizarDocumentos(SEM_TELA);

        RespostaDoBot resposta = servico.perguntar("Qual é a multa por atraso da biblioteca?");

        assertEquals("resposta de teste", resposta.getTexto());
        assertEquals("biblioteca.txt", resposta.getFontes().get(0).getTrecho().getNomeDoDocumento());
    }

    @Test
    void promptLevaOsTrechosEAPergunta() throws Exception {
        escrever("cafeteira.txt", "O erro E3 da cafeteira indica calcário acumulado.");
        servico.sincronizarDocumentos(SEM_TELA);

        servico.perguntar("O que é o erro E3?");

        List<Mensagem> conversa = provedor.getUltimaConversa();
        String ultimaMensagem = conversa.get(conversa.size() - 1).getConteudo();
        assertTrue(ultimaMensagem.contains("(cafeteira.txt, p. 1)"));
        assertTrue(ultimaMensagem.endsWith("Pergunta: O que é o erro E3?"));
    }

    @Test
    void semDocumentosAvisaSemChamarAIA() throws Exception {
        RespostaDoBot resposta = servico.perguntar("Qualquer coisa?");

        assertTrue(resposta.getTexto().startsWith("Ainda não há documentos indexados"));
        assertTrue(resposta.getFontes().isEmpty());
        assertEquals(0, provedor.getEmbeddingsGerados());
    }

    @Test
    void iaDesligadaNaPerguntaLancaExcecao() throws IOException {
        escrever("cafeteira.txt", "O erro E3 da cafeteira indica calcário acumulado.");
        servico.sincronizarDocumentos(SEM_TELA);
        provedor.desligar();

        assertThrows(ProvedorIndisponivelException.class, () -> servico.perguntar("O que é o erro E3?"));
    }

    @Test
    void iaDesligadaNaIndexacaoViraErroDoArquivoENaoGravaNada() throws IOException {
        escrever("cafeteira.txt", "O erro E3 da cafeteira indica calcário acumulado.");
        provedor.desligar();

        List<String> erros = servico.sincronizarDocumentos(SEM_TELA);

        assertEquals(1, erros.size());
        assertEquals(new ArrayList<Documento>(), servico.listarDocumentos());
    }

    private void escrever(String nome, String conteudo) throws IOException {
        Files.write(new File(pastaDosDocumentos, nome).toPath(), conteudo.getBytes(StandardCharsets.UTF_8));
    }
}
