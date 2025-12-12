package com.gestorjit.controller;

import com.gestorjit.service.DashboardService;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.chart.*;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class HomeController {

    private final DashboardService service;
    private Canvas canvas;
    private double mouseX = 0;
    private double mouseY = 0;

    public HomeController() {
        this.service = new DashboardService();
    }

    public Node getView() {
        StackPane root = new StackPane();
        root.getStyleClass().add("dashboard-root");

        // 1. Fundo (Partículas)
        canvas = new Canvas(1200, 800);
        root.getChildren().add(canvas);
        iniciarAnimacaoParticulas();

        root.setOnMouseMoved(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });

        // 2. Conteúdo
        BorderPane content = new BorderPane();
        content.setPadding(new Insets(30));
        content.setPickOnBounds(false); // Deixar passar cliques para o canvas se necessário (mas cards pegam clique)

        // --- Cabeçalho com Logo Maior ---
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);

        try {
            Image logoImg = new Image(getClass().getResourceAsStream("/images/logo.JIT.png"));
            ImageView imgView = new ImageView(logoImg);
            imgView.setFitHeight(150); // AUMENTADO conforme solicitação
            imgView.setPreserveRatio(true);
            header.getChildren().add(imgView);
        } catch (Exception e) {
            Label lblErro = new Label("GESTOR JIT");
            lblErro.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #003366;");
            header.getChildren().add(lblErro);
        }

        Label lblSub = new Label("Monitoramento em Tempo Real");
        lblSub.setStyle("-fx-font-size: 18px; -fx-text-fill: #555; -fx-font-weight: bold;");
        header.getChildren().add(lblSub);

        // --- KPIs ---
        HBox kpiContainer = new HBox(20);
        kpiContainer.setAlignment(Pos.CENTER);
        kpiContainer.setPadding(new Insets(40, 0, 40, 0));

        kpiContainer.getChildren()
                .add(criarCard("Estoque Físico", service.getTotalEstoqueFisico() + " Unid", "📦", "#007bff"));
        kpiContainer.getChildren()
                .add(criarCard("Saldo Empenho", service.getTotalSaldoEmpenho() + " Unid", "📋", "#28a745"));
        kpiContainer.getChildren()
                .add(criarCard("Desperdício", service.getTotalDesperdicioItens() + " Itens", "🗑️", "#dc3545"));

        int totalFerr = service.getTotalFerramentas();
        int emUso = service.getFerramentasEmUso();
        kpiContainer.getChildren()
                .add(criarCard("Ferramentas", emUso + " / " + totalFerr + " em uso", "🔧", "#ffc107"));

        // --- Gráficos ---
        GridPane grids = new GridPane();
        grids.setHgap(20);
        grids.setVgap(20);
        grids.setAlignment(Pos.CENTER);

        // Gráfico 1: Linha
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Últimos 7 Dias");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Quantidade");
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Saída de Materiais");
        lineChart.setLegendVisible(false);
        XYChart.Series<String, Number> seriesSaida = new XYChart.Series<>();
        Map<String, Integer> dadosSaida = service.getSaidasUltimosDias(7);
        dadosSaida.forEach((data, qtd) -> seriesSaida.getData().add(new XYChart.Data<>(data.substring(5), qtd)));
        lineChart.getData().add(seriesSaida);
        styleChart(lineChart);

        // Gráfico 2: Pizza Desperdício
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Desperdício por Motivo");
        Map<String, Integer> dadosDesp = service.getDesperdicioPorMotivo();
        dadosDesp.forEach((motivo, qtd) -> pieChart.getData().add(new PieChart.Data(motivo, qtd)));
        styleChart(pieChart);

        // Gráfico 3: Pizza Ferramentas
        PieChart toolsChart = new PieChart();
        toolsChart.setTitle("Status Ferramentas");
        toolsChart.getData().add(new PieChart.Data("Disponível", totalFerr - emUso));
        toolsChart.getData().add(new PieChart.Data("Em Uso", emUso));
        styleChart(toolsChart);

        grids.add(lineChart, 0, 0, 2, 1);
        grids.add(pieChart, 0, 1);
        grids.add(toolsChart, 1, 1);

        VBox centerLayout = new VBox(20);
        centerLayout.setAlignment(Pos.TOP_CENTER);
        centerLayout.getChildren().addAll(header, kpiContainer, grids);

        ScrollPane scroll = new ScrollPane(centerLayout);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        scroll.setPannable(true);

        content.setCenter(scroll);
        root.getChildren().add(content);

        root.widthProperty().addListener((o, old, val) -> canvas.setWidth(val.doubleValue()));
        root.heightProperty().addListener((o, old, val) -> canvas.setHeight(val.doubleValue()));

        return root;
    }

    private void styleChart(Chart chart) {
        chart.setStyle(
                "-fx-background-color: rgba(255,255,255,0.85); -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        chart.setPrefSize(400, 300);
    }

    private Node criarCard(String titulo, String valor, String icone, String corDestaque) {
        VBox card = new VBox(10);
        card.getStyleClass().add("kpi-card");
        card.setAlignment(Pos.CENTER_LEFT);

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label lblIcon = new Label(icone);
        lblIcon.setStyle("-fx-font-size: 24px; -fx-text-fill: " + corDestaque + ";");
        HBox iconContainer = new HBox(lblIcon);
        iconContainer.getStyleClass().add("kpi-icon-container");
        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("kpi-title");
        topRow.getChildren().addAll(iconContainer, lblTitulo);

        Label lblValor = new Label(valor);
        lblValor.getStyleClass().add("kpi-value");

        Circle decor = new Circle(3, Color.web(corDestaque));
        card.getChildren().addAll(topRow, lblValor, decor);
        return card;
    }

    private void iniciarAnimacaoParticulas() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        List<Particle> particles = new ArrayList<>();
        int numParticles = 80;
        Random rand = new Random();

        for (int i = 0; i < numParticles; i++) {
            particles.add(new Particle(rand.nextDouble() * 1200, rand.nextDouble() * 800)); // Inicializar assumindo
                                                                                            // tamanho médio
        }

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double w = canvas.getWidth();
                double h = canvas.getHeight();

                gc.clearRect(0, 0, w, h);
                // Fundo claro tech
                gc.setFill(Color.web("#f4f7f6"));
                gc.fillRect(0, 0, w, h);

                gc.setFill(Color.web("#003366"));

                for (Particle p : particles) {
                    p.update(w, h);

                    // Desenhar ponto
                    gc.setGlobalAlpha(0.5);
                    gc.fillOval(p.x, p.y, 4, 4);

                    // Conectar vizinhos
                    for (Particle other : particles) {
                        double dist = Math.hypot(p.x - other.x, p.y - other.y);
                        if (dist < 100) {
                            gc.setStroke(Color.web("#003366"));
                            gc.setLineWidth(0.5);
                            gc.setGlobalAlpha(1.0 - dist / 100.0);
                            gc.strokeLine(p.x, p.y, other.x, other.y);
                        }
                    }

                    // Conectar Mouse
                    double distMouse = Math.hypot(p.x - mouseX, p.y - mouseY);
                    if (distMouse < 150) {
                        gc.setStroke(Color.web("#00d4ff")); // Ciano para interação humana
                        gc.setLineWidth(1.0);
                        gc.setGlobalAlpha(1.0 - distMouse / 150.0);
                        gc.strokeLine(p.x, p.y, mouseX, mouseY);
                    }
                }
            }
        };
        timer.start();
    }

    private static class Particle {
        double x, y, vx, vy;

        Particle(double x, double y) {
            this.x = x;
            this.y = y;
            // Velocidade aleatória lenta
            this.vx = (Math.random() - 0.5) * 1.0;
            this.vy = (Math.random() - 0.5) * 1.0;
        }

        void update(double w, double h) {
            x += vx;
            y += vy;

            if (x < 0 || x > w)
                vx *= -1;
            if (y < 0 || y > h)
                vy *= -1;
        }
    }
}
