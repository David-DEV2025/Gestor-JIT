package com.gestorjit.service;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.PedidoCompraDAO;
import com.gestorjit.model.ItemPedidoCompra;
import com.gestorjit.model.Material;
import com.gestorjit.model.PedidoCompra;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class PedidoCompraService {

    private final PedidoCompraDAO pedidoDAO;
    private final MaterialDAO materialDAO;

    public PedidoCompraService() {
        this.pedidoDAO = new PedidoCompraDAO();
        this.materialDAO = new MaterialDAO();
    }

    /**
     * Gera um pedido de compra automático contendo todos os itens abaixo do estoque
     * mínimo.
     * Retorna o ID do pedido gerado ou -1 se não houver itens para comprar.
     */
    public int gerarPedidoAutomatico() throws SQLException {
        List<Material> materiaisBaixoEstoque = materialDAO.listarTodos().stream()
                .filter(m -> m.getEstoqueMinimo() > 0 && m.getEstoqueFisicoTotal() <= m.getEstoqueMinimo())
                .collect(Collectors.toList());

        if (materiaisBaixoEstoque.isEmpty()) {
            return -1;
        }

        PedidoCompra pedido = new PedidoCompra();
        pedido.setGeradoAutomaticamente(true);
        pedido.setObservacao("Gerado automaticamente pelo sistema (Estoque Mínimo).");

        for (Material m : materiaisBaixoEstoque) {
            // Sugestão de compra: Recompor até o dobro do mínimo ou uma regra definida
            // Regra simples: Comprar (Mínimo * 2) - Atual
            int sugestao = (m.getEstoqueMinimo() * 2) - m.getEstoqueFisicoTotal();
            if (sugestao <= 0)
                sugestao = m.getEstoqueMinimo(); // Fallback

            // Ajustar para embalagens
            if (m.getQuantidadePorEmbalagem() > 1) {
                // Arredondar para cima para fechar embalagem
                int resto = sugestao % m.getQuantidadePorEmbalagem();
                if (resto > 0) {
                    sugestao += (m.getQuantidadePorEmbalagem() - resto);
                }
            }

            ItemPedidoCompra item = new ItemPedidoCompra(m.getId(), sugestao);
            pedido.adicionarItem(item);
        }

        return pedidoDAO.salvar(pedido);
    }

    /**
     * Salva um pedido manual.
     */
    public void salvarPedidoManual(PedidoCompra pedido) throws SQLException {
        if (pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("O pedido deve conter pelo menos um item.");
        }
        pedidoDAO.salvar(pedido);
    }

    public List<PedidoCompra> listarPedidos() {
        return pedidoDAO.listarTodos();
    }

    public List<ItemPedidoCompra> listarItensPedido(int pedidoId) {
        return pedidoDAO.listarItensPorPedido(pedidoId);
    }
}
