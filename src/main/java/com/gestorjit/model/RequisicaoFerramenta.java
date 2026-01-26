package com.gestorjit.model;

import java.time.LocalDate;

/**
 * Requisição de Ferramenta
 * Representa o empréstimo de uma ferramenta para um funcionário.
 * Inclui termo de compromisso sobre débito em caso de extravio.
 */
public class RequisicaoFerramenta {
    private int id;
    private int ferramentaId;
    private String ferramentaNome; // Transiente
    private String ferramentaCodigo; // Transiente
    private int funcionarioId;
    private String funcionarioNome; // Transiente
    private LocalDate dataRetirada;
    private LocalDate dataDevolucao;
    private boolean termoAceito; // true = funcionário aceitou o termo de compromisso
    private String status; // EM_USO, DEVOLVIDO, EXTRAVIADO
    private String observacao;
    
    // Campos transientes para UI
    private boolean selecionado;
    private boolean ferramentaBP;

    public RequisicaoFerramenta() {
        this.dataRetirada = LocalDate.now();
        this.status = "EM_USO";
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
    
    public boolean isFerramentaBP() {
        return ferramentaBP;
    }
    
    public void setFerramentaBP(boolean ferramentaBP) {
        this.ferramentaBP = ferramentaBP;
    }

    // Constantes de Status
    public static final String STATUS_EM_USO = "EM_USO";
    public static final String STATUS_DEVOLVIDO = "DEVOLVIDO";
    public static final String STATUS_EXTRAVIADO = "EXTRAVIADO";

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFerramentaId() {
        return ferramentaId;
    }

    public void setFerramentaId(int ferramentaId) {
        this.ferramentaId = ferramentaId;
    }

    public String getFerramentaNome() {
        return ferramentaNome;
    }

    public void setFerramentaNome(String ferramentaNome) {
        this.ferramentaNome = ferramentaNome;
    }

    public String getFerramentaCodigo() {
        return ferramentaCodigo;
    }

    public void setFerramentaCodigo(String ferramentaCodigo) {
        this.ferramentaCodigo = ferramentaCodigo;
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

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public void setDataRetirada(LocalDate dataRetirada) {
        this.dataRetirada = dataRetirada;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public boolean isTermoAceito() {
        return termoAceito;
    }

    public void setTermoAceito(boolean termoAceito) {
        this.termoAceito = termoAceito;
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

    public boolean isEmUso() {
        return STATUS_EM_USO.equals(status);
    }

    public boolean isDevolvido() {
        return STATUS_DEVOLVIDO.equals(status);
    }

    public boolean isExtraviado() {
        return STATUS_EXTRAVIADO.equals(status);
    }
}
