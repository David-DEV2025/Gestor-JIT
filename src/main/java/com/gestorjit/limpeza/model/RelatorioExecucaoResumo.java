package com.gestorjit.limpeza.model;

public class RelatorioExecucaoResumo {
    private String ambiente;
    private String tarefa;
    private int planejadas;
    private int executadas;

    public String getAmbiente() {
        return ambiente;
    }

    public void setAmbiente(String ambiente) {
        this.ambiente = ambiente;
    }

    public String getTarefa() {
        return tarefa;
    }

    public void setTarefa(String tarefa) {
        this.tarefa = tarefa;
    }

    public int getPlanejadas() {
        return planejadas;
    }

    public void setPlanejadas(int planejadas) {
        this.planejadas = planejadas;
    }

    public int getExecutadas() {
        return executadas;
    }

    public void setExecutadas(int executadas) {
        this.executadas = executadas;
    }
}
