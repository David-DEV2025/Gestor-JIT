package com.gestorjit.model;

public class Material {
    private int id;
    private String codigo;
    private String descricao;
    private String unidade;
    private int estoqueMinimo;
    private int estoqueMaximo; // Novo: para alertas de estoque máximo
    private int estoqueFisicoTotal;
    private int saldoEmpenho;
    private int saldoSuprimento;
    private double valorUnitarioEstimado;
    private int quantidadePorEmbalagem = 1; // Quantidade de unidades por embalagem (1 para unitários)

    public Material() {
    }

    public Material(String codigo, String descricao, String unidade, int estoqueMinimo) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.unidade = unidade;
        this.estoqueMinimo = estoqueMinimo;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public int getEstoqueMaximo() {
        return estoqueMaximo;
    }

    public void setEstoqueMaximo(int estoqueMaximo) {
        this.estoqueMaximo = estoqueMaximo;
    }

    public int getEstoqueFisicoTotal() {
        return estoqueFisicoTotal;
    }

    public void setEstoqueFisicoTotal(int estoqueFisicoTotal) {
        this.estoqueFisicoTotal = estoqueFisicoTotal;
    }

    public int getSaldoEmpenho() {
        return saldoEmpenho;
    }

    public void setSaldoEmpenho(int saldoEmpenho) {
        this.saldoEmpenho = saldoEmpenho;
    }

    public int getSaldoSuprimento() {
        return saldoSuprimento;
    }

    public void setSaldoSuprimento(int saldoSuprimento) {
        this.saldoSuprimento = saldoSuprimento;
    }

    public double getValorUnitarioEstimado() {
        return valorUnitarioEstimado;
    }

    public void setValorUnitarioEstimado(double valorUnitarioEstimado) {
        this.valorUnitarioEstimado = valorUnitarioEstimado;
    }

    public int getQuantidadePorEmbalagem() {
        return quantidadePorEmbalagem;
    }

    public void setQuantidadePorEmbalagem(int quantidadePorEmbalagem) {
        this.quantidadePorEmbalagem = quantidadePorEmbalagem;
    }

    // Calcula o total de unidades disponíveis (embalagens * unidades por embalagem)
    public int calcularUnidadesTotais() {
        return estoqueFisicoTotal * quantidadePorEmbalagem;
    }

    // Verifica se o estoque está abaixo do mínimo
    public boolean isAbaixoDoMinimo() {
        return estoqueMinimo > 0 && estoqueFisicoTotal <= estoqueMinimo;
    }

    // Verifica se o estoque está acima do máximo
    public boolean isAcimaDoMaximo() {
        return estoqueMaximo > 0 && estoqueFisicoTotal >= estoqueMaximo;
    }

    // Verifica se a quota de empenho (SQE) está esgotada
    public boolean isSQEEsgotada() {
        return saldoEmpenho <= 0;
    }
}
