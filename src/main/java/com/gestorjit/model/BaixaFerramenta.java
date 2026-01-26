package com.gestorjit.model;

import java.time.LocalDate;

public class BaixaFerramenta {
    private int id;
    private int ferramentaId;
    private int funcionarioId;
    private LocalDate dataBaixa;
    private int quantidade;
    private String motivo; // DESGASTE_NORMAL, MAL_USO
    private String observacao;
    private boolean selecionado;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFerramentaId() { return ferramentaId; }
    public void setFerramentaId(int ferramentaId) { this.ferramentaId = ferramentaId; }
    public int getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(int funcionarioId) { this.funcionarioId = funcionarioId; }
    public LocalDate getDataBaixa() { return dataBaixa; }
    public void setDataBaixa(LocalDate dataBaixa) { this.dataBaixa = dataBaixa; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public boolean isSelecionado() { return selecionado; }
    public void setSelecionado(boolean selecionado) { this.selecionado = selecionado; }
    public javafx.beans.property.BooleanProperty selecionadoProperty() {
        return new javafx.beans.property.SimpleBooleanProperty(this, "selecionado", selecionado);
    }
}
