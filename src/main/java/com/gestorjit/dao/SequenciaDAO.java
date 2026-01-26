package com.gestorjit.dao;

import com.gestorjit.util.DatabaseUtil;

import java.sql.*;

public class SequenciaDAO {
    public synchronized int proximo(String chave) throws SQLException {
        String select = "SELECT valor FROM tb_sequencias WHERE chave = ?";
        String insert = "INSERT INTO tb_sequencias (chave, valor) VALUES (?, ?)";
        String update = "UPDATE tb_sequencias SET valor=? WHERE chave=?";
        try (Connection conn = DatabaseUtil.getConnection()) {
            int atual = -1;
            try (PreparedStatement ps = conn.prepareStatement(select)) {
                ps.setString(1, chave);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) atual = rs.getInt("valor");
                }
            }
            if (atual < 0) {
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    ps.setString(1, chave);
                    ps.setInt(2, 1);
                    ps.executeUpdate();
                    return 1;
                }
            } else {
                int novo = atual + 1;
                try (PreparedStatement ps = conn.prepareStatement(update)) {
                    ps.setInt(1, novo);
                    ps.setString(2, chave);
                    ps.executeUpdate();
                }
                return novo;
            }
        }
    }
}
