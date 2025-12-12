package com.gestorjit.dao;

import com.gestorjit.model.Ferramenta;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FerramentaDAO {

    public void salvar(Ferramenta ferramenta) throws SQLException {
        String sql = "INSERT INTO tb_ferramentas (codigo, descricao, bem_patrimonial, numero_bp, quantidade_total, quantidade_disponivel, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ferramenta.getCodigo());
            stmt.setString(2, ferramenta.getDescricao());
            stmt.setInt(3, ferramenta.isBemPatrimonial() ? 1 : 0);
            stmt.setString(4, ferramenta.getNumeroBP());
            stmt.setInt(5, ferramenta.getQuantidadeTotal());
            stmt.setInt(6, ferramenta.getQuantidadeDisponivel());
            stmt.setString(7, ferramenta.getStatus());
            stmt.executeUpdate();
        }
    }

    public void atualizar(Ferramenta ferramenta) throws SQLException {
        String sql = "UPDATE tb_ferramentas SET codigo=?, descricao=?, bem_patrimonial=?, numero_bp=?, quantidade_total=?, quantidade_disponivel=?, status=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ferramenta.getCodigo());
            stmt.setString(2, ferramenta.getDescricao());
            stmt.setInt(3, ferramenta.isBemPatrimonial() ? 1 : 0);
            stmt.setString(4, ferramenta.getNumeroBP());
            stmt.setInt(5, ferramenta.getQuantidadeTotal());
            stmt.setInt(6, ferramenta.getQuantidadeDisponivel());
            stmt.setString(7, ferramenta.getStatus());
            stmt.setInt(8, ferramenta.getId());
            stmt.executeUpdate();
        }
    }

    public List<Ferramenta> listarTodas() {
        List<Ferramenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_ferramentas ORDER BY descricao";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Ferramenta f = new Ferramenta();
                f.setId(rs.getInt("id"));
                f.setCodigo(rs.getString("codigo"));
                f.setDescricao(rs.getString("descricao"));
                f.setBemPatrimonial(rs.getInt("bem_patrimonial") == 1);
                f.setNumeroBP(rs.getString("numero_bp"));
                f.setQuantidadeTotal(rs.getInt("quantidade_total"));
                f.setQuantidadeDisponivel(rs.getInt("quantidade_disponivel"));
                f.setStatus(rs.getString("status"));
                lista.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Ferramenta buscarPorId(int id) {
        String sql = "SELECT * FROM tb_ferramentas WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Ferramenta f = new Ferramenta();
                    f.setId(rs.getInt("id"));
                    f.setCodigo(rs.getString("codigo"));
                    f.setDescricao(rs.getString("descricao"));
                    f.setBemPatrimonial(rs.getInt("bem_patrimonial") == 1);
                    f.setNumeroBP(rs.getString("numero_bp"));
                    f.setQuantidadeTotal(rs.getInt("quantidade_total"));
                    f.setQuantidadeDisponivel(rs.getInt("quantidade_disponivel"));
                    f.setStatus(rs.getString("status"));
                    return f;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
