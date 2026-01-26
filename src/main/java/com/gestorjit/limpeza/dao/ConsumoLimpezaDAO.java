package com.gestorjit.limpeza.dao;

import com.gestorjit.limpeza.model.ConsumoLimpeza;
import com.gestorjit.limpeza.model.RelatorioConsumoLinha;
import com.gestorjit.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ConsumoLimpezaDAO {

    public void salvar(ConsumoLimpeza consumo) throws SQLException {
        String sql = "INSERT INTO tb_limpeza_consumos (execucao_id, saida_id, material_id, quantidade_unidades, data_hora) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, consumo.getExecucaoId());
            ps.setInt(2, consumo.getSaidaId());
            ps.setInt(3, consumo.getMaterialId());
            ps.setInt(4, consumo.getQuantidadeUnidades());
            ps.setString(5, consumo.getDataHora().toString());
            ps.executeUpdate();
        }
    }

    public List<ConsumoLimpeza> listarPorExecucao(int execucaoId) {
        List<ConsumoLimpeza> lista = new ArrayList<>();
        String sql = "SELECT c.*, m.codigo AS material_codigo, m.descricao AS material_descricao " +
                "FROM tb_limpeza_consumos c " +
                "JOIN tb_materiais m ON m.id = c.material_id " +
                "WHERE c.execucao_id = ? " +
                "ORDER BY datetime(c.data_hora) DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, execucaoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ConsumoLimpeza c = new ConsumoLimpeza();
                    c.setId(rs.getInt("id"));
                    c.setExecucaoId(rs.getInt("execucao_id"));
                    c.setSaidaId(rs.getInt("saida_id"));
                    c.setMaterialId(rs.getInt("material_id"));
                    c.setMaterialCodigo(rs.getString("material_codigo"));
                    c.setMaterialDescricao(rs.getString("material_descricao"));
                    c.setQuantidadeUnidades(rs.getInt("quantidade_unidades"));
                    c.setDataHora(LocalDateTime.parse(rs.getString("data_hora")));
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public void deletarPorExecucao(int execucaoId) throws SQLException {
        String sql = "DELETE FROM tb_limpeza_consumos WHERE execucao_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, execucaoId);
            ps.executeUpdate();
        }
    }

    public List<RelatorioConsumoLinha> relatorioConsumo(LocalDate inicio, LocalDate fim, Integer funcionarioId, Integer ambienteId) {
        List<RelatorioConsumoLinha> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        sql.append("c.data_hora AS data_hora, ");
        sql.append("f.nome AS servidor, ");
        sql.append("a.codigo AS ambiente, ");
        sql.append("t.tipo AS tarefa, ");
        sql.append("m.codigo AS material_codigo, ");
        sql.append("m.descricao AS material_descricao, ");
        sql.append("c.quantidade_unidades AS quantidade_unidades, ");
        sql.append("COALESCE(m.valor_unitario_estimado, 0) AS valor_unitario_estimado ");
        sql.append("FROM tb_limpeza_consumos c ");
        sql.append("JOIN tb_limpeza_execucoes e ON e.id = c.execucao_id ");
        sql.append("JOIN tb_funcionarios f ON f.id = e.executor_funcionario_id ");
        sql.append("JOIN tb_limpeza_ambientes a ON a.id = e.ambiente_id ");
        sql.append("JOIN tb_limpeza_tarefas t ON t.id = e.tarefa_id ");
        sql.append("JOIN tb_materiais m ON m.id = c.material_id ");
        sql.append("WHERE datetime(c.data_hora) >= datetime(?) AND datetime(c.data_hora) <= datetime(?) ");
        if (funcionarioId != null) {
            sql.append("AND f.id = ? ");
        }
        if (ambienteId != null) {
            sql.append("AND a.id = ? ");
        }
        sql.append("ORDER BY datetime(c.data_hora) DESC");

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
                    RelatorioConsumoLinha r = new RelatorioConsumoLinha();
                    r.setDataHora(rs.getString("data_hora"));
                    r.setServidor(rs.getString("servidor"));
                    r.setAmbiente(rs.getString("ambiente"));
                    r.setTarefa(rs.getString("tarefa"));
                    r.setMaterialCodigo(rs.getString("material_codigo"));
                    r.setMaterialDescricao(rs.getString("material_descricao"));
                    r.setQuantidadeUnidades(rs.getInt("quantidade_unidades"));
                    r.setValorUnitarioEstimado(rs.getDouble("valor_unitario_estimado"));
                    lista.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
