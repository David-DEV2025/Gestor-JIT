package com.gestorjit.model;

import java.time.LocalDate;

/**
 * Saída por Desperdício
 * Representa uma saída de material por motivo de desperdício (vencido,
 * estragado, etc.)
 * Sempre debita do estoque físico e exige justificativa obrigatória.
 */
public class SaidaDesperdicio {
    private int id;
    private int materialId;
    private String materialNome; // Transiente, para exibição
    private String materialCodigo; // Transiente, para exibição
    private int quantidade;
    private LocalDate dataSaida;
    private String motivo; // VENCIDO, ESTRAGADO, MOFADO, DANIFICADO, OUTRO
    private String justificativa; // Descrição detalhada obrigatória
    private int usuarioId;
    private boolean selecionado;

    public SaidaDesperdicio() {
        this.dataSaida = LocalDate.now();
    }
    
    public javafx.beans.property.BooleanProperty selecionadoProperty() {
        return new javafx.beans.property.SimpleBooleanProperty(this, "selecionado", selecionado);
    }
    
    public boolean isSelecionado() {
        return selecionado;
    }
    
    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
    }

    // Constantes de Motivo
    public static final String MOTIVO_VENCIDO = "VENCIDO";
    public static final String MOTIVO_ESTRAGADO = "ESTRAGADO";
    public static final String MOTIVO_MOFADO = "MOFADO";
    public static final String MOTIVO_DANIFICADO = "DANIFICADO";
    public static final String MOTIVO_OUTRO = "OUTRO";

    public static String[] getMotivosDisponiveis() {
        return new String[] { MOTIVO_VENCIDO, MOTIVO_ESTRAGADO, MOTIVO_MOFADO, MOTIVO_DANIFICADO, MOTIVO_OUTRO };
    }

    // Getters e Setters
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

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(LocalDate dataSaida) {
        this.dataSaida = dataSaida;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }
}
