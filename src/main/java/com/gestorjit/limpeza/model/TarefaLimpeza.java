package com.gestorjit.limpeza.model;

public class TarefaLimpeza {
    private int id;
    private int ambienteId;
    private String ambienteCodigo;
    private String ambienteDescricao;
    private String tipo;
    private int frequenciaDiaria = 1;
    private Integer tempoEstimadoMin;
    private String observacoes;
    private boolean ativo = true;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAmbienteId() {
        return ambienteId;
    }

    public void setAmbienteId(int ambienteId) {
        this.ambienteId = ambienteId;
    }

    public String getAmbienteCodigo() {
        return ambienteCodigo;
    }

    public void setAmbienteCodigo(String ambienteCodigo) {
        this.ambienteCodigo = ambienteCodigo;
    }

    public String getAmbienteDescricao() {
        return ambienteDescricao;
    }

    public void setAmbienteDescricao(String ambienteDescricao) {
        this.ambienteDescricao = ambienteDescricao;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getFrequenciaDiaria() {
        return frequenciaDiaria;
    }

    public void setFrequenciaDiaria(int frequenciaDiaria) {
        this.frequenciaDiaria = frequenciaDiaria;
    }

    public Integer getTempoEstimadoMin() {
        return tempoEstimadoMin;
    }

    public void setTempoEstimadoMin(Integer tempoEstimadoMin) {
        this.tempoEstimadoMin = tempoEstimadoMin;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        String amb = ambienteCodigo != null ? ambienteCodigo : String.valueOf(ambienteId);
        String t = tipo != null ? tipo : "";
        return amb + " - " + t;
    }
}
