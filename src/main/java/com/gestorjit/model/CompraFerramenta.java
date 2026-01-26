package com.gestorjit.model;

import java.time.LocalDate;

public class CompraFerramenta {
    private int id;
    private int ferramentaId;
    private String ferramentaNome; // transitório
    private LocalDate dataCompra;
    private int quantidade;
    private double valorTotal;
    private String observacao;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFerramentaId() { return ferramentaId; }
    public void setFerramentaId(int ferramentaId) { this.ferramentaId = ferramentaId; }
    public String getFerramentaNome() { return ferramentaNome; }
    public void setFerramentaNome(String ferramentaNome) { this.ferramentaNome = ferramentaNome; }
    public LocalDate getDataCompra() { return dataCompra; }
    public void setDataCompra(LocalDate dataCompra) { this.dataCompra = dataCompra; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
