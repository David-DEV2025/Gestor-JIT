package com.gestorjit.dao;

import com.gestorjit.model.ItemPedidoCompra;
import com.gestorjit.model.PedidoCompra;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoCompraDAO {

    public int salvar(PedidoCompra pedido) throws SQLException {
        String sql = "INSERT INTO tb_pedidos_compra (numero_pedido, data_geracao, status, observacao, gerado_automaticamente) VALUES (?, ?, ?, ?, ?)";
        int generatedId = -1;

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int numero = new com.gestorjit.dao.SequenciaDAO().proximo("PEDIDO_COMPRA");
            stmt.setInt(1, numero);
            stmt.setString(2, pedido.getDataGeracao().toString());
            stmt.setString(3, pedido.getStatus());
            stmt.setString(4, pedido.getObservacao());
            stmt.setInt(5, pedido.isGeradoAutomaticamente() ? 1 : 0);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    generatedId = rs.getInt(1);
                    pedido.setId(generatedId);
                    pedido.setNumeroPedido(numero);
                }
            }
        }

        // Salvar Itens
        if (generatedId != -1 && pedido.getItens() != null) {
            salvarItens(generatedId, pedido.getItens());
        }

        return generatedId;
    }

    private void salvarItens(int pedidoId, List<ItemPedidoCompra> itens) throws SQLException {
        String sql = "INSERT INTO tb_itens_pedido_compra (pedido_id, material_id, quantidade_sugerida, quantidade_final, justificativa) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (ItemPedidoCompra item : itens) {
                stmt.setInt(1, pedidoId);
                stmt.setInt(2, item.getMaterialId());
                stmt.setInt(3, item.getQuantidadeSugerida());
                stmt.setInt(4, item.getQuantidadeFinal());
                stmt.setString(5, item.getJustificativa());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    public void atualizarStatus(int id, String novoStatus) throws SQLException {
        String sql = "UPDATE tb_pedidos_compra SET status=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novoStatus);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    public List<PedidoCompra> listarTodos() {
        List<PedidoCompra> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_pedidos_compra ORDER BY data_geracao DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PedidoCompra p = new PedidoCompra();
                p.setId(rs.getInt("id"));
                try { p.setNumeroPedido(rs.getInt("numero_pedido")); } catch (Exception ignored) {}
                p.setDataGeracao(LocalDate.parse(rs.getString("data_geracao")));
                p.setStatus(rs.getString("status"));
                p.setObservacao(rs.getString("observacao"));
                p.setGeradoAutomaticamente(rs.getInt("gerado_automaticamente") == 1);
                // Carregar itens sob demanda ou eager? Por enquanto lazy (separado)
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<ItemPedidoCompra> listarItensPorPedido(int pedidoId) {
        List<ItemPedidoCompra> lista = new ArrayList<>();
        String sql = "SELECT i.*, m.descricao as material_nome, m.codigo as material_codigo, m.unidade as material_unidade "
                +
                "FROM tb_itens_pedido_compra i JOIN tb_materiais m ON i.material_id = m.id WHERE i.pedido_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pedidoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ItemPedidoCompra item = new ItemPedidoCompra();
                    item.setId(rs.getInt("id"));
                    item.setPedidoId(rs.getInt("pedido_id"));
                    item.setMaterialId(rs.getInt("material_id"));
                    item.setMaterialNome(rs.getString("material_nome"));
                    item.setMaterialCodigo(rs.getString("material_codigo"));
                    item.setMaterialUnidade(rs.getString("material_unidade"));
                    item.setQuantidadeSugerida(rs.getInt("quantidade_sugerida"));
                    item.setQuantidadeFinal(rs.getInt("quantidade_final"));
                    item.setJustificativa(rs.getString("justificativa"));
                    lista.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
