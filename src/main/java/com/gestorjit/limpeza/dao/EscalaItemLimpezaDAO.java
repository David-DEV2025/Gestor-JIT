package com.gestorjit.limpeza.dao;

import com.gestorjit.limpeza.model.EscalaItemLimpeza;
import com.gestorjit.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EscalaItemLimpezaDAO {

    public int salvarRetornandoId(EscalaItemLimpeza item) throws SQLException {
        String sql = "INSERT INTO tb_limpeza_escala_itens " +
                "(escala_id, tarefa_id, funcionario_id, data_inicio, data_fim, substituto_funcionario_id, observacao, criado_em, criado_por_usuario_id, ativo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getEscalaId());
            ps.setInt(2, item.getTarefaId());
            ps.setInt(3, item.getFuncionarioId());
            ps.setString(4, item.getDataInicio().toString());
            ps.setString(5, item.getDataFim() != null ? item.getDataFim().toString() : null);
            if (item.getSubstitutoFuncionarioId() == null) {
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(6, item.getSubstitutoFuncionarioId());
            }
            ps.setString(7, item.getObservacao());
            ps.setString(8, item.getCriadoEm().toString());
            if (item.getCriadoPorUsuarioId() == null) {
                ps.setNull(9, java.sql.Types.INTEGER);
            } else {
                ps.setInt(9, item.getCriadoPorUsuarioId());
            }
            ps.setInt(10, item.isAtivo() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Falha ao obter ID gerado do item da escala.");
    }

    public void desativar(int id) throws SQLException {
        String sql = "UPDATE tb_limpeza_escala_itens SET ativo=0 WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<EscalaItemLimpeza> listarPorEscala(int escalaId) {
        List<EscalaItemLimpeza> lista = new ArrayList<>();
        String sql = "SELECT i.*, " +
                "t.tipo AS tarefa_tipo, a.codigo AS ambiente_codigo, " +
                "f.nome AS funcionario_nome, sub.nome AS substituto_nome " +
                "FROM tb_limpeza_escala_itens i " +
                "JOIN tb_limpeza_tarefas t ON t.id = i.tarefa_id " +
                "JOIN tb_limpeza_ambientes a ON a.id = t.ambiente_id " +
                "JOIN tb_funcionarios f ON f.id = i.funcionario_id " +
                "LEFT JOIN tb_funcionarios sub ON sub.id = i.substituto_funcionario_id " +
                "WHERE i.escala_id = ? " +
                "ORDER BY a.codigo, t.tipo, f.nome";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, escalaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<EscalaItemLimpeza> listarAtivosPorPeriodo(LocalDate inicio, LocalDate fim) {
        List<EscalaItemLimpeza> lista = new ArrayList<>();
        String sql = "SELECT i.*, " +
                "t.tipo AS tarefa_tipo, a.codigo AS ambiente_codigo, " +
                "f.nome AS funcionario_nome, sub.nome AS substituto_nome " +
                "FROM tb_limpeza_escala_itens i " +
                "JOIN tb_limpeza_tarefas t ON t.id = i.tarefa_id " +
                "JOIN tb_limpeza_ambientes a ON a.id = t.ambiente_id " +
                "JOIN tb_funcionarios f ON f.id = i.funcionario_id " +
                "LEFT JOIN tb_funcionarios sub ON sub.id = i.substituto_funcionario_id " +
                "WHERE i.ativo = 1 " +
                "AND date(i.data_inicio) <= date(?) " +
                "AND (i.data_fim IS NULL OR date(i.data_fim) >= date(?)) " +
                "ORDER BY a.codigo, t.tipo, f.nome";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fim.toString());
            ps.setString(2, inicio.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private EscalaItemLimpeza mapear(ResultSet rs) throws SQLException {
        EscalaItemLimpeza i = new EscalaItemLimpeza();
        i.setId(rs.getInt("id"));
        i.setEscalaId(rs.getInt("escala_id"));
        i.setTarefaId(rs.getInt("tarefa_id"));
        i.setTarefaTipo(rs.getString("tarefa_tipo"));
        i.setAmbienteCodigo(rs.getString("ambiente_codigo"));
        i.setFuncionarioId(rs.getInt("funcionario_id"));
        i.setFuncionarioNome(rs.getString("funcionario_nome"));
        i.setDataInicio(LocalDate.parse(rs.getString("data_inicio")));
        String fim = rs.getString("data_fim");
        i.setDataFim(fim != null ? LocalDate.parse(fim) : null);
        int subId = rs.getInt("substituto_funcionario_id");
        i.setSubstitutoFuncionarioId(rs.wasNull() ? null : subId);
        i.setSubstitutoFuncionarioNome(rs.getString("substituto_nome"));
        i.setObservacao(rs.getString("observacao"));
        i.setCriadoEm(LocalDateTime.parse(rs.getString("criado_em")));
        int u = rs.getInt("criado_por_usuario_id");
        i.setCriadoPorUsuarioId(rs.wasNull() ? null : u);
        i.setAtivo(rs.getInt("ativo") == 1);
        return i;
    }
}
