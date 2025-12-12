package com.gestorjit.model;

import java.time.LocalDate;

public class Entrada {
    private int id;
    private int materialId;
    private String materialNome; // Transiente, para exibição
    private String tipo; // EMPENHO, SUPRIMENTO
    private LocalDate dataEntrada;
    private int quantidade;
    private double valorUnitario;
    private double valorTotal;

    // Campos específicos para Empenho (Ata)
    // Se for entrada de Empenho, a 'quantidade' aqui pode representar o "Primeiro Empenho" 
    // ou apenas um incremento. O modelo de dados definiu 'quantidade_entrada' como int na tb_entradas.
    // Vamos manter simples: toda entrada gera um registro.

    public Entrada() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    
    public String getMaterialNome() { return materialNome; }
    public void setMaterialNome(String materialNome) { this.materialNome = materialNome; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public double getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(double valorUnitario) { this.valorUnitario = valorUnitario; }

    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
}
