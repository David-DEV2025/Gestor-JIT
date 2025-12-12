package com.gestorjit.controller;

import com.gestorjit.service.AuthService;
import javafx.animation.AnimationTimer;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainController {

    private Stage stage;

    public MainController(Stage stage) {
        this.stage = stage;
    }

    public void iniciarSistema() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("dashboard-root");

        // --- Menu Lateral (Barra de Acessos) ---
        VBox menu = new VBox(0);
        menu.getStyleClass().add("menu-sidebar");
        menu.setPrefWidth(220);

        Label lblMenu = new Label("BARRA DE ACESSOS");
        lblMenu.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px; -fx-padding: 20;");

        Button btnHome = criarBotaoMenu("🏠 Início / Dashboard");
        Button btnEstoque = criarBotaoMenu("📦 Estoque / Materiais");
        Button btnEntrada = criarBotaoMenu("📥 Registrar Entrada");
        Button btnSaida = criarBotaoMenu("📤 Saída / Requisição");
        Button btnLiquidacao = criarBotaoMenu("💰 Liquidação de Empenho");
        Button btnDesperdicio = criarBotaoMenu("🗑️ Baixa por Desperdício");
        Button btnFerramentas = criarBotaoMenu("🔧 Ferramentas / BP");
        Button btnCompras = criarBotaoMenu("🛒 Pedido de Compras");
        Button btnCadastros = criarBotaoMenu("👥 Cadastro de Pessoas");
        Button btnRelatorios = criarBotaoMenu("📊 Relatórios");
        Button btnManual = criarBotaoMenu("❓ Manual / Ajuda");
        Button btnSair = criarBotaoMenu("🚪 Sair");

        menu.getChildren().add(lblMenu);
        menu.getChildren().add(new Separator());
        menu.getChildren().addAll(btnHome, btnEstoque, btnEntrada, btnSaida, btnLiquidacao, btnDesperdicio);
        menu.getChildren().add(new Separator());
        menu.getChildren().addAll(btnFerramentas, btnCompras, btnCadastros);
        menu.getChildren().add(new Separator());
        menu.getChildren().addAll(btnRelatorios, btnManual);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        menu.getChildren().add(spacer);

        menu.getChildren().add(new Separator());
        menu.getChildren().add(btnSair);

        // --- Ações De Navegação ---
        btnHome.setOnAction(e -> root.setCenter(new HomeController().getView()));
        btnEstoque.setOnAction(e -> root.setCenter(new EstoqueController().getView()));
        btnEntrada.setOnAction(e -> root.setCenter(new EntradaController().getView()));
        btnSaida.setOnAction(e -> root.setCenter(new SaidaController().getView()));
        btnLiquidacao.setOnAction(e -> root.setCenter(new LiquidacaoController().getView()));
        btnDesperdicio.setOnAction(e -> root.setCenter(new DesperdicioController().getView()));
        btnFerramentas.setOnAction(e -> root.setCenter(new FerramentaController().getView()));
        btnCompras.setOnAction(e -> root.setCenter(new PedidoCompraController().getView()));
        btnCadastros.setOnAction(e -> root.setCenter(new CadastroPessoasController().getView()));
        btnRelatorios.setOnAction(e -> root.setCenter(new RelatorioController().getView()));
        btnManual.setOnAction(e -> root.setCenter(new ManualUsuarioController().getView()));

        btnSair.setOnAction(e -> {
            AuthService.logout();
            new LoginController(stage).mostrarLogin();
        });

        root.setLeft(menu);

        // Tela Inicial Padrão
        root.setCenter(new HomeController().getView());

        // --- Barra de Status (Footer) ---
        HBox statusBar = new HBox(20);
        statusBar.setStyle(
                "-fx-background-color: #e0e0e0; -fx-padding: 5; -fx-border-color: #ccc; -fx-border-width: 1 0 0 0;");
        statusBar.setAlignment(Pos.CENTER_LEFT);

        // Usuário
        String nomeUsuario = (AuthService.getUsuarioLogado() != null) ? AuthService.getUsuarioLogado().getNome()
                : "Visitante";
        Label lblUser = new Label("👤 Usuário: " + nomeUsuario);
        lblUser.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");

        // Relógio
        Label lblRelogio = new Label();
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                lblRelogio.setText(
                        "🕒 " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            }
        };
        timer.start();

        // Status Conexão
        Label lblStatus = new Label("🟢 Sistema Online");
        lblStatus.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

        Region statusSpacer = new Region();
        HBox.setHgrow(statusSpacer, Priority.ALWAYS);

        statusBar.getChildren().addAll(lblUser, statusSpacer, lblRelogio, new Separator(Orientation.VERTICAL),
                lblStatus);
        root.setBottom(statusBar);

        // --- Cena e Stage ---
        Scene scene = new Scene(root, 1280, 800);
        if (getClass().getResource("/css/styles.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        }

        stage.setTitle("Gestor JIT - Sistema de Controle de Estoque");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.setMaximized(true);

        // Alertas
        new com.gestorjit.service.AlertaService().verificarAlertasCriticos();
    }

    private Button criarBotaoMenu(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("menu-button");
        return btn;
    }
}
