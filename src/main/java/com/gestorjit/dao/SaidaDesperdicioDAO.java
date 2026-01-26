package com.gestorjit.dao;

import com.gestorjit.model.SaidaDesperdicio;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SaidaDesperdicioDAO {

    public void salvar(SaidaDesperdicio saida) throws SQLException {
        String sql = "INSERT INTO tb_saidas_desperdicio (material_id, quantidade, data_saida, motivo, justificativa, usuario_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saida.getMaterialId());
            stmt.setInt(2, saida.getQuantidade());
            stmt.setString(3, saida.getDataSaida().toString());
            stmt.setString(4, saida.getMotivo());
            stmt.setString(5, saida.getJustificativa());
            stmt.setInt(6, saida.getUsuarioId());
            stmt.executeUpdate();
        }
    }

    public List<SaidaDesperdicio> listarTodas() {
        List<SaidaDesperdicio> lista = new ArrayList<>();
        String sql = "SELECT s.*, m.descricao as material_nome, m.codigo as material_codigo FROM tb_saidas_desperdicio s JOIN tb_materiais m ON s.material_id = m.id ORDER BY s.data_saida DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                SaidaDesperdicio s = new SaidaDesperdicio();
                s.setId(rs.getInt("id"));
                s.setMaterialId(rs.getInt("material_id"));
                s.setMaterialNome(rs.getString("material_nome"));
                s.setMaterialCodigo(rs.getString("material_codigo"));
                s.setQuantidade(rs.getInt("quantidade"));
                s.setDataSaida(LocalDate.parse(rs.getString("data_saida")));
                s.setMotivo(rs.getString("motivo"));
                s.setJustificativa(rs.getString("justificativa"));
                s.setUsuarioId(rs.getInt("usuario_id"));
                lista.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public int contarPorMaterial(int materialId) {
        String sql = "SELECT COUNT(*) AS total FROM tb_saidas_desperdicio WHERE material_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, materialId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
