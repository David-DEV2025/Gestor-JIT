package com.gestorjit.dao;

import com.gestorjit.model.Material;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAO {

    public void salvar(Material material) throws SQLException {
        String sql = "INSERT INTO tb_materiais (codigo, descricao, unidade, estoque_minimo, estoque_maximo, estoque_fisico_total, saldo_empenho, saldo_suprimento, valor_unitario_estimado, quantidade_por_embalagem) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, material.getCodigo());
            stmt.setString(2, material.getDescricao());
            stmt.setString(3, material.getUnidade());
            stmt.setInt(4, material.getEstoqueMinimo());
            stmt.setInt(5, material.getEstoqueMaximo());
            stmt.setInt(6, material.getEstoqueFisicoTotal());
            stmt.setInt(7, material.getSaldoEmpenho());
            stmt.setInt(8, material.getSaldoSuprimento());
            stmt.setDouble(9, material.getValorUnitarioEstimado());
            stmt.setInt(10, material.getQuantidadePorEmbalagem());
            stmt.executeUpdate();
        }
    }

    public void atualizar(Material material) throws SQLException {
        String sql = "UPDATE tb_materiais SET codigo=?, descricao=?, unidade=?, estoque_minimo=?, estoque_maximo=?, estoque_fisico_total=?, saldo_empenho=?, saldo_suprimento=?, valor_unitario_estimado=?, quantidade_por_embalagem=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, material.getCodigo());
            stmt.setString(2, material.getDescricao());
            stmt.setString(3, material.getUnidade());
            stmt.setInt(4, material.getEstoqueMinimo());
            stmt.setInt(5, material.getEstoqueMaximo());
            stmt.setInt(6, material.getEstoqueFisicoTotal());
            stmt.setInt(7, material.getSaldoEmpenho());
            stmt.setInt(8, material.getSaldoSuprimento());
            stmt.setDouble(9, material.getValorUnitarioEstimado());
            stmt.setInt(10, material.getQuantidadePorEmbalagem());
            stmt.setInt(11, material.getId());
            stmt.executeUpdate();
        }
    }

    public List<Material> listarTodos() {
        List<Material> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_materiais";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Material m = new Material();
                m.setId(rs.getInt("id"));
                m.setCodigo(rs.getString("codigo"));
                m.setDescricao(rs.getString("descricao"));
                m.setUnidade(rs.getString("unidade"));
                m.setEstoqueMinimo(rs.getInt("estoque_minimo"));
                m.setEstoqueMaximo(rs.getInt("estoque_maximo"));
                m.setEstoqueFisicoTotal(rs.getInt("estoque_fisico_total"));
                m.setSaldoEmpenho(rs.getInt("saldo_empenho"));
                m.setSaldoSuprimento(rs.getInt("saldo_suprimento"));
                m.setValorUnitarioEstimado(rs.getDouble("valor_unitario_estimado"));
                m.setQuantidadePorEmbalagem(rs.getInt("quantidade_por_embalagem"));
                lista.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Material buscarPorId(int id) {
        String sql = "SELECT * FROM tb_materiais WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Material m = new Material();
                    m.setId(rs.getInt("id"));
                    m.setCodigo(rs.getString("codigo"));
                    m.setDescricao(rs.getString("descricao"));
                    m.setUnidade(rs.getString("unidade"));
                    m.setEstoqueMinimo(rs.getInt("estoque_minimo"));
                    m.setEstoqueMaximo(rs.getInt("estoque_maximo"));
                    m.setEstoqueFisicoTotal(rs.getInt("estoque_fisico_total"));
                    m.setSaldoEmpenho(rs.getInt("saldo_empenho"));
                    m.setSaldoSuprimento(rs.getInt("saldo_suprimento"));
                    m.setValorUnitarioEstimado(rs.getDouble("valor_unitario_estimado"));
                    m.setQuantidadePorEmbalagem(rs.getInt("quantidade_por_embalagem"));
                    return m;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Não encontrado
    }

    // Método para buscar por código ou descrição (usado em filtros)
    public List<Material> buscar(String termo) {
        List<Material> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_materiais WHERE codigo LIKE ? OR descricao LIKE ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            String likeTerm = "%" + termo + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Material m = new Material();
                    m.setId(rs.getInt("id"));
                    m.setCodigo(rs.getString("codigo"));
                    m.setDescricao(rs.getString("descricao"));
                    m.setUnidade(rs.getString("unidade"));
                    m.setEstoqueMinimo(rs.getInt("estoque_minimo"));
                    m.setEstoqueMaximo(rs.getInt("estoque_maximo"));
                    m.setEstoqueFisicoTotal(rs.getInt("estoque_fisico_total"));
                    m.setSaldoEmpenho(rs.getInt("saldo_empenho"));
                    m.setSaldoSuprimento(rs.getInt("saldo_suprimento"));
                    m.setValorUnitarioEstimado(rs.getDouble("valor_unitario_estimado"));
                    m.setQuantidadePorEmbalagem(rs.getInt("quantidade_por_embalagem"));
                    lista.add(m);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
