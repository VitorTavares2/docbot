package br.edu.ifnmg.docbot.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.edu.ifnmg.docbot.modelo.Trecho;
import br.edu.ifnmg.docbot.util.ConversorDeVetor;

/** Grava e lê os trechos (texto + embedding) na tabela trecho. */
public class TrechoDAO {

    private final ConexaoSQLite conexaoSQLite;

    public TrechoDAO(ConexaoSQLite conexaoSQLite) {
        this.conexaoSQLite = conexaoSQLite;
    }

    /** Grava todos os trechos de um documento numa transação só: ou entram todos, ou nenhum. */
    public void inserirVarios(int documentoId, List<Trecho> trechos) {
        try (Connection conexao = conexaoSQLite.abrir()) {
            conexao.setAutoCommit(false);
            gravarEmLote(conexao, documentoId, trechos);
            // Se der erro antes daqui, a conexão fecha sem commit e o SQLite desfaz tudo.
            conexao.commit();
        } catch (SQLException erro) {
            throw tratarErroDeBanco("salvar os trechos", erro);
        }
    }

    /** Todos os trechos de todos os documentos, já com o nome do documento (JOIN). */
    public List<Trecho> listarTodos() {
        String sql = "SELECT t.id, t.documento_id, t.pagina, t.ordem, t.texto, t.embedding, d.nome"
                + " FROM trecho t JOIN documento d ON d.id = t.documento_id"
                + " ORDER BY d.nome, t.ordem";
        List<Trecho> trechos = new ArrayList<>();
        try (Connection conexao = conexaoSQLite.abrir();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet linha = comando.executeQuery()) {
            while (linha.next()) {
                trechos.add(montarTrechoAPartirDaLinha(linha));
            }
        } catch (SQLException erro) {
            throw tratarErroDeBanco("carregar os trechos", erro);
        }
        return trechos;
    }

    private void gravarEmLote(Connection conexao, int documentoId, List<Trecho> trechos) throws SQLException {
        String sql = "INSERT INTO trecho (documento_id, pagina, ordem, texto, embedding) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            for (Trecho trecho : trechos) {
                comando.setInt(1, documentoId);
                comando.setInt(2, trecho.getPagina());
                comando.setInt(3, trecho.getOrdem());
                comando.setString(4, trecho.getTexto());
                comando.setBytes(5, ConversorDeVetor.paraBytes(trecho.getEmbedding()));
                comando.addBatch();
            }
            comando.executeBatch();
        }
    }

    private Trecho montarTrechoAPartirDaLinha(ResultSet linha) throws SQLException {
        Trecho trecho = new Trecho(linha.getInt("pagina"), linha.getInt("ordem"), linha.getString("texto"));
        trecho.setId(linha.getInt("id"));
        trecho.setDocumentoId(linha.getInt("documento_id"));
        trecho.setNomeDoDocumento(linha.getString("nome"));
        trecho.setEmbedding(ConversorDeVetor.paraVetor(linha.getBytes("embedding")));
        return trecho;
    }

    private RuntimeException tratarErroDeBanco(String acao, SQLException erro) {
        return new RuntimeException("Erro no banco de dados ao " + acao + ": " + erro.getMessage(), erro);
    }
}
