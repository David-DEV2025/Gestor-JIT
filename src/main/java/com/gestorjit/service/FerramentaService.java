package com.gestorjit.service;

import com.gestorjit.dao.FerramentaDAO;
import com.gestorjit.dao.RequisicaoFerramentaDAO;
import com.gestorjit.model.Ferramenta;
import com.gestorjit.model.RequisicaoFerramenta;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class FerramentaService {

    private final FerramentaDAO ferramentaDAO;
    private final RequisicaoFerramentaDAO requisicaoDAO;

    public FerramentaService() {
        this.ferramentaDAO = new FerramentaDAO();
        this.requisicaoDAO = new RequisicaoFerramentaDAO();
    }

    public void cadastrarFerramenta(Ferramenta ferramenta) throws SQLException {
        if (ferramenta.getCodigo() == null || ferramenta.getCodigo().isEmpty()) {
            throw new IllegalArgumentException("Código é obrigatório.");
        }
        if (ferramenta.isBemPatrimonial() && (ferramenta.getNumeroBP() == null || ferramenta.getNumeroBP().isEmpty())) {
            throw new IllegalArgumentException("Número do Bem Patrimonial é obrigatório para BPs.");
        }
        ferramenta.setQuantidadeDisponivel(ferramenta.getQuantidadeTotal());
        ferramentaDAO.salvar(ferramenta);
    }

    /**
     * Registra a saída (empréstimo) de uma ferramenta.
     */
    public void registrarSaida(RequisicaoFerramenta requisicao) throws SQLException {
        Ferramenta ferramenta = ferramentaDAO.buscarPorId(requisicao.getFerramentaId());
        if (ferramenta == null) {
            throw new IllegalArgumentException("Ferramenta não encontrada.");
        }

        if (ferramenta.getQuantidadeDisponivel() <= 0) {
            throw new IllegalStateException("Nenhuma unidade disponível desta ferramenta.");
        }

        // Validação do Termo de Compromisso
        if (!requisicao.isTermoAceito()) {
            throw new IllegalArgumentException("O Termo de Compromisso deve ser aceito para retirar a ferramenta.");
        }

        // Atualizar saldo
        ferramenta.setQuantidadeDisponivel(ferramenta.getQuantidadeDisponivel() - 1);
        if (ferramenta.getQuantidadeDisponivel() == 0) {
            ferramenta.setStatus("EM_USO");
        }

        ferramentaDAO.atualizar(ferramenta);
        requisicaoDAO.salvar(requisicao);
    }

    /**
     * Registra a devolução de uma ferramenta.
     */
    public void registrarDevolucao(int requisicaoId, String observacao) throws SQLException {
        RequisicaoFerramenta requisicao = requisicaoDAO.buscarPorId(requisicaoId);
        if (requisicao == null) {
            throw new IllegalArgumentException("Requisição não encontrada.");
        }

        if (!requisicao.isEmUso()) {
            throw new IllegalStateException("Esta ferramenta já foi devolvida ou baixada.");
        }

        Ferramenta ferramenta = ferramentaDAO.buscarPorId(requisicao.getFerramentaId());

        // Atualizar requisição
        requisicao.setStatus("DEVOLVIDO");
        requisicao.setDataDevolucao(LocalDate.now());
        if (observacao != null) {
            requisicao.setObservacao(observacao);
        }

        // Atualizar saldo
        ferramenta.setQuantidadeDisponivel(ferramenta.getQuantidadeDisponivel() + 1);
        if (ferramenta.getStatus().equals("EM_USO")) {
            ferramenta.setStatus("DISPONIVEL");
        }

        requisicaoDAO.atualizar(requisicao);
        ferramentaDAO.atualizar(ferramenta);
    }

    public List<RequisicaoFerramenta> listarEmprestimosAtivos() {
        return requisicaoDAO.listarEmUso();
    }

    public List<Ferramenta> listarFerramentas() {
        return ferramentaDAO.listarTodas();
    }
}
