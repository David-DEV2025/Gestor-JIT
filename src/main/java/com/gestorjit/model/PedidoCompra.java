package com.gestorjit.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido de Compra
 * Pode ser gerado automaticamente (itens no estoque mínimo) ou manualmente.
 */
public class PedidoCompra {
    private int id;
    private int numeroPedido;
    private LocalDate dataGeracao;
    private String status; // RASCUNHO, ENVIADO, CONCLUIDO
    private String observacao;
    private boolean geradoAutomaticamente;
    private List<ItemPedidoCompra> itens;

    public PedidoCompra() {
        this.dataGeracao = LocalDate.now();
        this.status = "RASCUNHO";
        this.itens = new ArrayList<>();
    }

    // Constantes de Status
    public static final String STATUS_RASCUNHO = "RASCUNHO";
    public static final String STATUS_ENVIADO = "ENVIADO";
    public static final String STATUS_CONCLUIDO = "CONCLUIDO";

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public int getNumeroPedido() { return numeroPedido; }
    public void setNumeroPedido(int numeroPedido) { this.numeroPedido = numeroPedido; }

    public LocalDate getDataGeracao() {
        return dataGeracao;
    }

    public void setDataGeracao(LocalDate dataGeracao) {
        this.dataGeracao = dataGeracao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public boolean isGeradoAutomaticamente() {
        return geradoAutomaticamente;
    }

    public void setGeradoAutomaticamente(boolean geradoAutomaticamente) {
        this.geradoAutomaticamente = geradoAutomaticamente;
    }

    public List<ItemPedidoCompra> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoCompra> itens) {
        this.itens = itens;
    }

    public void adicionarItem(ItemPedidoCompra item) {
        this.itens.add(item);
    }

    public int getTotalItens() {
        return itens.size();
    }
}
