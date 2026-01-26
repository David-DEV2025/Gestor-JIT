package com.gestorjit.util;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

public class ListTables {
    public static void main(String[] args) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "%", null);

            System.out.println("Tabelas no banco de dados:");
            while (tables.next()) {
                System.out.println(tables.getString("TABLE_NAME"));
            }
        } catch (Exception e) {
            System.err.println("Erro ao listar tabelas: " + e.getMessage());
        }
    }
}