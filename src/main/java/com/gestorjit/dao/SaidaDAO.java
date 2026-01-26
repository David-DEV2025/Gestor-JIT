package com.gestorjit.dao;

import com.gestorjit.model.Saida;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SaidaDAO {

    public void salvar(Saida saida) throws SQLException {
        String sql = "INSERT INTO tb_saidas (material_id, data_saida, quantidade_saida, usuario_id, observacao) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saida.getMaterialId());
            stmt.setString(2, saida.getDataSaida().toString());
            stmt.setInt(3, saida.getQuantidade());
            stmt.setInt(4, saida.getUsuarioId());
            stmt.setString(5, saida.getObservacao());
            stmt.executeUpdate();
        }
    }

    public int salvarRetornandoId(Saida saida) throws SQLException {
        String sql = "INSERT INTO tb_saidas (material_id, data_saida, quantidade_saida, usuario_id, observacao) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, saida.getMaterialId());
            stmt.setString(2, saida.getDataSaida().toString());
            stmt.setInt(3, saida.getQuantidade());
            stmt.setInt(4, saida.getUsuarioId());
            stmt.setString(5, saida.getObservacao());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Falha ao obter ID gerado da saída.");
    }

    public List<Saida> listarTodas() {
        List<Saida> lista = new ArrayList<>();
        String sql = "SELECT s.*, m.descricao as material_nome, m.codigo as material_codigo FROM tb_saidas s JOIN tb_materiais m ON s.material_id = m.id ORDER BY s.data_saida DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Saida s = new Saida();
                s.setId(rs.getInt("id"));
                s.setMaterialId(rs.getInt("material_id"));
                s.setMaterialNome(rs.getString("material_nome"));
                s.setMaterialCodigo(rs.getString("material_codigo"));
                s.setDataSaida(LocalDate.parse(rs.getString("data_saida")));
                s.setQuantidade(rs.getInt("quantidade_saida"));
                s.setUsuarioId(rs.getInt("usuario_id"));
                s.setObservacao(rs.getString("observacao"));
                lista.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public int contarPorMaterial(int materialId) {
        String sql = "SELECT COUNT(*) AS total FROM tb_saidas WHERE material_id = ?";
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

    public Saida buscarPorId(int id) {
        String sql = "SELECT s.*, m.descricao as material_nome, m.codigo as material_codigo " +
                "FROM tb_saidas s " +
                "JOIN tb_materiais m ON s.material_id = m.id " +
                "WHERE s.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Saida s = new Saida();
                    s.setId(rs.getInt("id"));
                    s.setMaterialId(rs.getInt("material_id"));
                    s.setMaterialNome(rs.getString("material_nome"));
                    s.setMaterialCodigo(rs.getString("material_codigo"));
                    s.setDataSaida(LocalDate.parse(rs.getString("data_saida")));
                    s.setQuantidade(rs.getInt("quantidade_saida"));
                    s.setUsuarioId(rs.getInt("usuario_id"));
                    s.setObservacao(rs.getString("observacao"));
                    return s;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deletarPorId(int id) throws SQLException {
        String sql = "DELETE FROM tb_saidas WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
