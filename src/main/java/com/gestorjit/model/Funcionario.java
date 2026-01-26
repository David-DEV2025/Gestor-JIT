package com.gestorjit.model;

public class Funcionario {
    private int id;
    private String nome;
    private String matricula; // Se interno, matrícula. Se terceirizado, fica vazio.
    private String funcao;
    private boolean terceirizado;
    private boolean servidor; // Novo campo
    private String tipo; // "INTERNO" ou "EXTERNO"
    private String lotacao; // Onde está lotado (se externo)
    private int empresaId;
    private String empresaNome; // Transiente, para exibição
    private boolean ativo;

    public Funcionario() {
        this.ativo = true;
    }

    public Funcionario(String nome, String matricula, boolean terceirizado) {
        this.nome = nome;
        this.matricula = matricula;
        this.terceirizado = terceirizado;
        this.ativo = true;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getFuncao() {
        return funcao;
    }

    public void setFuncao(String funcao) {
        this.funcao = funcao;
    }

    public boolean isTerceirizado() {
        return terceirizado;
    }

    public void setTerceirizado(boolean terceirizado) {
        this.terceirizado = terceirizado;
    }

    public boolean isServidor() {
        return servidor;
    }

    public void setServidor(boolean servidor) {
        this.servidor = servidor;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getLotacao() {
        return lotacao;
    }

    public void setLotacao(String lotacao) {
        this.lotacao = lotacao;
    }

    public int getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(int empresaId) {
        this.empresaId = empresaId;
    }

    public String getEmpresaNome() {
        return empresaNome;
    }

    public void setEmpresaNome(String empresaNome) {
        this.empresaNome = empresaNome;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        if (terceirizado && empresaNome != null) {
            return nome + " (" + empresaNome + ")";
        } else if (matricula != null && !matricula.isEmpty()) {
            return nome + " - " + matricula;
        }
        return nome;
    }
}
