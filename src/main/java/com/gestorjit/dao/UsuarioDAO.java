package com.gestorjit.dao;

import com.gestorjit.model.Usuario;
import com.gestorjit.util.DatabaseUtil;

import java.sql.*;

public class UsuarioDAO {

    public Usuario autenticar(String usuario, String senha) {
        String sql = "SELECT * FROM tb_usuarios WHERE usuario = ? AND senha = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario);
            stmt.setString(2, senha);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario(
                            rs.getString("nome"),
                            rs.getString("usuario"),
                            rs.getString("senha"),
                            rs.getString("perfil"));
                    u.setId(rs.getInt("id"));
                    return u;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean cadastrar(Usuario usuario) {
        String sql = "INSERT INTO tb_usuarios (nome, usuario, senha, perfil) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getUsuario());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getPerfil() != null ? usuario.getPerfil() : "USER");
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Usuario buscarPorUsuario(String usuario) {
        String sql = "SELECT * FROM tb_usuarios WHERE usuario = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario(
                            rs.getString("nome"),
                            rs.getString("usuario"),
                            rs.getString("senha"),
                            rs.getString("perfil"));
                    u.setId(rs.getInt("id"));
                    return u;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean atualizarSenha(String usuario, String novaSenha) {
        String sql = "UPDATE tb_usuarios SET senha = ? WHERE usuario = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novaSenha);
            stmt.setString(2, usuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
