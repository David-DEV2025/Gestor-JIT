package com.gestorjit.limpeza.service;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.limpeza.dao.ConsumoLimpezaDAO;
import com.gestorjit.limpeza.dao.ExecucaoLimpezaDAO;
import com.gestorjit.limpeza.model.ConsumoLimpeza;
import com.gestorjit.limpeza.model.ExecucaoLimpeza;
import com.gestorjit.model.Material;
import com.gestorjit.model.Saida;
import com.gestorjit.service.AuthService;
import com.gestorjit.service.EstoqueService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class LimpezaConsumoService {

    private final EstoqueService estoqueService;
    private final MaterialDAO materialDAO;
    private final ExecucaoLimpezaDAO execucaoDAO;
    private final ConsumoLimpezaDAO consumoDAO;

    public LimpezaConsumoService() {
        this.estoqueService = new EstoqueService();
        this.materialDAO = new MaterialDAO();
        this.execucaoDAO = new ExecucaoLimpezaDAO();
        this.consumoDAO = new ConsumoLimpezaDAO();
    }

    public int registrarExecucaoComConsumo(ExecucaoLimpeza execucao, int materialId, int quantidadeUnidades) throws Exception {
        if (quantidadeUnidades <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }

        Material material = materialDAO.buscarPorId(materialId);
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        if (execucao.getDataHora() == null) {
            execucao.setDataHora(LocalDateTime.now());
        }

        int execucaoId = -1;
        int saidaId = -1;
        int qtdPorEmb = material.getQuantidadePorEmbalagem() > 0 ? material.getQuantidadePorEmbalagem() : 1;
        try {
            execucaoId = execucaoDAO.salvarRetornandoId(execucao);

            Saida saida = new Saida();
            saida.setMaterialId(materialId);
            saida.setDataSaida(LocalDate.now());
            saida.setQuantidade(quantidadeUnidades);
            int usuarioId = AuthService.getUsuarioLogado() != null ? AuthService.getUsuarioLogado().getId() : 1;
            saida.setUsuarioId(usuarioId);
            saida.setObservacao("Limpeza: execucaoId=" + execucaoId + ", tarefaId=" + execucao.getTarefaId() + ", ambienteId=" + execucao.getAmbienteId() + ", executorId=" + execucao.getExecutorFuncionarioId());

            saidaId = estoqueService.registrarSaidaUnidadesRetornandoId(saida, qtdPorEmb);

            ConsumoLimpeza consumo = new ConsumoLimpeza();
            consumo.setExecucaoId(execucaoId);
            consumo.setSaidaId(saidaId);
            consumo.setMaterialId(materialId);
            consumo.setQuantidadeUnidades(quantidadeUnidades);
            consumo.setDataHora(LocalDateTime.now());
            consumoDAO.salvar(consumo);

            return execucaoId;
        } catch (Exception ex) {
            if (saidaId > 0) {
                try {
                    estoqueService.estornarSaidaUnidadesPorId(saidaId, qtdPorEmb);
                } catch (SQLException ignored) {
                }
            }
            if (execucaoId > 0) {
                try {
                    execucaoDAO.deletarPorId(execucaoId);
                } catch (SQLException ignored) {
                }
            }
            throw ex;
        }
    }

    public void estornarExecucao(int execucaoId) throws Exception {
        if (execucaoId <= 0) {
            throw new IllegalArgumentException("Execução inválida.");
        }

        List<ConsumoLimpeza> consumos = consumoDAO.listarPorExecucao(execucaoId);
        if (consumos.isEmpty()) {
            throw new IllegalStateException("Execução não possui consumo para estornar.");
        }

        for (ConsumoLimpeza c : consumos) {
            Material material = materialDAO.buscarPorId(c.getMaterialId());
            if (material == null) {
                throw new IllegalStateException("Material não encontrado para consumo: " + c.getMaterialId());
            }
            int qtdPorEmb = material.getQuantidadePorEmbalagem() > 0 ? material.getQuantidadePorEmbalagem() : 1;

            estoqueService.estornarSaidaUnidadesPorId(c.getSaidaId(), qtdPorEmb);
        }

        consumoDAO.deletarPorExecucao(execucaoId);
        execucaoDAO.deletarPorId(execucaoId);
    }
}
