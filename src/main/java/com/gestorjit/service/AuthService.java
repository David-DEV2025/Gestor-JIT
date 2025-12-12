package com.gestorjit.service;

import com.gestorjit.dao.UsuarioDAO;
import com.gestorjit.model.Usuario;

public class AuthService {

    private final UsuarioDAO usuarioDAO;
    private static Usuario usuarioLogado;

    public AuthService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public boolean login(String usuario, String senha) {
        Usuario user = usuarioDAO.autenticar(usuario, senha);
        if (user != null) {
            usuarioLogado = user;
            return true;
        }
        return false;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static void logout() {
        usuarioLogado = null;
    }

    public boolean cadastrar(String nome, String usuario, String senha) {
        if (usuarioExiste(usuario)) {
            return false;
        }
        Usuario novoUsuario = new Usuario(nome, usuario, senha, "USER");
        return usuarioDAO.cadastrar(novoUsuario);
    }

    public boolean usuarioExiste(String usuario) {
        return usuarioDAO.buscarPorUsuario(usuario) != null;
    }

    public boolean recuperarSenha(String usuario, String novaSenha) {
        if (!usuarioExiste(usuario)) {
            return false;
        }
        return usuarioDAO.atualizarSenha(usuario, novaSenha);
    }
}
