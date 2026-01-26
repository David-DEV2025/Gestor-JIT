package com.gestorjit.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import java.time.LocalDate;

/**
 * Pedido de Liquidação de Empenho
 * Representa uma solicitação para liquidar parte do empenho (SQE).
 * 
 * Fluxo:
 * 1. Usuário registra o pedido, escolhendo se a entrada física é imediata ou no
 * recebimento
 * 2. Sistema debita do SQE (Saldo Quota de Empenho)
 * 3. Se entrada imediata: credita no estoque físico
 * 4. Se aguarda recebimento: pedido fica PENDENTE, credita físico quando
 * confirmado
 */
public class PedidoLiquidacao {
    private int id;
    private int numeroLiquidacao;
    private int materialId;
    private String materialNome; // Transiente, para exibição
    private String materialCodigo; // Transiente, para exibição
    private int quantidade;
    private LocalDate dataPedido;
    private boolean entradaFisicaImediata; // true = Dar entrada agora, false = Aguarda recebimento
    private LocalDate dataEntradaFisica; // Preenchida quando recebido
    private String status; // PENDENTE, RECEBIDO
    private String observacao;
    private int usuarioId;
    private final BooleanProperty selecionado = new SimpleBooleanProperty(false);

    public PedidoLiquidacao() {
        this.dataPedido = LocalDate.now();
        this.status = "PENDENTE";
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public int getNumeroLiquidacao() { return numeroLiquidacao; }
    public void setNumeroLiquidacao(int numeroLiquidacao) { this.numeroLiquidacao = numeroLiquidacao; }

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

    public LocalDate getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido;
    }

    public boolean isEntradaFisicaImediata() {
        return entradaFisicaImediata;
    }

    public void setEntradaFisicaImediata(boolean entradaFisicaImediata) {
        this.entradaFisicaImediata = entradaFisicaImediata;
    }

    public LocalDate getDataEntradaFisica() {
        return dataEntradaFisica;
    }

    public void setDataEntradaFisica(LocalDate dataEntradaFisica) {
        this.dataEntradaFisica = dataEntradaFisica;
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

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public boolean isPendente() {
        return "PENDENTE".equals(status);
    }

    public boolean isRecebido() {
        return "RECEBIDO".equals(status);
    }

    public BooleanProperty selecionadoProperty() {
        return selecionado;
    }

    public boolean isSelecionado() {
        return selecionado.get();
    }

    public void setSelecionado(boolean selecionado) {
        this.selecionado.set(selecionado);
    }
}
