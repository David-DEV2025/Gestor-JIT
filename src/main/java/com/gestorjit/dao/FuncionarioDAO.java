package com.gestorjit.dao;

import com.gestorjit.model.Funcionario;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

    public void salvar(Funcionario funcionario) throws SQLException {
        String sql = "INSERT INTO tb_funcionarios (nome, matricula, terceirizado, empresa_id, ativo, servidor, tipo, lotacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, funcionario.getNome());
            stmt.setString(2, funcionario.getMatricula());
            stmt.setInt(3, funcionario.isTerceirizado() ? 1 : 0);
            if (funcionario.isTerceirizado()) {
                stmt.setInt(4, funcionario.getEmpresaId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, funcionario.isAtivo() ? 1 : 0);
            stmt.setInt(6, funcionario.isServidor() ? 1 : 0);
            stmt.setString(7, funcionario.getTipo());
            stmt.setString(8, funcionario.getLotacao());
            stmt.executeUpdate();
        }
    }

    public void atualizar(Funcionario funcionario) throws SQLException {
        String sql = "UPDATE tb_funcionarios SET nome=?, matricula=?, terceirizado=?, empresa_id=?, ativo=?, servidor=?, tipo=?, lotacao=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, funcionario.getNome());
            stmt.setString(2, funcionario.getMatricula());
            stmt.setInt(3, funcionario.isTerceirizado() ? 1 : 0);
            if (funcionario.isTerceirizado()) {
                stmt.setInt(4, funcionario.getEmpresaId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, funcionario.isAtivo() ? 1 : 0);
            stmt.setInt(6, funcionario.isServidor() ? 1 : 0);
            stmt.setString(7, funcionario.getTipo());
            stmt.setString(8, funcionario.getLotacao());
            stmt.setInt(9, funcionario.getId());
            stmt.executeUpdate();
        }
    }

    public List<Funcionario> listarTodos() {
        List<Funcionario> lista = new ArrayList<>();
        String sql = "SELECT f.*, e.razao_social as empresa_nome FROM tb_funcionarios f LEFT JOIN tb_empresas e ON f.empresa_id = e.id ORDER BY f.nome";
        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Funcionario f = new Funcionario();
                f.setId(rs.getInt("id"));
                f.setNome(rs.getString("nome"));
                f.setMatricula(rs.getString("matricula"));
                f.setTerceirizado(rs.getInt("terceirizado") == 1);
                f.setEmpresaId(rs.getInt("empresa_id"));
                f.setEmpresaNome(rs.getString("empresa_nome"));
                f.setAtivo(rs.getInt("ativo") == 1);
                f.setServidor(rs.getInt("servidor") == 1);
                f.setTipo(rs.getString("tipo"));
                f.setLotacao(rs.getString("lotacao"));
                lista.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Funcionario buscarPorId(int id) {
        String sql = "SELECT f.*, e.razao_social as empresa_nome FROM tb_funcionarios f LEFT JOIN tb_empresas e ON f.empresa_id = e.id WHERE f.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Funcionario f = new Funcionario();
                    f.setId(rs.getInt("id"));
                    f.setNome(rs.getString("nome"));
                    f.setMatricula(rs.getString("matricula"));
                    f.setTerceirizado(rs.getInt("terceirizado") == 1);
                    f.setEmpresaId(rs.getInt("empresa_id"));
                    f.setEmpresaNome(rs.getString("empresa_nome"));
                    f.setAtivo(rs.getInt("ativo") == 1);
                    f.setServidor(rs.getInt("servidor") == 1);
                    f.setTipo(rs.getString("tipo"));
                    f.setLotacao(rs.getString("lotacao"));
                    return f;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
