package com.gestorjit.controller;

import com.gestorjit.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RecuperarSenhaController {

    private final Stage stage;
    private final AuthService authService;

    public RecuperarSenhaController(Stage stage) {
        this.stage = stage;
        this.authService = new AuthService();
    }

    public void mostrarRecuperacao() {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f4f4f4;");

        Label lblTitulo = new Label("Recuperar Senha");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #003366;");

        Label lblInstrucao = new Label("Informe seu nome de usuário:");
        lblInstrucao.setStyle("-fx-text-fill: #666;");

        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("Nome de Usuário");
        txtUsuario.setMaxWidth(280);

        VBox panelNovaSenha = new VBox(10);
        panelNovaSenha.setAlignment(Pos.CENTER);
        panelNovaSenha.setVisible(false);
        panelNovaSenha.setManaged(false);

        PasswordField txtNovaSenha = new PasswordField();
        txtNovaSenha.setPromptText("Nova Senha");
        txtNovaSenha.setMaxWidth(280);

        PasswordField txtConfirmarSenha = new PasswordField();
        txtConfirmarSenha.setPromptText("Confirmar Nova Senha");
        txtConfirmarSenha.setMaxWidth(280);

        panelNovaSenha.getChildren().addAll(txtNovaSenha, txtConfirmarSenha);

        Button btnVerificar = new Button("VERIFICAR USUÁRIO");
        btnVerificar.setMaxWidth(280);
        btnVerificar.setStyle("-fx-background-color: #003366; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnRedefinir = new Button("REDEFINIR SENHA");
        btnRedefinir.setMaxWidth(280);
        btnRedefinir.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRedefinir.setVisible(false);
        btnRedefinir.setManaged(false);

        Button btnVoltar = new Button("Voltar ao Login");
        btnVoltar.setStyle("-fx-background-color: transparent; -fx-text-fill: #003366; -fx-underline: true;");

        Label lblMensagem = new Label();

        btnVerificar.setOnAction(e -> {
            String usuario = txtUsuario.getText().trim();
            if (usuario.isEmpty()) {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("Informe o nome de usuário.");
                return;
            }

            if (authService.usuarioExiste(usuario)) {
                lblMensagem.setStyle("-fx-text-fill: green;");
                lblMensagem.setText("Usuário encontrado! Defina a nova senha.");
                txtUsuario.setDisable(true);
                btnVerificar.setVisible(false);
                btnVerificar.setManaged(false);
                panelNovaSenha.setVisible(true);
                panelNovaSenha.setManaged(true);
                btnRedefinir.setVisible(true);
                btnRedefinir.setManaged(true);
            } else {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("Usuário não encontrado.");
            }
        });

        btnRedefinir.setOnAction(e -> {
            String usuario = txtUsuario.getText().trim();
            String novaSenha = txtNovaSenha.getText();
            String confirmar = txtConfirmarSenha.getText();

            if (novaSenha.isEmpty()) {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("Informe a nova senha.");
                return;
            }

            if (!novaSenha.equals(confirmar)) {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("As senhas não coincidem.");
                return;
            }

            if (novaSenha.length() < 4) {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("A senha deve ter no mínimo 4 caracteres.");
                return;
            }

            if (authService.recuperarSenha(usuario, novaSenha)) {
                lblMensagem.setStyle("-fx-text-fill: green;");
                lblMensagem.setText("Senha redefinida com sucesso! Redirecionando...");
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException ignored) {
                    }
                    javafx.application.Platform.runLater(() -> new LoginController(stage).mostrarLogin());
                }).start();
            } else {
                lblMensagem.setStyle("-fx-text-fill: red;");
                lblMensagem.setText("Erro ao redefinir senha.");
            }
        });

        btnVoltar.setOnAction(e -> new LoginController(stage).mostrarLogin());

        root.getChildren().addAll(
                lblTitulo,
                new Separator(),
                lblInstrucao,
                txtUsuario,
                btnVerificar,
                panelNovaSenha,
                btnRedefinir,
                btnVoltar,
                lblMensagem);

        Scene scene = new Scene(root, 400, 450);
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
