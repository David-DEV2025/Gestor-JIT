package com.gestorjit.service;

import com.gestorjit.dao.EntradaDAO;
import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.SaidaDAO;
import com.gestorjit.model.Entrada;
import com.gestorjit.model.Material;
import com.gestorjit.model.Saida;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class EstoqueService {

    private final MaterialDAO materialDAO;
    private final EntradaDAO entradaDAO;
    private final SaidaDAO saidaDAO;

    public EstoqueService() {
        this.materialDAO = new MaterialDAO();
        this.entradaDAO = new EntradaDAO();
        this.saidaDAO = new SaidaDAO();
    }

    /**
     * Registrar Entrada de material.
     * - EMPENHO: Apenas registra a quota (SQE), NÃO altera estoque físico
     * - SUPRIMENTO: Adiciona ao estoque físico
     */
    public void registrarEntrada(Entrada entrada) throws SQLException {
        Material material = materialDAO.buscarPorId(entrada.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        if ("EMPENHO".equalsIgnoreCase(entrada.getTipo())) {
            // EMPENHO: Registra apenas a Quota (Previsão Anual de Compra)
            // NÃO adiciona ao Estoque Físico - apenas reserva orçamentária
            material.setSaldoEmpenho(material.getSaldoEmpenho() + entrada.getQuantidade());
            // Estoque Físico permanece INALTERADO

        } else if ("SUPRIMENTO".equalsIgnoreCase(entrada.getTipo())) {
            // SUPRIMENTO: Entrada física real - adiciona ao Estoque Físico
            material.setSaldoSuprimento(material.getSaldoSuprimento() + entrada.getQuantidade());
            material.setEstoqueFisicoTotal(material.getEstoqueFisicoTotal() + entrada.getQuantidade());
        }

        entradaDAO.salvar(entrada);
        materialDAO.atualizar(material);
    }

    /**
     * Registrar Saída de material (Requisição Normal).
     * SEMPRE debita apenas do estoque físico.
     * NÃO há mais "tipo de abatimento" - essa lógica foi movida para Liquidação.
     * 
     * @return true se o estoque atingiu o nível mínimo (para alerta)
     */
    public boolean registrarSaida(Saida saida) throws SQLException {
        Material material = materialDAO.buscarPorId(saida.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        int qtd = saida.getQuantidade();

        // Verificar Estoque Físico suficiente
        if (material.getEstoqueFisicoTotal() < qtd) {
            throw new IllegalStateException("Estoque Físico insuficiente para esta requisição.");
        }

        // Debita do Estoque Físico
        material.setEstoqueFisicoTotal(material.getEstoqueFisicoTotal() - qtd);

        saidaDAO.salvar(saida);
        materialDAO.atualizar(material);

        // Retorna true se atingiu o nível mínimo
        return material.isAbaixoDoMinimo();
    }

    /**
     * Método auxiliar para criar novo material.
     */
    public void cadastrarMaterial(Material m) throws SQLException {
        if (m.getCodigo() == null || m.getCodigo().isEmpty()) {
            throw new IllegalArgumentException("Código do material é obrigatório.");
        }
        materialDAO.salvar(m);
    }

    /**
     * Registrar Saída em unidades (para materiais com embalagem).
     * SEMPRE debita apenas do estoque físico.
     * 
     * @return true se o estoque atingiu o nível mínimo (para alerta)
     */
    public boolean registrarSaidaUnidades(Saida saida, int quantidadePorEmbalagem) throws SQLException {
        Material material = materialDAO.buscarPorId(saida.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        int unidadesParaSair = saida.getQuantidade();
        int unidadesDisponiveis = material.getEstoqueFisicoTotal() * quantidadePorEmbalagem;

        if (unidadesParaSair > unidadesDisponiveis) {
            throw new IllegalStateException("Estoque insuficiente para esta requisição.");
        }

        // Calcular novo estoque em unidades
        int novoEstoqueUnidades = unidadesDisponiveis - unidadesParaSair;

        // Converter para embalagens
        int novasEmbalagens = novoEstoqueUnidades / quantidadePorEmbalagem;
        int unidadesRestantes = novoEstoqueUnidades % quantidadePorEmbalagem;

        // Atualizar estoque físico (em embalagens, considerando frações)
        material.setEstoqueFisicoTotal(novasEmbalagens + (unidadesRestantes > 0 ? 1 : 0));

        saidaDAO.salvar(saida);
        materialDAO.atualizar(material);

        return material.isAbaixoDoMinimo();
    }

    public int registrarSaidaUnidadesRetornandoId(Saida saida, int quantidadePorEmbalagem) throws SQLException {
        Material material = materialDAO.buscarPorId(saida.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        int unidadesParaSair = saida.getQuantidade();
        int unidadesDisponiveis = material.getEstoqueFisicoTotal() * quantidadePorEmbalagem;

        if (unidadesParaSair > unidadesDisponiveis) {
            throw new IllegalStateException("Estoque insuficiente para esta requisição.");
        }

        int novoEstoqueUnidades = unidadesDisponiveis - unidadesParaSair;

        int novasEmbalagens = novoEstoqueUnidades / quantidadePorEmbalagem;
        int unidadesRestantes = novoEstoqueUnidades % quantidadePorEmbalagem;

        material.setEstoqueFisicoTotal(novasEmbalagens + (unidadesRestantes > 0 ? 1 : 0));

        int saidaId = saidaDAO.salvarRetornandoId(saida);
        materialDAO.atualizar(material);

        return saidaId;
    }

    public void estornarSaidaUnidadesPorId(int saidaId, int quantidadePorEmbalagem) throws SQLException {
        Saida saida = saidaDAO.buscarPorId(saidaId);
        if (saida == null) {
            throw new IllegalArgumentException("Saída não encontrada.");
        }

        Material material = materialDAO.buscarPorId(saida.getMaterialId());
        if (material == null) {
            throw new IllegalArgumentException("Material não encontrado.");
        }

        int unidadesParaEstornar = saida.getQuantidade();
        int unidadesDisponiveis = material.getEstoqueFisicoTotal() * quantidadePorEmbalagem;
        int novoEstoqueUnidades = unidadesDisponiveis + unidadesParaEstornar;

        int novasEmbalagens = novoEstoqueUnidades / quantidadePorEmbalagem;
        int unidadesRestantes = novoEstoqueUnidades % quantidadePorEmbalagem;

        material.setEstoqueFisicoTotal(novasEmbalagens + (unidadesRestantes > 0 ? 1 : 0));

        saidaDAO.deletarPorId(saidaId);
        materialDAO.atualizar(material);
    }

    /**
     * Lista todos os materiais que estão abaixo do estoque mínimo.
     */
    public List<Material> listarMateriaisAbaixoDoMinimo() {
        return materialDAO.listarTodos().stream()
                .filter(m -> m.getEstoqueMinimo() > 0 && m.getEstoqueFisicoTotal() <= m.getEstoqueMinimo())
                .collect(Collectors.toList());
    }

    /**
     * Lista todos os materiais que estão acima do estoque máximo.
     */
    public List<Material> listarMateriaisAcimaDoMaximo() {
        return materialDAO.listarTodos().stream()
                .filter(m -> m.getEstoqueMaximo() > 0 && m.getEstoqueFisicoTotal() >= m.getEstoqueMaximo())
                .collect(Collectors.toList());
    }

    /**
     * Verifica se a quota de empenho está esgotada para um material.
     */
    public boolean verificarSQEEsgotada(int materialId) {
        Material material = materialDAO.buscarPorId(materialId);
        return material != null && material.isSQEEsgotada();
    }
}
