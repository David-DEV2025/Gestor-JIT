package com.gestorjit.dao;

import com.gestorjit.model.CompraFerramenta;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompraFerramentaDAO {

    public void salvar(CompraFerramenta c) throws SQLException {
        String sql = "INSERT INTO tb_compras_ferramentas (ferramenta_id, data_compra, quantidade, valor_total, observacao) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, c.getFerramentaId());
            stmt.setString(2, c.getDataCompra().toString());
            stmt.setInt(3, c.getQuantidade());
            stmt.setDouble(4, c.getValorTotal());
            stmt.setString(5, c.getObservacao());
            stmt.executeUpdate();
        }
    }

    public List<CompraFerramenta> listarTodas() {
        List<CompraFerramenta> lista = new ArrayList<>();
        String sql = "SELECT c.*, f.descricao AS ferramenta_nome FROM tb_compras_ferramentas c JOIN tb_ferramentas f ON f.id=c.ferramenta_id ORDER BY c.data_compra DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CompraFerramenta c = new CompraFerramenta();
                c.setId(rs.getInt("id"));
                c.setFerramentaId(rs.getInt("ferramenta_id"));
                c.setFerramentaNome(rs.getString("ferramenta_nome"));
                c.setDataCompra(java.time.LocalDate.parse(rs.getString("data_compra")));
                c.setQuantidade(rs.getInt("quantidade"));
                c.setValorTotal(rs.getDouble("valor_total"));
                c.setObservacao(rs.getString("observacao"));
                lista.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
