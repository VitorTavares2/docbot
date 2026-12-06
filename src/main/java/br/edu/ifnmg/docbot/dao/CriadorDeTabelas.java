package br.edu.ifnmg.docbot.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Cria as tabelas na primeira vez que o programa roda. */
public class CriadorDeTabelas {

    private final ConexaoSQLite conexaoSQLite;

    public CriadorDeTabelas(ConexaoSQLite conexaoSQLite) {
        this.conexaoSQLite = conexaoSQLite;
    }

    public void criarSeNaoExistirem() {
        try (Connection conexao = conexaoSQLite.abrir(); Statement comando = conexao.createStatement()) {
            comando.execute(montarTabelaDocumento());
            comando.execute(montarTabelaTrecho());
        } catch (SQLException erro) {
            throw new RuntimeException("Não consegui criar as tabelas do banco: " + erro.getMessage(), erro);
        }
    }

    private String montarTabelaDocumento() {
        return "CREATE TABLE IF NOT EXISTS documento ("
                + " id         INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " nome       TEXT NOT NULL UNIQUE,"
                + " paginas    INTEGER NOT NULL,"
                + " assinatura TEXT NOT NULL"
                + ")";
    }

    /** O embedding fica em BLOB: 768 doubles = 6.144 bytes por trecho. */
    private String montarTabelaTrecho() {
        return "CREATE TABLE IF NOT EXISTS trecho ("
                + " id           INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " documento_id INTEGER NOT NULL REFERENCES documento(id) ON DELETE CASCADE,"
                + " pagina       INTEGER NOT NULL,"
                + " ordem        INTEGER NOT NULL,"
                + " texto        TEXT NOT NULL,"
                + " embedding    BLOB NOT NULL"
                + ")";
    }
}
