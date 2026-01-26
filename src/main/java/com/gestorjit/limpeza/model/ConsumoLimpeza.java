package com.gestorjit.limpeza.model;

import java.time.LocalDateTime;

public class ConsumoLimpeza {
    private int id;
    private int execucaoId;
    private int saidaId;
    private int materialId;
    private String materialCodigo;
    private String materialDescricao;
    private int quantidadeUnidades;
    private LocalDateTime dataHora;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExecucaoId() {
        return execucaoId;
    }

    public void setExecucaoId(int execucaoId) {
        this.execucaoId = execucaoId;
    }

    public int getSaidaId() {
        return saidaId;
    }

    public void setSaidaId(int saidaId) {
        this.saidaId = saidaId;
    }

    public int getMaterialId() {
        return materialId;
    }

    public void setMaterialId(int materialId) {
        this.materialId = materialId;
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

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
