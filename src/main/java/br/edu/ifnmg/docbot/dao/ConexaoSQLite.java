package br.edu.ifnmg.docbot.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Abre conexões com o arquivo do banco SQLite. */
public class ConexaoSQLite {

    public static final String ARQUIVO_PADRAO = "docbot.db";

    private final String endereco;

    /** Usa o arquivo docbot.db na pasta onde o programa roda. */
    public ConexaoSQLite() {
        this(ARQUIVO_PADRAO);
    }

    public ConexaoSQLite(String caminhoDoArquivo) {
        this.endereco = "jdbc:sqlite:" + caminhoDoArquivo;
    }

    /** Quem chama fecha a conexão (com try-with-resources). */
    public Connection abrir() throws SQLException {
        Connection conexao = DriverManager.getConnection(endereco);
        try (Statement comando = conexao.createStatement()) {
            // Sem isso o SQLite ignora o ON DELETE CASCADE.
            comando.execute("PRAGMA foreign_keys = ON");
        }
        return conexao;
    }
}
