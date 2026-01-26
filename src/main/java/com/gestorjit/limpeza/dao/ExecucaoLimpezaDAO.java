package com.gestorjit.limpeza.dao;

import com.gestorjit.limpeza.model.ExecucaoLimpeza;
import com.gestorjit.limpeza.model.RelatorioExecucaoResumo;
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

public class ExecucaoLimpezaDAO {

    public int salvarRetornandoId(ExecucaoLimpeza execucao) throws SQLException {
        String sql = "INSERT INTO tb_limpeza_execucoes " +
                "(escala_item_id, tarefa_id, ambiente_id, executor_funcionario_id, data_hora, observacao, divergencia, usuario_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (execucao.getEscalaItemId() == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, execucao.getEscalaItemId());
            }
            ps.setInt(2, execucao.getTarefaId());
            ps.setInt(3, execucao.getAmbienteId());
            ps.setInt(4, execucao.getExecutorFuncionarioId());
            ps.setString(5, execucao.getDataHora().toString());
            ps.setString(6, execucao.getObservacao());
            ps.setString(7, execucao.getDivergencia());
            if (execucao.getUsuarioId() == null) {
                ps.setNull(8, java.sql.Types.INTEGER);
            } else {
                ps.setInt(8, execucao.getUsuarioId());
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Falha ao obter ID gerado da execução.");
    }

    public void deletarPorId(int id) throws SQLException {
        String sql = "DELETE FROM tb_limpeza_execucoes WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<ExecucaoLimpeza> listarEntre(LocalDate inicio, LocalDate fim, Integer funcionarioId, Integer ambienteId) {
        List<ExecucaoLimpeza> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT e.*, ");
        sql.append("t.tipo AS tarefa_tipo, a.codigo AS ambiente_codigo, f.nome AS executor_nome ");
        sql.append("FROM tb_limpeza_execucoes e ");
        sql.append("JOIN tb_limpeza_tarefas t ON t.id = e.tarefa_id ");
        sql.append("JOIN tb_limpeza_ambientes a ON a.id = e.ambiente_id ");
        sql.append("JOIN tb_funcionarios f ON f.id = e.executor_funcionario_id ");
        sql.append("WHERE datetime(e.data_hora) >= datetime(?) AND datetime(e.data_hora) <= datetime(?) ");
        if (funcionarioId != null) {
            sql.append("AND e.executor_funcionario_id = ? ");
        }
        if (ambienteId != null) {
            sql.append("AND e.ambiente_id = ? ");
        }
        sql.append("ORDER BY datetime(e.data_hora) DESC");

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, inicio.atStartOfDay().toString());
            ps.setString(idx++, fim.plusDays(1).atStartOfDay().minusSeconds(1).toString());
            if (funcionarioId != null) {
                ps.setInt(idx++, funcionarioId);
            }
            if (ambienteId != null) {
                ps.setInt(idx++, ambienteId);
            }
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

    public List<RelatorioExecucaoResumo> relatorioExecutadasVsPlanejadas(LocalDate inicio, LocalDate fim, Integer ambienteId) {
        List<RelatorioExecucaoResumo> lista = new ArrayList<>();
        long dias = java.time.temporal.ChronoUnit.DAYS.between(inicio, fim) + 1;

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT a.codigo AS ambiente, t.tipo AS tarefa, ");
        sql.append("t.frequencia_diaria AS frequencia_diaria, ");
        sql.append("COUNT(e.id) AS executadas ");
        sql.append("FROM tb_limpeza_tarefas t ");
        sql.append("JOIN tb_limpeza_ambientes a ON a.id = t.ambiente_id ");
        sql.append("LEFT JOIN tb_limpeza_execucoes e ON e.tarefa_id = t.id ");
        sql.append("AND datetime(e.data_hora) >= datetime(?) AND datetime(e.data_hora) <= datetime(?) ");
        sql.append("WHERE t.ativo = 1 AND a.ativo = 1 ");
        if (ambienteId != null) {
            sql.append("AND a.id = ? ");
        }
        sql.append("GROUP BY a.codigo, t.tipo, t.frequencia_diaria ");
        sql.append("ORDER BY a.codigo, t.tipo");

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, inicio.atStartOfDay().toString());
            ps.setString(idx++, fim.plusDays(1).atStartOfDay().minusSeconds(1).toString());
            if (ambienteId != null) {
                ps.setInt(idx++, ambienteId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioExecucaoResumo r = new RelatorioExecucaoResumo();
                    r.setAmbiente(rs.getString("ambiente"));
                    r.setTarefa(rs.getString("tarefa"));
                    int freq = rs.getInt("frequencia_diaria");
                    r.setPlanejadas(Math.toIntExact(dias * Math.max(freq, 0)));
                    r.setExecutadas(rs.getInt("executadas"));
                    lista.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    private ExecucaoLimpeza mapear(ResultSet rs) throws SQLException {
        ExecucaoLimpeza e = new ExecucaoLimpeza();
        e.setId(rs.getInt("id"));
        int escalaItem = rs.getInt("escala_item_id");
        e.setEscalaItemId(rs.wasNull() ? null : escalaItem);
        e.setTarefaId(rs.getInt("tarefa_id"));
        e.setTarefaTipo(rs.getString("tarefa_tipo"));
        e.setAmbienteId(rs.getInt("ambiente_id"));
        e.setAmbienteCodigo(rs.getString("ambiente_codigo"));
        e.setExecutorFuncionarioId(rs.getInt("executor_funcionario_id"));
        e.setExecutorNome(rs.getString("executor_nome"));
        e.setDataHora(LocalDateTime.parse(rs.getString("data_hora")));
        e.setObservacao(rs.getString("observacao"));
        e.setDivergencia(rs.getString("divergencia"));
        int u = rs.getInt("usuario_id");
        e.setUsuarioId(rs.wasNull() ? null : u);
        return e;
    }
}
