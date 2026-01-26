package com.gestorjit.limpeza.dao;

import com.gestorjit.limpeza.model.EscalaLimpeza;
import com.gestorjit.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EscalaLimpezaDAO {

    public int salvarRetornandoId(EscalaLimpeza escala) throws SQLException {
        String sql = "INSERT INTO tb_limpeza_escalas (data_inicio, data_fim, criado_em, criado_por_usuario_id, ativo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, escala.getDataInicio().toString());
            ps.setString(2, escala.getDataFim() != null ? escala.getDataFim().toString() : null);
            ps.setString(3, escala.getCriadoEm().toString());
            if (escala.getCriadoPorUsuarioId() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, escala.getCriadoPorUsuarioId());
            }
            ps.setInt(5, escala.isAtivo() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Falha ao obter ID gerado da escala.");
    }

    public List<EscalaLimpeza> listarTodas() {
        List<EscalaLimpeza> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_limpeza_escalas ORDER BY id DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private EscalaLimpeza mapear(ResultSet rs) throws SQLException {
        EscalaLimpeza e = new EscalaLimpeza();
        e.setId(rs.getInt("id"));
        e.setDataInicio(LocalDate.parse(rs.getString("data_inicio")));
        String fim = rs.getString("data_fim");
        e.setDataFim(fim != null ? LocalDate.parse(fim) : null);
        e.setCriadoEm(LocalDateTime.parse(rs.getString("criado_em")));
        int u = rs.getInt("criado_por_usuario_id");
        e.setCriadoPorUsuarioId(rs.wasNull() ? null : u);
        e.setAtivo(rs.getInt("ativo") == 1);
        return e;
    }
}
