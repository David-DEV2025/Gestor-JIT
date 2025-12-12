package com.gestorjit.dao;

import com.gestorjit.model.Entrada;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EntradaDAO {

    public void salvar(Entrada entrada) throws SQLException {
        String sql = "INSERT INTO tb_entradas (material_id, tipo, data_entrada, quantidade_entrada, valor_unitario, valor_total) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, entrada.getMaterialId());
            stmt.setString(2, entrada.getTipo());
            stmt.setString(3, entrada.getDataEntrada().toString());
            stmt.setInt(4, entrada.getQuantidade());
            stmt.setDouble(5, entrada.getValorUnitario());
            stmt.setDouble(6, entrada.getValorTotal());
            stmt.executeUpdate();
        }
    }
    
    public List<Entrada> listarTodas() {
        List<Entrada> lista = new ArrayList<>();
        String sql = "SELECT e.*, m.descricao as material_nome FROM tb_entradas e JOIN tb_materiais m ON e.material_id = m.id ORDER BY e.data_entrada DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Entrada e = new Entrada();
                e.setId(rs.getInt("id"));
                e.setMaterialId(rs.getInt("material_id"));
                e.setMaterialNome(rs.getString("material_nome"));
                e.setTipo(rs.getString("tipo"));
                e.setDataEntrada(LocalDate.parse(rs.getString("data_entrada")));
                e.setQuantidade(rs.getInt("quantidade_entrada"));
                e.setValorUnitario(rs.getDouble("valor_unitario"));
                e.setValorTotal(rs.getDouble("valor_total"));
                lista.add(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
