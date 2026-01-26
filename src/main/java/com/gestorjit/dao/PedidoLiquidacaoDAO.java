package com.gestorjit.dao;

import com.gestorjit.model.PedidoLiquidacao;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoLiquidacaoDAO {

    public void salvar(PedidoLiquidacao pedido) throws SQLException {
        String sql = "INSERT INTO tb_pedidos_liquidacao (numero_liquidacao, material_id, quantidade, data_pedido, entrada_fisica_imediata, data_entrada_fisica, status, observacao, usuario_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            int numero = new com.gestorjit.dao.SequenciaDAO().proximo("LIQUIDACAO");
            stmt.setInt(1, numero);
            stmt.setInt(2, pedido.getMaterialId());
            stmt.setInt(3, pedido.getQuantidade());
            stmt.setString(4, pedido.getDataPedido().toString());
            stmt.setInt(5, pedido.isEntradaFisicaImediata() ? 1 : 0);
            stmt.setString(6, pedido.getDataEntradaFisica() != null ? pedido.getDataEntradaFisica().toString() : null);
            stmt.setString(7, pedido.getStatus());
            stmt.setString(8, pedido.getObservacao());
            stmt.setInt(9, pedido.getUsuarioId());
            stmt.executeUpdate();
        }
    }

    public void atualizar(PedidoLiquidacao pedido) throws SQLException {
        String sql = "UPDATE tb_pedidos_liquidacao SET material_id=?, quantidade=?, data_pedido=?, entrada_fisica_imediata=?, data_entrada_fisica=?, status=?, observacao=?, usuario_id=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pedido.getMaterialId());
            stmt.setInt(2, pedido.getQuantidade());
            stmt.setString(3, pedido.getDataPedido().toString());
            stmt.setInt(4, pedido.isEntradaFisicaImediata() ? 1 : 0);
            stmt.setString(5, pedido.getDataEntradaFisica() != null ? pedido.getDataEntradaFisica().toString() : null);
            stmt.setString(6, pedido.getStatus());
            stmt.setString(7, pedido.getObservacao());
            stmt.setInt(8, pedido.getUsuarioId());
            stmt.setInt(9, pedido.getId());
            stmt.executeUpdate();
        }
    }

    public List<PedidoLiquidacao> listarTodos() {
        List<PedidoLiquidacao> lista = new ArrayList<>();
        String sql = "SELECT p.*, m.descricao as material_nome, m.codigo as material_codigo FROM tb_pedidos_liquidacao p JOIN tb_materiais m ON p.material_id = m.id ORDER BY p.data_pedido DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PedidoLiquidacao p = new PedidoLiquidacao();
                p.setId(rs.getInt("id"));
                try { p.setNumeroLiquidacao(rs.getInt("numero_liquidacao")); } catch (Exception ignored) {}
                p.setMaterialId(rs.getInt("material_id"));
                p.setMaterialNome(rs.getString("material_nome"));
                p.setMaterialCodigo(rs.getString("material_codigo"));
                p.setQuantidade(rs.getInt("quantidade"));
                p.setDataPedido(LocalDate.parse(rs.getString("data_pedido")));
                p.setEntradaFisicaImediata(rs.getInt("entrada_fisica_imediata") == 1);
                String dataEntrada = rs.getString("data_entrada_fisica");
                if (dataEntrada != null) {
                    p.setDataEntradaFisica(LocalDate.parse(dataEntrada));
                }
                p.setStatus(rs.getString("status"));
                p.setObservacao(rs.getString("observacao"));
                p.setUsuarioId(rs.getInt("usuario_id"));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<PedidoLiquidacao> listarPendentes() {
        List<PedidoLiquidacao> lista = new ArrayList<>();
        String sql = "SELECT p.*, m.descricao as material_nome, m.codigo as material_codigo FROM tb_pedidos_liquidacao p JOIN tb_materiais m ON p.material_id = m.id WHERE p.status = 'PENDENTE' ORDER BY p.data_pedido";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PedidoLiquidacao p = new PedidoLiquidacao();
                p.setId(rs.getInt("id"));
                p.setMaterialId(rs.getInt("material_id"));
                p.setMaterialNome(rs.getString("material_nome"));
                p.setMaterialCodigo(rs.getString("material_codigo"));
                p.setQuantidade(rs.getInt("quantidade"));
                p.setDataPedido(LocalDate.parse(rs.getString("data_pedido")));
                p.setEntradaFisicaImediata(rs.getInt("entrada_fisica_imediata") == 1);
                String dataEntrada = rs.getString("data_entrada_fisica");
                if (dataEntrada != null) {
                    p.setDataEntradaFisica(LocalDate.parse(dataEntrada));
                }
                p.setStatus(rs.getString("status"));
                p.setObservacao(rs.getString("observacao"));
                p.setUsuarioId(rs.getInt("usuario_id"));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
