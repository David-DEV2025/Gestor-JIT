package com.gestorjit.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseUtil {

    private static final String URL = "jdbc:sqlite:gestor_jit.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializarBanco() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                // Criar tabelas a partir do script schema.sql
                executarScriptSchema(conn);
                System.out.println("Banco de dados inicializado com sucesso.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ou inicializar banco de dados: " + e.getMessage());
        }
    }

    private static void executarScriptSchema(Connection conn) {
        try (InputStream is = DatabaseUtil.class.getResourceAsStream("/db/schema.sql");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is));
             Statement stmt = conn.createStatement()) {
            
            if (is == null) {
                System.err.println("Arquivo schema.sql não encontrado!");
                return;
            }

            String sql = reader.lines().collect(Collectors.joining("\n"));
            
            // SQLite executeUpdate suporta multiplos statements se a configuração permitir,
            // mas é mais seguro dividir por ';' se o driver não suportar.
            // O driver xerial suporta, mas vamos garantir.
            String[] instrucoes = sql.split(";");
            
            for (String instrucao : instrucoes) {
                if (!instrucao.trim().isEmpty()) {
                    stmt.execute(instrucao);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Erro ao executar script SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
