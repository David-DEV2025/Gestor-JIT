package com.gestorjit.model;

public class Empresa {
    private int id;
    private String razaoSocial;
    private boolean ativo;

    public Empresa() {
        this.ativo = true;
    }

    public Empresa(String razaoSocial) {
        this.razaoSocial = razaoSocial;
        this.ativo = true;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return razaoSocial;
    }
}
