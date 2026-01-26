package com.gestorjit.model;

public class Anotacao {
    private int id;
    private String data; // YYYY-MM-DD
    private String texto;
    private String dataLembrete; // YYYY-MM-DD HH:mm
    private boolean lembreteAtivo;

    public Anotacao() {
    }

    public Anotacao(String data, String texto, String dataLembrete, boolean lembreteAtivo) {
        this.data = data;
        this.texto = texto;
        this.dataLembrete = dataLembrete;
        this.lembreteAtivo = lembreteAtivo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getDataLembrete() {
        return dataLembrete;
    }

    public void setDataLembrete(String dataLembrete) {
        this.dataLembrete = dataLembrete;
    }

    public boolean isLembreteAtivo() {
        return lembreteAtivo;
    }

    public void setLembreteAtivo(boolean lembreteAtivo) {
        this.lembreteAtivo = lembreteAtivo;
    }
}