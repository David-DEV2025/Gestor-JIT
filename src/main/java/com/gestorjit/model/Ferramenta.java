package com.gestorjit.model;

public class Ferramenta {
    private int id;
    private String codigo;
    private String descricao;
    private boolean bemPatrimonial; // true = BP, false = Uso Comum
    private String numeroBP; // Número do Bem Patrimonial (se aplicável)
    private int quantidadeTotal;
    private int quantidadeDisponivel;
    private String status; // DISPONIVEL, EM_USO, BAIXADA

    public Ferramenta() {
        this.status = "DISPONIVEL";
    }

    public Ferramenta(String codigo, String descricao, boolean bemPatrimonial) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.bemPatrimonial = bemPatrimonial;
        this.status = "DISPONIVEL";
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

    public boolean isBemPatrimonial() {
        return bemPatrimonial;
    }

    public void setBemPatrimonial(boolean bemPatrimonial) {
        this.bemPatrimonial = bemPatrimonial;
    }

    public String getNumeroBP() {
        return numeroBP;
    }

    public void setNumeroBP(String numeroBP) {
        this.numeroBP = numeroBP;
    }

    public int getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public void setQuantidadeTotal(int quantidadeTotal) {
        this.quantidadeTotal = quantidadeTotal;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(int quantidadeDisponivel) {
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        String tipo = bemPatrimonial ? "[BP: " + numeroBP + "] " : "";
        return tipo + codigo + " - " + descricao;
    }
}
