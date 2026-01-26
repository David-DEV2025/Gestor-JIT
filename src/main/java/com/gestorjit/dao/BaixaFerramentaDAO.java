package com.gestorjit.dao;

import com.gestorjit.model.BaixaFerramenta;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;

public class BaixaFerramentaDAO {

    public void salvar(BaixaFerramenta b) throws SQLException {
        String sql = "INSERT INTO tb_baixas_ferramentas (ferramenta_id, funcionario_id, data_baixa, quantidade, motivo, observacao) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, b.getFerramentaId());
            if (b.getFuncionarioId() > 0) stmt.setInt(2, b.getFuncionarioId()); else stmt.setNull(2, Types.INTEGER);
            stmt.setString(3, b.getDataBaixa().toString());
            stmt.setInt(4, b.getQuantidade());
            stmt.setString(5, b.getMotivo());
            stmt.setString(6, b.getObservacao());
            stmt.executeUpdate();
        }
    }

    public java.util.List<com.gestorjit.model.BaixaFerramenta> listarTodas() {
        java.util.List<com.gestorjit.model.BaixaFerramenta> lista = new java.util.ArrayList<>();
        String sql = "SELECT * FROM tb_baixas_ferramentas ORDER BY data_baixa DESC";
        try (java.sql.Connection conn = com.gestorjit.util.DatabaseUtil.getConnection();
             java.sql.Statement st = conn.createStatement();
             java.sql.ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                com.gestorjit.model.BaixaFerramenta b = new com.gestorjit.model.BaixaFerramenta();
                b.setId(rs.getInt("id"));
                b.setFerramentaId(rs.getInt("ferramenta_id"));
                b.setFuncionarioId(rs.getInt("funcionario_id"));
                b.setDataBaixa(java.time.LocalDate.parse(rs.getString("data_baixa")));
                b.setQuantidade(rs.getInt("quantidade"));
                b.setMotivo(rs.getString("motivo"));
                b.setObservacao(rs.getString("observacao"));
                lista.add(b);
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public int contarPorFerramenta(int ferramentaId) {
        String sql = "SELECT COUNT(*) AS total FROM tb_baixas_ferramentas WHERE ferramenta_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ferramentaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
