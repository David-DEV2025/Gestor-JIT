package com.gestorjit.model;

/**
 * Item do Pedido de Compra
 * Representa um material a ser adquirido em um pedido de compra.
 */
public class ItemPedidoCompra {
    private int id;
    private int pedidoId;
    private int materialId;
    private String materialNome; // Transiente
    private String materialCodigo; // Transiente
    private String materialUnidade; // Transiente
    private int quantidadeSugerida; // Calculada automaticamente
    private int quantidadeFinal; // Ajustada pelo usuário
    private String justificativa; // Obrigatória se adicionado manualmente com estoque ok

    public ItemPedidoCompra() {
    }

    public ItemPedidoCompra(int materialId, int quantidadeSugerida) {
        this.materialId = materialId;
        this.quantidadeSugerida = quantidadeSugerida;
        this.quantidadeFinal = quantidadeSugerida;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(int pedidoId) {
        this.pedidoId = pedidoId;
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

    public String getMaterialUnidade() {
        return materialUnidade;
    }

    public void setMaterialUnidade(String materialUnidade) {
        this.materialUnidade = materialUnidade;
    }

    public int getQuantidadeSugerida() {
        return quantidadeSugerida;
    }

    public void setQuantidadeSugerida(int quantidadeSugerida) {
        this.quantidadeSugerida = quantidadeSugerida;
    }

    public int getQuantidadeFinal() {
        return quantidadeFinal;
    }

    public void setQuantidadeFinal(int quantidadeFinal) {
        this.quantidadeFinal = quantidadeFinal;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public boolean isAdicionadoManualComEstoque() {
        return justificativa != null && !justificativa.isEmpty();
    }
}
