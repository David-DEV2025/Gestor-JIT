package com.gestorjit.limpeza.dao;

import com.gestorjit.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class AuditoriaLimpezaDAO {

    public void registrar(Integer escalaId, String acao, String detalhes, Integer usuarioId) {
        String sql = "INSERT INTO tb_limpeza_auditoria (escala_id, acao, detalhes, data_hora, usuario_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (escalaId == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, escalaId);
            }
            ps.setString(2, acao);
            ps.setString(3, detalhes);
            ps.setString(4, LocalDateTime.now().toString());
            if (usuarioId == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, usuarioId);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
