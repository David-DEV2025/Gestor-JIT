package com.gestorjit.dao;

import com.gestorjit.model.Empresa;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpresaDAO {

    public void salvar(Empresa empresa) throws SQLException {
        String sql = "INSERT INTO tb_empresas (razao_social, ativo) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, empresa.getRazaoSocial());
            stmt.setInt(2, empresa.isAtivo() ? 1 : 0);
            stmt.executeUpdate();
        }
    }

    public void atualizar(Empresa empresa) throws SQLException {
        String sql = "UPDATE tb_empresas SET razao_social=?, ativo=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, empresa.getRazaoSocial());
            stmt.setInt(2, empresa.isAtivo() ? 1 : 0);
            stmt.setInt(3, empresa.getId());
            stmt.executeUpdate();
        }
    }

    public List<Empresa> listarTodas() {
        List<Empresa> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_empresas ORDER BY razao_social";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Empresa e = new Empresa();
                e.setId(rs.getInt("id"));
                e.setRazaoSocial(rs.getString("razao_social"));
                e.setAtivo(rs.getInt("ativo") == 1);
                lista.add(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Empresa buscarPorId(int id) {
        String sql = "SELECT * FROM tb_empresas WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Empresa e = new Empresa();
                    e.setId(rs.getInt("id"));
                    e.setRazaoSocial(rs.getString("razao_social"));
                    e.setAtivo(rs.getInt("ativo") == 1);
                    return e;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
