package com.gestorjit.controller;

import com.gestorjit.service.AuthService;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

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

        try {
            stage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/logo.JIT.png")));
        } catch (Exception ignored) {}

        // --- Menu Lateral (Barra de Acessos) ---
        VBox menu = new VBox(0);
        menu.getStyleClass().add("menu-sidebar");
        menu.setPrefWidth(220);

        Label lblMenu = new Label("🎯 BARRA DE ACESSOS");
        lblMenu.setStyle("-fx-text-fill: #39FF14; -fx-font-weight: bold; -fx-font-size: 16px; -fx-padding: 20;");

        Button btnHome = criarBotaoMenu("🏠 Início / Dashboard");
        Button btnStatus = criarBotaoMenu("📈 Painéis de Status");
        Button btnEstoque = criarBotaoMenu("📦 Estoque / Materiais");
        Button btnEntrada = criarBotaoMenu("📥 Registrar Entrada");
        Button btnSaida = criarBotaoMenu("📤 Saída / Requisição");
        Button btnLiquidacao = criarBotaoMenu("💰 Liquidação de Empenho");
        Button btnDesperdicio = criarBotaoMenu("🗑 Baixa por Desperdício");
        Button btnFerramentas = criarBotaoMenu("🔧 Ferramentas / BP");
        Button btnCompras = criarBotaoMenu("🛒 Pedido de Compras");
        Button btnBlocoNotas = criarBotaoMenu("📝 Bloco de Notas");
        Button btnCalculadora = criarBotaoMenu("Calculadora");
        aplicarIconeMenu(btnCalculadora, FontAwesomeSolid.CALCULATOR);
        Button btnAtualizacoes = criarBotaoMenu("🔄 Atualizações");
        Button btnLimpeza = criarBotaoMenu("Limpeza e Conservação");
        aplicarIconeMenu(btnLimpeza, FontAwesomeSolid.BROOM);

        Button btnBackup = criarBotaoMenu("💾 Fazer Backup");
        Button btnCadastros = criarBotaoMenu("👥 Cadastro de Pessoas");
        Button btnCadEmpresas = criarBotaoMenu("🏢 Cadastro de Empresas");
        Button btnRelatorios = criarBotaoMenu("📊 Relatórios");
        Button btnManual = criarBotaoMenu("👁 Manual / Ajuda");
        Button btnAboutApp = criarBotaoMenu("♻ Sobre o Gestor JIT");
        Button btnAboutAuthor = criarBotaoMenu("👤 Sobre o Autor");
        Button btnSair = criarBotaoMenu("🚪 Sair");

        menu.getChildren().add(lblMenu);
        menu.getChildren().add(new Separator());
        menu.getChildren().addAll(btnHome, btnStatus, btnEstoque, btnEntrada, btnSaida, btnLiquidacao, btnDesperdicio);
        menu.getChildren().add(new Separator());
        menu.getChildren().addAll(btnFerramentas, btnCompras, btnCadastros, btnCadEmpresas);
        menu.getChildren().add(new Separator());
        menu.getChildren().addAll(btnBlocoNotas, btnCalculadora, btnRelatorios, btnAtualizacoes, btnLimpeza, btnManual, btnAboutApp, btnAboutAuthor, btnBackup);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        menu.getChildren().add(spacer);

        menu.getChildren().add(new Separator());
        menu.getChildren().add(btnSair);

        // ScrollPane para o menu (responsividade vertical)
        ScrollPane scrollMenu = new ScrollPane(menu);
        scrollMenu.setFitToWidth(true);
        scrollMenu.setFitToHeight(true);
        scrollMenu.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollMenu.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollMenu.setStyle("-fx-background-color: #2c3e50;"); // Match sidebar color if possible

        // --- Ações De Navegação ---
        btnHome.setOnAction(e -> root.setCenter(new HomeController().getView()));
        btnStatus.setOnAction(e -> root.setCenter(new StatusPanelsController().getView()));
        btnEstoque.setOnAction(e -> root.setCenter(new EstoqueController().getView()));
        btnEntrada.setOnAction(e -> root.setCenter(new EntradaController().getView()));
        btnSaida.setOnAction(e -> root.setCenter(new SaidaController().getView()));
        btnLiquidacao.setOnAction(e -> root.setCenter(new LiquidacaoController().getView()));
        btnDesperdicio.setOnAction(e -> root.setCenter(new DesperdicioController().getView()));
        btnFerramentas.setOnAction(e -> root.setCenter(new FerramentaController().getView()));
        btnCompras.setOnAction(e -> root.setCenter(new PedidoCompraController().getView()));
        btnBlocoNotas.setOnAction(e -> root.setCenter(new BlocoNotasController().getView()));
        btnCalculadora.setOnAction(e -> root.setCenter(new CalculadoraController().getView()));
        btnAtualizacoes.setOnAction(e -> root.setCenter(new AtualizacaoController().getView()));
        btnLimpeza.setOnAction(e -> root.setCenter(new LimpezaConservacaoController().getView()));
        btnCadastros.setOnAction(e -> root.setCenter(new CadastroPessoasController().getView()));
        btnCadEmpresas.setOnAction(e -> root.setCenter(new CadastroEmpresasController().getView()));
        btnRelatorios.setOnAction(e -> root.setCenter(new RelatorioController().getView()));
        btnManual.setOnAction(e -> root.setCenter(new ManualUsuarioController().getView()));
        btnAboutApp.setOnAction(e -> root.setCenter(new AboutAppController().getView()));
        btnAboutAuthor.setOnAction(e -> root.setCenter(new AboutAuthorController().getView()));
        btnBackup.setOnAction(e -> root.setCenter(new BackupController().getView()));

        btnSair.setOnAction(e -> {
            verificarBackupAntesDeSair();
        });

        root.setLeft(scrollMenu);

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
        
        // Interceptar o "X" da janela
        stage.setOnCloseRequest(e -> {
            e.consume();
            verificarBackupAntesDeSair();
        });

        stage.centerOnScreen();
        stage.setMaximized(true);

        // Alertas
        new com.gestorjit.service.AlertaService().verificarAlertasCriticos();
        iniciarVerificadorLembretes();
    }

    private void verificarBackupAntesDeSair() {
        if (!BackupController.isBackupRealizadoNaSessao()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Aviso de Backup");
            alert.setHeaderText("⚠️ VOCÊ NÃO FEZ O BACKUP!");
            alert.setContentText("Deseja realmente sair sem fazer backup?");
            
            ButtonType btnSair = new ButtonType("Sair Mesmo Assim", ButtonBar.ButtonData.OK_DONE);
            ButtonType btnFicar = new ButtonType("Ficar e Fazer Backup", ButtonBar.ButtonData.CANCEL_CLOSE);
            
            alert.getButtonTypes().setAll(btnSair, btnFicar);
            
            alert.showAndWait().ifPresent(type -> {
                if (type == btnSair) {
                    javafx.application.Platform.exit();
                    System.exit(0);
                }
            });
        } else {
            javafx.application.Platform.exit();
            System.exit(0);
        }
    }

    private void iniciarVerificadorLembretes() {
        AnimationTimer timer = new AnimationTimer() {
            private long lastCheck = 0;

            @Override
            public void handle(long now) {
                if (now - lastCheck > 10_000_000_000L) { // Verifica a cada 10 segundos (10 * 1e9 ns)
                    lastCheck = now;
                    verificarLembretes();
                }
            }
        };
        timer.start();
    }

    private void verificarLembretes() {
        try {
            com.gestorjit.dao.AnotacaoDAO dao = new com.gestorjit.dao.AnotacaoDAO();
            java.util.List<com.gestorjit.model.Anotacao> pendentes = dao.listarLembretesPendentes(LocalDateTime.now().toString());

            if (!pendentes.isEmpty()) {
                for (com.gestorjit.model.Anotacao a : pendentes) {
                    // Tocar som 3 vezes com intervalo de 3 minutos
                    new Thread(() -> {
                        for (int i = 0; i < 3; i++) {
                            try {
                                java.net.URL somUrl = getClass().getResource("/sounds/alerta_tarefa.mp3");
                                if (somUrl != null) {
                                    new javafx.scene.media.AudioClip(somUrl.toExternalForm()).play();
                                } else {
                                    java.awt.Toolkit.getDefaultToolkit().beep();
                                }

                                // Se não for a última repetição, espera 3 minutos
                                if (i < 2) {
                                    Thread.sleep(180 * 1000); // 3 minutos
                                }
                            } catch (InterruptedException ignored) {
                                break;
                            } catch (Exception ex) {
                                java.awt.Toolkit.getDefaultToolkit().beep();
                            }
                        }
                    }).start();

                    // Mostrar Alerta (precisa ser na thread FX)
                    javafx.application.Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Lembrete - Gestor JIT");
                        alert.setHeaderText("🔔 Lembrete Agendado!");
                        alert.setContentText(a.getTexto() + "\n\n(Data: " + a.getDataLembrete() + ")");
                        alert.show();
                    });

                    // Desativar lembrete para não tocar de novo
                    a.setLembreteAtivo(false);
                    dao.atualizar(a);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<Button> menuButtons = new ArrayList<>();

    private Button criarBotaoMenu(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("menu-button");
        btn.setOnMouseClicked(e -> updateMenuFocus(btn));
        menuButtons.add(btn);
        return btn;
    }

    private void aplicarIconeMenu(Button btn, FontAwesomeSolid icon) {
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(14);
        fontIcon.setIconColor(Color.WHITE);
        btn.setGraphic(fontIcon);
        btn.setGraphicTextGap(8);
    }

    private void updateMenuFocus(Button activeBtn) {
        for (Button b : menuButtons) {
            b.setStyle(""); // Reset inline styles
            b.getStyleClass().remove("menu-button-active");
        }
        activeBtn.getStyleClass().add("menu-button-active");
        // Fallback visual se css nao estiver pronto
        activeBtn.setStyle("-fx-background-color: #004488; -fx-text-fill: white; -fx-border-color: #00d4ff; -fx-border-width: 0 0 0 4;");
    }
}
