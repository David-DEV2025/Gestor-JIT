package com.gestorjit.limpeza.model;

public class RelatorioConsumoLinha {
    private String dataHora;
    private String servidor;
    private String ambiente;
    private String tarefa;
    private String materialCodigo;
    private String materialDescricao;
    private int quantidadeUnidades;
    private double valorUnitarioEstimado;

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public String getServidor() {
        return servidor;
    }

    public void setServidor(String servidor) {
        this.servidor = servidor;
    }

    public String getAmbiente() {
        return ambiente;
    }

    public void setAmbiente(String ambiente) {
        this.ambiente = ambiente;
    }

    public String getTarefa() {
        return tarefa;
    }

    public void setTarefa(String tarefa) {
        this.tarefa = tarefa;
    }

    public String getMaterialCodigo() {
        return materialCodigo;
    }

    public void setMaterialCodigo(String materialCodigo) {
        this.materialCodigo = materialCodigo;
    }

    public String getMaterialDescricao() {
        return materialDescricao;
    }

    public void setMaterialDescricao(String materialDescricao) {
        this.materialDescricao = materialDescricao;
    }

    public int getQuantidadeUnidades() {
        return quantidadeUnidades;
    }

    public void setQuantidadeUnidades(int quantidadeUnidades) {
        this.quantidadeUnidades = quantidadeUnidades;
    }

    public double getValorUnitarioEstimado() {
        return valorUnitarioEstimado;
    }

    public void setValorUnitarioEstimado(double valorUnitarioEstimado) {
        this.valorUnitarioEstimado = valorUnitarioEstimado;
    }

    public double getValorTotalEstimado() {
        return valorUnitarioEstimado * quantidadeUnidades;
    }
}
