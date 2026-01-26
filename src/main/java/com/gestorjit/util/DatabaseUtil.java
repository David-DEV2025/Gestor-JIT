package com.gestorjit.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseUtil {

    private static String resolveDbPath() {
        String appData = System.getenv("APPDATA");
        String base = appData != null && !appData.isEmpty() ? appData : System.getProperty("user.home");
        Path dir = Paths.get(base, "GestorJIT");
        try {
            Files.createDirectories(dir);
        } catch (Exception ignored) {}
        return dir.resolve("gestorjit.db").toString();
    }

    private static final String URL = "jdbc:sqlite:" + resolveDbPath();

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializarBanco() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                // Criar tabelas a partir do script schema.sql
                executarScriptSchema(conn);
                atualizarSchema(conn);
                System.out.println("Banco de dados inicializado com sucesso.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ou inicializar banco de dados: " + e.getMessage());
        }
    }

    private static void atualizarSchema(Connection conn) {
        // Migration: Adicionar numero_liquidacao se não existir
        if (!colunaExiste(conn, "tb_pedidos_liquidacao", "numero_liquidacao")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tb_pedidos_liquidacao ADD COLUMN numero_liquidacao INTEGER");
                System.out.println("Migração: Coluna numero_liquidacao adicionada em tb_pedidos_liquidacao.");
            } catch (SQLException e) {
                System.err.println("Erro ao adicionar numero_liquidacao: " + e.getMessage());
            }
        }

        // Migration: Adicionar numero_pedido se não existir (tb_pedidos_compra)
        if (!colunaExiste(conn, "tb_pedidos_compra", "numero_pedido")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tb_pedidos_compra ADD COLUMN numero_pedido INTEGER");
                System.out.println("Migração: Coluna numero_pedido adicionada em tb_pedidos_compra.");
            } catch (SQLException e) {
                System.err.println("Erro ao adicionar numero_pedido: " + e.getMessage());
            }
        }

        // Migration: Campos novos em tb_funcionarios (servidor, tipo, lotacao)
        if (!colunaExiste(conn, "tb_funcionarios", "servidor")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tb_funcionarios ADD COLUMN servidor INTEGER DEFAULT 0");
                System.out.println("Migração: Coluna servidor adicionada em tb_funcionarios.");
            } catch (SQLException e) { System.err.println("Erro ao adicionar servidor: " + e.getMessage()); }
        }
        if (!colunaExiste(conn, "tb_funcionarios", "tipo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tb_funcionarios ADD COLUMN tipo TEXT");
                System.out.println("Migração: Coluna tipo adicionada em tb_funcionarios.");
            } catch (SQLException e) { System.err.println("Erro ao adicionar tipo: " + e.getMessage()); }
        }
        if (!colunaExiste(conn, "tb_funcionarios", "lotacao")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tb_funcionarios ADD COLUMN lotacao TEXT");
                System.out.println("Migração: Coluna lotacao adicionada em tb_funcionarios.");
            } catch (SQLException e) { System.err.println("Erro ao adicionar lotacao: " + e.getMessage()); }
        }
    }

    private static boolean colunaExiste(Connection conn, String tabela, String coluna) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tabela + ")")) {
            while (rs.next()) {
                if (coluna.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        } catch (SQLException ignored) {
        }
        return false;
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
