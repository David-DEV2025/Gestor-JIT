package com.gestorjit.controller;

import com.gestorjit.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CadastroController {

    private final Stage stage;
    private final AuthService authService;

    public CadastroController(Stage stage) {
        this.stage = stage;
        this.authService = new AuthService();
    }

    public void mostrarCadastro() {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f4f4f4;");

        Label lblTitulo = new Label("Criar Nova Conta");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #003366;");

        TextField txtNome = new TextField();
        txtNome.setPromptText("Nome Completo");
        txtNome.setMaxWidth(280);

        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("Nome de Usuário");
        txtUsuario.setMaxWidth(280);

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Senha");
        txtSenha.setMaxWidth(280);

        PasswordField txtConfirmarSenha = new PasswordField();
        txtConfirmarSenha.setPromptText("Confirmar Senha");
        txtConfirmarSenha.setMaxWidth(280);

        Button btnCadastrar = new Button("CADASTRAR");
        btnCadastrar.setMaxWidth(280);
        btnCadastrar.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnVoltar = new Button("Voltar ao Login");
        btnVoltar.setStyle("-fx-background-color: transparent; -fx-text-fill: #003366; -fx-underline: true;");

        Label lblMensagem = new Label();

        btnCadastrar.setOnAction(e -> {
            String nome = txtNome.getText().trim();
            String usuario = txtUsuario.getText().trim();
            String senha = txtSenha.getText();
            String confirmar = txtConfirmarSenha.getText();

            if (nome.isEmpty() || usuario.isEmpty() || senha.isEmpty()) {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("Preencha todos os campos.");
                return;
            }

            if (!senha.equals(confirmar)) {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("As senhas não coincidem.");
                return;
            }

            if (senha.length() < 4) {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("A senha deve ter no mínimo 4 caracteres.");
                return;
            }

            if (authService.cadastrar(nome, usuario, senha)) {
                lblMensagem.setStyle("-fx-text-fill: green;");
                lblMensagem.setText("Conta criada com sucesso! Redirecionando...");
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException ignored) {
                    }
                    javafx.application.Platform.runLater(() -> new LoginController(stage).mostrarLogin());
                }).start();
            } else {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("Usuário já existe. Escolha outro nome.");
            }
        });

        btnVoltar.setOnAction(e -> new LoginController(stage).mostrarLogin());

        root.getChildren().addAll(
                lblTitulo,
                new Separator(),
                txtNome,
                txtUsuario,
                txtSenha,
                txtConfirmarSenha,
                btnCadastrar,
                btnVoltar,
                lblMensagem);

        Scene scene = new Scene(root, 400, 450);
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
