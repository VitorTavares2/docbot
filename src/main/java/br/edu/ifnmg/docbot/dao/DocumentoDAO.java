package br.edu.ifnmg.docbot.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import br.edu.ifnmg.docbot.modelo.Documento;

/** Grava, busca e apaga documentos na tabela documento. */
public class DocumentoDAO {

    /** Conta os trechos de cada documento junto, para a lista da tela. */
    private static final String SELECT_COM_QUANTIDADE = "SELECT d.id, d.nome, d.paginas, d.assinatura,"
            + " (SELECT COUNT(*) FROM trecho t WHERE t.documento_id = d.id) AS quantidade"
            + " FROM documento d";

    private final ConexaoSQLite conexaoSQLite;

    public DocumentoDAO(ConexaoSQLite conexaoSQLite) {
        this.conexaoSQLite = conexaoSQLite;
    }

    /** Grava o documento e preenche o id que o banco gerou. */
    public void inserir(Documento documento) {
        String sql = "INSERT INTO documento (nome, paginas, assinatura) VALUES (?, ?, ?)";
        try (Connection conexao = conexaoSQLite.abrir();
                PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, documento.getNome());
            comando.setInt(2, documento.getPaginas());
            comando.setString(3, documento.getAssinatura());
            comando.executeUpdate();
            documento.setId(lerIdGerado(comando));
        } catch (SQLException erro) {
            throw tratarErroDeBanco("salvar o documento " + documento.getNome(), erro);
        }
    }

    /** Devolve null se não houver documento com esse nome. */
    public Documento buscarPorNome(String nome) {
        String sql = SELECT_COM_QUANTIDADE + " WHERE d.nome = ?";
        try (Connection conexao = conexaoSQLite.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nome);
            return lerPrimeiroDocumento(comando);
        } catch (SQLException erro) {
            throw tratarErroDeBanco("buscar o documento " + nome, erro);
        }
    }

    private Documento lerPrimeiroDocumento(PreparedStatement comando) throws SQLException {
        try (ResultSet linha = comando.executeQuery()) {
            if (!linha.next()) {
                return null;
            }
            return montarDocumentoAPartirDaLinha(linha);
        }
    }

    public List<Documento> listarTodos() {
        String sql = SELECT_COM_QUANTIDADE + " ORDER BY d.nome";
        List<Documento> documentos = new ArrayList<>();
        try (Connection conexao = conexaoSQLite.abrir();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet linha = comando.executeQuery()) {
            while (linha.next()) {
                documentos.add(montarDocumentoAPartirDaLinha(linha));
            }
        } catch (SQLException erro) {
            throw tratarErroDeBanco("listar os documentos", erro);
        }
        return documentos;
    }

    /** Os trechos do documento são apagados junto (ON DELETE CASCADE). */
    public void excluir(int id) {
        try (Connection conexao = conexaoSQLite.abrir();
                PreparedStatement comando = conexao.prepareStatement("DELETE FROM documento WHERE id = ?")) {
            comando.setInt(1, id);
            comando.executeUpdate();
        } catch (SQLException erro) {
            throw tratarErroDeBanco("apagar o documento", erro);
        }
    }

    private int lerIdGerado(PreparedStatement comando) throws SQLException {
        try (ResultSet chaves = comando.getGeneratedKeys()) {
            chaves.next();
            return chaves.getInt(1);
        }
    }

    private Documento montarDocumentoAPartirDaLinha(ResultSet linha) throws SQLException {
        Documento documento = new Documento();
        documento.setId(linha.getInt("id"));
        documento.setNome(linha.getString("nome"));
        documento.setPaginas(linha.getInt("paginas"));
        documento.setAssinatura(linha.getString("assinatura"));
        documento.setQuantidadeDeTrechos(linha.getInt("quantidade"));
        return documento;
    }

    private RuntimeException tratarErroDeBanco(String acao, SQLException erro) {
        return new RuntimeException("Erro no banco de dados ao " + acao + ": " + erro.getMessage(), erro);
    }
}
