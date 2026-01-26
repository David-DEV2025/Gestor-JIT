package com.gestorjit.dao;

import com.gestorjit.model.RequisicaoFerramenta;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RequisicaoFerramentaDAO {

    public void salvar(RequisicaoFerramenta req) throws SQLException {
        String sql = "INSERT INTO tb_requisicoes_ferramenta (ferramenta_id, funcionario_id, data_retirada, data_devolucao, termo_aceito, status, observacao) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, req.getFerramentaId());
            stmt.setInt(2, req.getFuncionarioId());
            stmt.setString(3, req.getDataRetirada().toString());
            stmt.setString(4, req.getDataDevolucao() != null ? req.getDataDevolucao().toString() : null);
            stmt.setInt(5, req.isTermoAceito() ? 1 : 0);
            stmt.setString(6, req.getStatus());
            stmt.setString(7, req.getObservacao());
            stmt.executeUpdate();
        }
    }

    public void atualizar(RequisicaoFerramenta req) throws SQLException {
        String sql = "UPDATE tb_requisicoes_ferramenta SET ferramenta_id=?, funcionario_id=?, data_retirada=?, data_devolucao=?, termo_aceito=?, status=?, observacao=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, req.getFerramentaId());
            stmt.setInt(2, req.getFuncionarioId());
            stmt.setString(3, req.getDataRetirada().toString());
            stmt.setString(4, req.getDataDevolucao() != null ? req.getDataDevolucao().toString() : null);
            stmt.setInt(5, req.isTermoAceito() ? 1 : 0);
            stmt.setString(6, req.getStatus());
            stmt.setString(7, req.getObservacao());
            stmt.setInt(8, req.getId());
            stmt.executeUpdate();
        }
    }

    public List<RequisicaoFerramenta> listarTodas() {
        List<RequisicaoFerramenta> lista = new ArrayList<>();
        String sql = "SELECT r.*, f.descricao as ferramenta_nome, f.codigo as ferramenta_codigo, f.bem_patrimonial, func.nome as funcionario_nome FROM tb_requisicoes_ferramenta r "
                +
                "JOIN tb_ferramentas f ON r.ferramenta_id = f.id " +
                "JOIN tb_funcionarios func ON r.funcionario_id = func.id " +
                "ORDER BY r.data_retirada DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                RequisicaoFerramenta r = mapearResultSet(rs);
                lista.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public int contarPorFerramenta(int ferramentaId) {
        String sql = "SELECT COUNT(*) AS total FROM tb_requisicoes_ferramenta WHERE ferramenta_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ferramentaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<RequisicaoFerramenta> listarEmUso() {
        List<RequisicaoFerramenta> lista = new ArrayList<>();
        String sql = "SELECT r.*, f.descricao as ferramenta_nome, f.codigo as ferramenta_codigo, f.bem_patrimonial, func.nome as funcionario_nome FROM tb_requisicoes_ferramenta r "
                +
                "JOIN tb_ferramentas f ON r.ferramenta_id = f.id " +
                "JOIN tb_funcionarios func ON r.funcionario_id = func.id " +
                "WHERE r.status = 'EM_USO' ORDER BY r.data_retirada";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                RequisicaoFerramenta r = mapearResultSet(rs);
                lista.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public RequisicaoFerramenta buscarPorId(int id) {
        String sql = "SELECT r.*, f.descricao as ferramenta_nome, f.codigo as ferramenta_codigo, f.bem_patrimonial, func.nome as funcionario_nome FROM tb_requisicoes_ferramenta r "
                +
                "JOIN tb_ferramentas f ON r.ferramenta_id = f.id " +
                "JOIN tb_funcionarios func ON r.funcionario_id = func.id " +
                "WHERE r.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private RequisicaoFerramenta mapearResultSet(ResultSet rs) throws SQLException {
        RequisicaoFerramenta r = new RequisicaoFerramenta();
        r.setId(rs.getInt("id"));
        r.setFerramentaId(rs.getInt("ferramenta_id"));
        r.setFerramentaNome(rs.getString("ferramenta_nome"));
        r.setFerramentaCodigo(rs.getString("ferramenta_codigo"));
        r.setFerramentaBP(rs.getInt("bem_patrimonial") == 1);
        r.setFuncionarioId(rs.getInt("funcionario_id"));
        r.setFuncionarioNome(rs.getString("funcionario_nome"));
        r.setDataRetirada(LocalDate.parse(rs.getString("data_retirada")));
        String dataDev = rs.getString("data_devolucao");
        if (dataDev != null) {
            r.setDataDevolucao(LocalDate.parse(dataDev));
        }
        r.setTermoAceito(rs.getInt("termo_aceito") == 1);
        r.setStatus(rs.getString("status"));
        r.setObservacao(rs.getString("observacao"));
        return r;
    }
}