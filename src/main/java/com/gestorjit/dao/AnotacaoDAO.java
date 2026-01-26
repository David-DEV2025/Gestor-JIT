package com.gestorjit.dao;

import com.gestorjit.model.Anotacao;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnotacaoDAO {

    public AnotacaoDAO() {
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS tb_anotacoes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "data TEXT, " +
                "texto TEXT, " +
                "data_lembrete TEXT, " +
                "lembrete_ativo INTEGER DEFAULT 0)";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void salvar(Anotacao anotacao) {
        String sql = "INSERT INTO tb_anotacoes (data, texto, data_lembrete, lembrete_ativo) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, anotacao.getData());
            stmt.setString(2, anotacao.getTexto());
            stmt.setString(3, anotacao.getDataLembrete());
            stmt.setInt(4, anotacao.isLembreteAtivo() ? 1 : 0);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void atualizar(Anotacao anotacao) {
        String sql = "UPDATE tb_anotacoes SET data=?, texto=?, data_lembrete=?, lembrete_ativo=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, anotacao.getData());
            stmt.setString(2, anotacao.getTexto());
            stmt.setString(3, anotacao.getDataLembrete());
            stmt.setInt(4, anotacao.isLembreteAtivo() ? 1 : 0);
            stmt.setInt(5, anotacao.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Anotacao buscarPorData(String data) {
        String sql = "SELECT * FROM tb_anotacoes WHERE data = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, data);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAnotacao(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Retorna null se não houver anotação para a data
    }

    public List<Anotacao> listarLembretesPendentes(String dataHoraLimite) {
        List<Anotacao> lista = new ArrayList<>();
        // Busca lembretes ativos com data <= agora (ou seja, já passaram ou é agora)
        String sql = "SELECT * FROM tb_anotacoes WHERE lembrete_ativo = 1 AND data_lembrete <= ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dataHoraLimite);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToAnotacao(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Anotacao> listarLembretesAtivos() {
        List<Anotacao> lista = new ArrayList<>();
        String sql = "SELECT * FROM tb_anotacoes WHERE lembrete_ativo = 1 ORDER BY data_lembrete ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapResultSetToAnotacao(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Anotacao mapResultSetToAnotacao(ResultSet rs) throws SQLException {
        Anotacao a = new Anotacao();
        a.setId(rs.getInt("id"));
        a.setData(rs.getString("data"));
        a.setTexto(rs.getString("texto"));
        a.setDataLembrete(rs.getString("data_lembrete"));
        a.setLembreteAtivo(rs.getInt("lembrete_ativo") == 1);
        return a;
    }
}