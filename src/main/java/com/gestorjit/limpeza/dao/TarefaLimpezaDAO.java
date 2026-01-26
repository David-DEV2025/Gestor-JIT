package com.gestorjit.limpeza.dao;

import com.gestorjit.limpeza.model.TarefaLimpeza;
import com.gestorjit.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TarefaLimpezaDAO {

    public void salvar(TarefaLimpeza tarefa) throws SQLException {
        String sql = "INSERT INTO tb_limpeza_tarefas (ambiente_id, tipo, frequencia_diaria, tempo_estimado_min, observacoes, ativo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tarefa.getAmbienteId());
            ps.setString(2, tarefa.getTipo());
            ps.setInt(3, tarefa.getFrequenciaDiaria());
            if (tarefa.getTempoEstimadoMin() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, tarefa.getTempoEstimadoMin());
            }
            ps.setString(5, tarefa.getObservacoes());
            ps.setInt(6, tarefa.isAtivo() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void atualizar(TarefaLimpeza tarefa) throws SQLException {
        String sql = "UPDATE tb_limpeza_tarefas SET ambiente_id=?, tipo=?, frequencia_diaria=?, tempo_estimado_min=?, observacoes=?, ativo=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tarefa.getAmbienteId());
            ps.setString(2, tarefa.getTipo());
            ps.setInt(3, tarefa.getFrequenciaDiaria());
            if (tarefa.getTempoEstimadoMin() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, tarefa.getTempoEstimadoMin());
            }
            ps.setString(5, tarefa.getObservacoes());
            ps.setInt(6, tarefa.isAtivo() ? 1 : 0);
            ps.setInt(7, tarefa.getId());
            ps.executeUpdate();
        }
    }

    public List<TarefaLimpeza> listarTodas() {
        List<TarefaLimpeza> lista = new ArrayList<>();
        String sql = "SELECT t.*, a.codigo AS ambiente_codigo, a.descricao AS ambiente_descricao " +
                "FROM tb_limpeza_tarefas t " +
                "JOIN tb_limpeza_ambientes a ON a.id = t.ambiente_id " +
                "ORDER BY a.codigo, t.tipo";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public TarefaLimpeza buscarPorId(int id) {
        String sql = "SELECT t.*, a.codigo AS ambiente_codigo, a.descricao AS ambiente_descricao " +
                "FROM tb_limpeza_tarefas t " +
                "JOIN tb_limpeza_ambientes a ON a.id = t.ambiente_id " +
                "WHERE t.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private TarefaLimpeza mapear(ResultSet rs) throws SQLException {
        TarefaLimpeza t = new TarefaLimpeza();
        t.setId(rs.getInt("id"));
        t.setAmbienteId(rs.getInt("ambiente_id"));
        t.setAmbienteCodigo(rs.getString("ambiente_codigo"));
        t.setAmbienteDescricao(rs.getString("ambiente_descricao"));
        t.setTipo(rs.getString("tipo"));
        t.setFrequenciaDiaria(rs.getInt("frequencia_diaria"));
        int tempo = rs.getInt("tempo_estimado_min");
        t.setTempoEstimadoMin(rs.wasNull() ? null : tempo);
        t.setObservacoes(rs.getString("observacoes"));
        t.setAtivo(rs.getInt("ativo") == 1);
        return t;
    }
}
