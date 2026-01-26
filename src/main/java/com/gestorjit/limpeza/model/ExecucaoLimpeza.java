package com.gestorjit.limpeza.model;

import java.time.LocalDateTime;

public class ExecucaoLimpeza {
    private int id;
    private Integer escalaItemId;
    private int tarefaId;
    private String tarefaTipo;
    private int ambienteId;
    private String ambienteCodigo;
    private int executorFuncionarioId;
    private String executorNome;
    private LocalDateTime dataHora;
    private String observacao;
    private String divergencia;
    private Integer usuarioId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getEscalaItemId() {
        return escalaItemId;
    }

    public void setEscalaItemId(Integer escalaItemId) {
        this.escalaItemId = escalaItemId;
    }

    public int getTarefaId() {
        return tarefaId;
    }

    public void setTarefaId(int tarefaId) {
        this.tarefaId = tarefaId;
    }

    public String getTarefaTipo() {
        return tarefaTipo;
    }

    public void setTarefaTipo(String tarefaTipo) {
        this.tarefaTipo = tarefaTipo;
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

    public int getExecutorFuncionarioId() {
        return executorFuncionarioId;
    }

    public void setExecutorFuncionarioId(int executorFuncionarioId) {
        this.executorFuncionarioId = executorFuncionarioId;
    }

    public String getExecutorNome() {
        return executorNome;
    }

    public void setExecutorNome(String executorNome) {
        this.executorNome = executorNome;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getDivergencia() {
        return divergencia;
    }

    public void setDivergencia(String divergencia) {
        this.divergencia = divergencia;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }
}
