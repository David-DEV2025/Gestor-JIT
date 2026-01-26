package com.gestorjit.limpeza.dao;

import com.gestorjit.limpeza.model.AmbienteLimpeza;
import com.gestorjit.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AmbienteLimpezaDAO {

    public void salvar(AmbienteLimpeza ambiente) throws SQLException {
        String sql = "INSERT INTO tb_limpeza_ambientes (codigo, descricao, setor, ativo) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ambiente.getCodigo());
            ps.setString(2, ambiente.getDescricao());
            ps.setString(3, ambiente.getSetor());
            ps.setInt(4, ambiente.isAtivo() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void atualizar(AmbienteLimpeza ambiente) throws SQLException {
        String sql = "UPDATE tb_limpeza_ambientes SET codigo=?, descricao=?, setor=?, ativo=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ambiente.getCodigo());
            ps.setString(2, ambiente.getDescricao());
            ps.setString(3, ambiente.getSetor());
            ps.setInt(4, ambiente.isAtivo() ? 1 : 0);
            ps.setInt(5, ambiente.getId());
            ps.executeUpdate();
        }
    }

    public List<AmbienteLimpeza> listarTodos() {
        List<AmbienteLimpeza> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_limpeza_ambientes ORDER BY codigo";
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

    public AmbienteLimpeza buscarPorId(int id) {
        String sql = "SELECT * FROM tb_limpeza_ambientes WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private AmbienteLimpeza mapear(ResultSet rs) throws SQLException {
        AmbienteLimpeza a = new AmbienteLimpeza();
        a.setId(rs.getInt("id"));
        a.setCodigo(rs.getString("codigo"));
        a.setDescricao(rs.getString("descricao"));
        a.setSetor(rs.getString("setor"));
        a.setAtivo(rs.getInt("ativo") == 1);
        return a;
    }
}
