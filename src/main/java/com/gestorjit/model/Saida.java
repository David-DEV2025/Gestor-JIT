package com.gestorjit.model;

import java.time.LocalDate;

/**
 * Saída de Material (Requisição Normal)
 * Sempre debita APENAS do estoque físico.
 * NÃO há mais "tipo de abatimento" (EMPENHO/SUPRIMENTO) - essa lógica foi
 * removida.
 */
public class Saida {
    private int id;
    private int materialId;
    private String materialNome; // Transiente
    private String materialCodigo; // Transiente
    private LocalDate dataSaida;
    private int quantidade;
    private int usuarioId;
    private String observacao;
    
    private String solicitanteNome = "N/D";
    private String destino = "";

    public Saida() {
        this.dataSaida = LocalDate.now();
    }

    public String getSolicitanteNome() {
        return solicitanteNome;
    }

    public void setSolicitanteNome(String solicitanteNome) {
        this.solicitanteNome = solicitanteNome;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMaterialId() {
        return materialId;
    }

    public void setMaterialId(int materialId) {
        this.materialId = materialId;
    }

    public String getMaterialNome() {
        return materialNome;
    }

    public void setMaterialNome(String materialNome) {
        this.materialNome = materialNome;
    }

    public String getMaterialCodigo() {
        return materialCodigo;
    }

    public void setMaterialCodigo(String materialCodigo) {
        this.materialCodigo = materialCodigo;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(LocalDate dataSaida) {
        this.dataSaida = dataSaida;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}