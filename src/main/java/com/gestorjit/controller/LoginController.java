package com.gestorjit.controller;

import com.gestorjit.service.AuthService;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.application.Platform;

public class LoginController {

    private AuthService authService;
    private Stage stage;

    // Variáveis para Drag&Drop da janela
    private double xOffset = 0;
    private double yOffset = 0;

    public LoginController(Stage stage) {
        this.stage = stage;
        this.authService = new AuthService();
    }

    public void mostrarLogin() {
        if (stage != null && stage.isShowing()) {
            stage.close();
        }

        Stage loginStage = new Stage();
        loginStage.initStyle(StageStyle.TRANSPARENT); // Mudado para TRANSPARENT para suportar o recorte arredondado
                                                      // real

        StackPane rootContainer = new StackPane();
        rootContainer.getStyleClass().add("login-root");

        // --- Logica de arrastar a janela (Draggable) ---
        rootContainer.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        rootContainer.setOnMouseDragged(event -> {
            loginStage.setX(event.getScreenX() - xOffset);
            loginStage.setY(event.getScreenY() - yOffset);
        });

        // --- Botão Fechar (X) ---
        Button btnClose = new Button("X");
        // Ajustado para cor escura, já que o fundo agora é transparente/branco
        btnClose.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #555; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        btnClose.setOnAction(e -> Platform.exit());

        HBox topBar = new HBox(btnClose);
        topBar.setAlignment(Pos.TOP_RIGHT);
        topBar.setPadding(new javafx.geometry.Insets(15)); // Um pouco mais de padding para não ficar colado na borda
                                                           // arredondada
        topBar.setPickOnBounds(false);

        // --- Conteúdo Central ---
        VBox centerBox = new VBox();
        centerBox.setAlignment(Pos.CENTER);

        VBox card = new VBox(20);
        card.setMaxWidth(400);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("login-card");

        // REMOVIDO: Label "GESTOR JIT" conforme solicitado
        // Label lblTitulo = new Label("GESTOR JIT"); ...

        Label lblSubtitulo = new Label("Painel Administrativo");
        lblSubtitulo.getStyleClass().add("login-subtitle");

        // Logo
        try {
            javafx.scene.image.Image logoImage = new javafx.scene.image.Image(
                    getClass().getResourceAsStream("/images/logo.JIT.png"));
            javafx.scene.image.ImageView imgLogo = new javafx.scene.image.ImageView(logoImage);
            imgLogo.setFitHeight(120); // Um pouco maior já que não tem o texto GESTOR JIT
            imgLogo.setPreserveRatio(true);
            card.getChildren().add(imgLogo);
        } catch (Exception e) {
            // Se falhar logo, mostrar texto como fallback
            Label lblFallback = new Label("Gestor JIT");
            lblFallback.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #003366;");
            card.getChildren().add(lblFallback);
        }

        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("Usuário");
        txtUsuario.getStyleClass().add("text-field");

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Senha");
        txtSenha.getStyleClass().add("password-field");

        Button btnEntrar = new Button("ACESSAR SISTEMA");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.getStyleClass().add("button");

        Label lblMensagem = new Label();
        lblMensagem.setStyle("-fx-text-fill: #ff6666; -fx-font-weight: bold;");

        btnEntrar.setOnAction(e -> {
            String u = txtUsuario.getText();
            String s = txtSenha.getText();
            if (authService.login(u, s)) {
                lblMensagem.setText("Login Sucesso!");
                try {
                    loginStage.close();
                    Stage mainStage = new Stage();
                    mainStage.initStyle(StageStyle.DECORATED);
                    new MainController(mainStage).iniciarSistema();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao iniciar sistema: " + ex.getMessage());
                    alert.showAndWait();
                }
            } else {
                lblMensagem.setText("Credenciais inválidas.");
            }
        });

        Hyperlink linkEsqueciSenha = new Hyperlink("Esqueci a senha");
        linkEsqueciSenha.setStyle("-fx-text-fill: #777;");
        linkEsqueciSenha.setOnAction(e -> new RecuperarSenhaController(loginStage).mostrarRecuperacao());

        Hyperlink linkCadastrar = new Hyperlink("Criar conta");
        linkCadastrar.setStyle("-fx-text-fill: #00d4ff; -fx-font-weight: bold;");
        linkCadastrar.setOnAction(e -> new CadastroController(loginStage).mostrarCadastro());

        HBox linksBox = new HBox(20);
        linksBox.setAlignment(Pos.CENTER);
        linksBox.getChildren().addAll(linkEsqueciSenha, linkCadastrar);

        card.getChildren().addAll(lblSubtitulo, new Separator(), txtUsuario, txtSenha, btnEntrar,
                lblMensagem, linksBox);

        centerBox.getChildren().add(card);

        // Empilhar: Card no Centro, Botão X no topo (sobrepondo visualmente se
        // alinhado, mas aqui está em Stack)
        // O card é pequeno, o StackPane vai centralizar. O X vai pro Top Right.
        // Mas como root é transparent, o X pode ficar "voando".
        // Melhor: Colocar o X DENTRO do card para garantir que fique visualmente coeso
        // já que não tem janela.
        // O usuário pediu "tirar quadrado". Se o X ficar fora, fica feio.
        // Vamos colocar o X no topo do card.

        // Remontando o Card para incluir o X
        VBox cardContent = new VBox(20);
        cardContent.setAlignment(Pos.CENTER);
        cardContent.getChildren().addAll(lblSubtitulo, new Separator(), txtUsuario, txtSenha, btnEntrar, lblMensagem,
                linksBox);

        // Novo layout do Card com X
        BorderPane cardLayout = new BorderPane();
        HBox cardTop = new HBox(btnClose);
        cardTop.setAlignment(Pos.TOP_RIGHT);

        // Inserir Logo no Topo Central (ou centro do topo)
        // Melhor: VBox com [X a direita] -> [Logo]
        // Ou X flutuando no canto do card.

        StackPane cardStack = new StackPane();
        VBox cardMain = new VBox(20);
        cardMain.setAlignment(Pos.CENTER);

        // Adicionando Logo novamente
        try {
            javafx.scene.image.Image logoImage = new javafx.scene.image.Image(
                    getClass().getResourceAsStream("/images/logo.JIT.png"));
            javafx.scene.image.ImageView imgLogo = new javafx.scene.image.ImageView(logoImage);
            imgLogo.setFitHeight(120);
            imgLogo.setPreserveRatio(true);
            cardMain.getChildren().add(imgLogo);
        } catch (Exception e) {
        }

        cardMain.getChildren().addAll(cardContent.getChildren()); // Move content

        // Botão X no topo direito do Stack do Card
        StackPane.setAlignment(btnClose, Pos.TOP_RIGHT);
        cardStack.getChildren().addAll(cardMain, btnClose);

        // Aplicar estilo ao Stack que agora é o "Card" visual
        cardStack.getStyleClass().add("login-card");
        cardStack.setMaxWidth(400);

        // O rootContainer apenas segura transparentemente
        rootContainer.getChildren().add(cardStack);

        Scene scene = new Scene(rootContainer, 900, 700);
        scene.setFill(Color.TRANSPARENT); // CRÍTICO para o efeito de recorte

        if (getClass().getResource("/css/styles.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        }

        loginStage.setTitle("Gestor JIT");
        loginStage.setScene(scene);
        loginStage.centerOnScreen();
        loginStage.show();
    }
}
