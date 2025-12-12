package com.gestorjit.service;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.SaidaDesperdicioDAO;
import com.gestorjit.model.Material;
import com.gestorjit.model.SaidaDesperdicio;

import java.sql.SQLException;

public class DesperdicioService {

    private final SaidaDesperdicioDAO desperdicioDAO;
    private final MaterialDAO materialDAO;

    public DesperdicioService() {
        this.desperdicioDAO = new SaidaDesperdicioDAO();
        this.materialDAO = new MaterialDAO();
    }

    /**
     * Registra uma saída por desperdício.
     * Debita SEMPRE do estoque físico.
     */
    public boolean registrarDesperdicio(SaidaDesperdicio saida) throws SQLException {
        if (saida.getJustificativa() == null || saida.getJustificativa().trim().isEmpty()) {
            throw new IllegalArgumentException("A justificativa é obrigatória para saída por desperdício.");
        }

        Material material = materialDAO.buscarPorId(saida.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        int qtd = saida.getQuantidade();
        if (material.getEstoqueFisicoTotal() < qtd) {
            throw new IllegalStateException(
                    "Estoque físico insuficiente. Disponível: " + material.getEstoqueFisicoTotal());
        }

        // Debita do estoque físico
        material.setEstoqueFisicoTotal(material.getEstoqueFisicoTotal() - qtd);

        desperdicioDAO.salvar(saida);
        materialDAO.atualizar(material);

        return material.isAbaixoDoMinimo();
    }
}
