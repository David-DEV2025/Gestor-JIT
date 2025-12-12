package com.gestorjit.service;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.PedidoLiquidacaoDAO;
import com.gestorjit.model.Material;
import com.gestorjit.model.PedidoLiquidacao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LiquidacaoService {

    private final PedidoLiquidacaoDAO pedidoDAO;
    private final MaterialDAO materialDAO;

    public LiquidacaoService() {
        this.pedidoDAO = new PedidoLiquidacaoDAO();
        this.materialDAO = new MaterialDAO();
    }

    /**
     * Registra um novo Pedido de Liquidação de Empenho.
     * 1. Debita o SQE (Saldo Quota de Empenho).
     * 2. Se entrada imediata: credita estoque físico e marca como RECEBIDO.
     * 3. Se aguardar: marca como PENDENTE (estoque físico não muda).
     */
    public void registrarPedido(PedidoLiquidacao pedido) throws SQLException {
        Material material = materialDAO.buscarPorId(pedido.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        // 1. Debitar do SQE (Quota)
        int saldoEmpenhoAtual = material.getSaldoEmpenho();
        int qtd = pedido.getQuantidade();

        if (saldoEmpenhoAtual < qtd) {
            throw new IllegalStateException("Saldo de Empenho insuficiente! Saldo atual: " + saldoEmpenhoAtual);
        }

        material.setSaldoEmpenho(saldoEmpenhoAtual - qtd);

        // 2. Verificar Entrada Física
        if (pedido.isEntradaFisicaImediata()) {
            pedido.setStatus("RECEBIDO");
            pedido.setDataEntradaFisica(LocalDate.now());

            // Credita no Estoque Físico
            // Nota: Se quiser manter histórico de 'Entrada', poderia gerar um registro em
            // tb_entradas aqui também.
            // Por simplicidade, atualizamos o saldo direto, como um 'Suprimento' interno.
            material.setEstoqueFisicoTotal(material.getEstoqueFisicoTotal() + qtd);
            material.setSaldoSuprimento(material.getSaldoSuprimento() + qtd); // Contabiliza como entrada efetiva
        } else {
            pedido.setStatus("PENDENTE");
            pedido.setDataEntradaFisica(null);
        }

        // Persistir
        pedidoDAO.salvar(pedido);
        materialDAO.atualizar(material);
    }

    /**
     * Confirma o recebimento físico de um pedido pendente.
     */
    public void confirmarRecebimento(int pedidoId) throws SQLException {
        // Buscar pedido sem o join completo primeiro, ou usar o listarPendentes e
        // filtrar
        // Como o DAO atual só tem listarTodos/listarPendentes, vamos buscar na lista
        // completa por enquanto ou implementar buscarPorId no DAO
        // (O DAO implementado tem buscarPorId? Não, vou adicionar ou usar listarTodos)

        // Melhor abordagem: adicionar buscarPorId ao DAO ou usar listarTodos e filtrar
        // (ineficiente mas funciona p/ MVP)
        // O Usuario DAO tem buscarPorId, o PedidoLiquidacaoDAO não.
        // Vou assumir que o controller passará o objeto PedidoLiquidacao completo já
        // selecionado da tabela.

        // Se precisar recarregar do banco:
        // PedidoLiquidacao pedido = pedidoDAO.buscarPorId(pedidoId);
    }

    // Sobrecarga aceitando o objeto já carregado da tela
    public void confirmarRecebimento(PedidoLiquidacao pedido) throws SQLException {
        if (!pedido.isPendente()) {
            throw new IllegalStateException("Este pedido não está pendente de recebimento.");
        }

        Material material = materialDAO.buscarPorId(pedido.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        // Atualizar Pedido
        pedido.setStatus("RECEBIDO");
        pedido.setDataEntradaFisica(LocalDate.now());

        // Atualizar Estoque Físico
        material.setEstoqueFisicoTotal(material.getEstoqueFisicoTotal() + pedido.getQuantidade());
        material.setSaldoSuprimento(material.getSaldoSuprimento() + pedido.getQuantidade());

        // Persistir
        pedidoDAO.atualizar(pedido);
        materialDAO.atualizar(material);
    }

    public List<PedidoLiquidacao> listarPendentes() {
        return pedidoDAO.listarPendentes();
    }

    public List<PedidoLiquidacao> listarTodos() {
        return pedidoDAO.listarTodos();
    }
}
