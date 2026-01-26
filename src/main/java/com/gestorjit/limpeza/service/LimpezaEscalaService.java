package com.gestorjit.limpeza.service;

import com.gestorjit.limpeza.dao.AuditoriaLimpezaDAO;
import com.gestorjit.limpeza.dao.EscalaItemLimpezaDAO;
import com.gestorjit.limpeza.dao.EscalaLimpezaDAO;
import com.gestorjit.limpeza.model.EscalaItemLimpeza;
import com.gestorjit.limpeza.model.EscalaLimpeza;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LimpezaEscalaService {

    private final EscalaLimpezaDAO escalaDAO;
    private final EscalaItemLimpezaDAO itemDAO;
    private final AuditoriaLimpezaDAO auditoriaDAO;

    public LimpezaEscalaService() {
        this.escalaDAO = new EscalaLimpezaDAO();
        this.itemDAO = new EscalaItemLimpezaDAO();
        this.auditoriaDAO = new AuditoriaLimpezaDAO();
    }

    public int criarEscala(LocalDate inicio, LocalDate fim, Integer usuarioId) throws SQLException {
        if (inicio == null) {
            throw new IllegalArgumentException("Informe a data início.");
        }
        if (fim != null && fim.isBefore(inicio)) {
            throw new IllegalArgumentException("Data fim não pode ser anterior à data início.");
        }

        EscalaLimpeza escala = new EscalaLimpeza();
        escala.setDataInicio(inicio);
        escala.setDataFim(fim);
        escala.setCriadoEm(LocalDateTime.now());
        escala.setCriadoPorUsuarioId(usuarioId);
        escala.setAtivo(true);

        int escalaId = escalaDAO.salvarRetornandoId(escala);
        auditoriaDAO.registrar(escalaId, "CRIAR_ESCALA", "Escala criada: " + inicio + (fim != null ? " até " + fim : ""), usuarioId);
        return escalaId;
    }

    public int adicionarItem(EscalaItemLimpeza item, Integer usuarioId) throws SQLException {
        if (item.getEscalaId() <= 0) {
            throw new IllegalArgumentException("Escala inválida.");
        }
        if (item.getTarefaId() <= 0) {
            throw new IllegalArgumentException("Selecione uma tarefa.");
        }
        if (item.getFuncionarioId() <= 0) {
            throw new IllegalArgumentException("Selecione um servidor.");
        }
        if (item.getDataInicio() == null) {
            throw new IllegalArgumentException("Informe a data início do vínculo.");
        }
        if (item.getDataFim() != null && item.getDataFim().isBefore(item.getDataInicio())) {
            throw new IllegalArgumentException("Data fim do vínculo não pode ser anterior à data início.");
        }

        item.setCriadoEm(LocalDateTime.now());
        item.setCriadoPorUsuarioId(usuarioId);
        item.setAtivo(true);

        int id = itemDAO.salvarRetornandoId(item);
        auditoriaDAO.registrar(item.getEscalaId(), "ADICIONAR_ITEM", "Item adicionado: tarefaId=" + item.getTarefaId() + ", funcionarioId=" + item.getFuncionarioId(), usuarioId);
        return id;
    }

    public void desativarItem(int escalaId, int itemId, Integer usuarioId, String motivo) throws SQLException {
        itemDAO.desativar(itemId);
        auditoriaDAO.registrar(escalaId, "DESATIVAR_ITEM", "Item desativado: itemId=" + itemId + (motivo != null ? (", motivo=" + motivo) : ""), usuarioId);
    }
}
