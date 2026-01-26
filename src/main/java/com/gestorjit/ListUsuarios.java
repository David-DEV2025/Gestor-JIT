package com.gestorjit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class ListUsuarios {
    public static void main(String[] args) {
        String dbPath = "src/main/resources/db/gestorjit.db";
        String schemaPath = "src/main/resources/db/schema.sql";

        // Verificar se o banco de dados existe
        if (!Files.exists(Paths.get(dbPath))) {
            System.out.println("Banco de dados não encontrado. Criando novo banco de dados...");
            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath)) {
                if (conn != null) {
                    String schema = new String(Files.readAllBytes(Paths.get(schemaPath)), StandardCharsets.UTF_8);
                    try (Statement stmt = conn.createStatement()) {
                        // Adicionar lógica para executar comandos SQL linha por linha
                        String[] commands = schema.split(";");
                        for (String command : commands) {
                            if (!command.trim().isEmpty()) {
                                stmt.execute(command);
                            }
                        }
                        System.out.println("Banco de dados inicializado com sucesso.");
                    }
                }
            } catch (Exception e) {
                System.out.println("Erro ao criar o banco de dados: " + e.getMessage());
                e.printStackTrace();
                return;
            }
        }

        // Ajustar a URL do banco de dados para evitar conflitos
        String url = "jdbc:sqlite:src/main/resources/db/gestorjit.db";

        try (Connection conn = DriverManager.getConnection(url)) {
            if (conn != null) {
                System.out.println("Conexão com o banco de dados estabelecida.");

                String sql = "SELECT * FROM tb_usuarios";
                try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    System.out.println("Registros na tabela tb_usuarios:");
                    while (rs.next()) {
                        int id = rs.getInt("id");
                        String nome = rs.getString("nome");
                        String usuario = rs.getString("usuario");
                        String senha = rs.getString("senha");
                        String perfil = rs.getString("perfil");

                        System.out.printf("ID: %d, Nome: %s, Usuário: %s, Senha: %s, Perfil: %s%n", id, nome, usuario, senha, perfil);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao acessar o banco de dados: " + e.getMessage());
            e.printStackTrace();
        }
    }
}