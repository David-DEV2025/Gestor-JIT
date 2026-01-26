package com.gestorjit.limpeza.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EscalaItemLimpeza {
    private int id;
    private int escalaId;
    private int tarefaId;
    private String tarefaTipo;
    private String ambienteCodigo;
    private int funcionarioId;
    private String funcionarioNome;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private Integer substitutoFuncionarioId;
    private String substitutoFuncionarioNome;
    private String observacao;
    private LocalDateTime criadoEm;
    private Integer criadoPorUsuarioId;
    private boolean ativo = true;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEscalaId() {
        return escalaId;
    }

    public void setEscalaId(int escalaId) {
        this.escalaId = escalaId;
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

    public String getAmbienteCodigo() {
        return ambienteCodigo;
    }

    public void setAmbienteCodigo(String ambienteCodigo) {
        this.ambienteCodigo = ambienteCodigo;
    }

    public int getFuncionarioId() {
        return funcionarioId;
    }

    public void setFuncionarioId(int funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    public String getFuncionarioNome() {
        return funcionarioNome;
    }

    public void setFuncionarioNome(String funcionarioNome) {
        this.funcionarioNome = funcionarioNome;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public Integer getSubstitutoFuncionarioId() {
        return substitutoFuncionarioId;
    }

    public void setSubstitutoFuncionarioId(Integer substitutoFuncionarioId) {
        this.substitutoFuncionarioId = substitutoFuncionarioId;
    }

    public String getSubstitutoFuncionarioNome() {
        return substitutoFuncionarioNome;
    }

    public void setSubstitutoFuncionarioNome(String substitutoFuncionarioNome) {
        this.substitutoFuncionarioNome = substitutoFuncionarioNome;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public Integer getCriadoPorUsuarioId() {
        return criadoPorUsuarioId;
    }

    public void setCriadoPorUsuarioId(Integer criadoPorUsuarioId) {
        this.criadoPorUsuarioId = criadoPorUsuarioId;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
