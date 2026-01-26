package com.gestorjit.controller;

import com.gestorjit.service.DashboardService;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.chart.*;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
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
        content.setPadding(new Insets(20));
        content.setPickOnBounds(false);

        // --- Logo sobreposta à esquerda ---
        try {
            Image logoImg = new Image(getClass().getResourceAsStream("/images/logo.JIT.png"));
            ImageView imgView = new ImageView(logoImg);
            imgView.setFitHeight(180);
            imgView.setPreserveRatio(true);
            StackPane.setAlignment(imgView, Pos.TOP_LEFT);
            StackPane.setMargin(imgView, new Insets(10, 0, 0, 10));
            root.getChildren().add(imgView);
        } catch (Exception ignored) {}

        // --- KPIs ---
        HBox kpiContainer = new HBox(20);
        kpiContainer.setAlignment(Pos.CENTER);
        kpiContainer.setPadding(new Insets(20, 0, 20, 0));

        kpiContainer.getChildren()
                .add(criarCard("Estoque Físico", service.getTotalEstoqueFisico() + " Unid", "📦", "#007bff"));
        kpiContainer.getChildren()
                .add(criarCard("Saldo Empenho", service.getTotalSaldoEmpenho() + " Unid", "📋", "#28a745"));
        kpiContainer.getChildren()
                .add(criarCard("Desperdício", service.getTotalDesperdicioItens() + " Itens", "🗑", "#dc3545"));

        int totalFerr = service.getTotalFerramentas();
        int emUso = service.getFerramentasEmUso();
        kpiContainer.getChildren()
                .add(criarCard("Ferramentas", emUso + " / " + totalFerr + " em uso", "🔧", "#ffc107"));

        // --- Título acima das KPIs ---
        Label tituloKpi = new Label("Monitoramento em Tempo Real");
        tituloKpi.getStyleClass().add("page-title");
        // tituloKpi.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #3366CC;"); // Removed inline style
        tituloKpi.setAlignment(Pos.CENTER);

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
        grids.add(criarGraficoPizza("Desperdício por Motivo", service.getDesperdicioPorMotivo()), 0, 1);

        // Gráfico 3: Pizza Ferramentas
        Map<String, Integer> toolsData = new LinkedHashMap<>();
        toolsData.put("Disponível", totalFerr - emUso);
        toolsData.put("Em Uso", emUso);
        grids.add(criarGraficoPizza("Status Ferramentas", toolsData), 1, 1);

        // Gráfico 4: Empenho (Saldo vs Estoque Físico)
        Map<String, Integer> empenhoData = new LinkedHashMap<>();
        empenhoData.put("Saldo Empenho", service.getTotalSaldoEmpenho());
        empenhoData.put("Convertido em Físico", service.getTotalEstoqueFisico());
        grids.add(criarGraficoPizza("Status do Empenho", empenhoData), 2, 1);

        lineChart.setPrefSize(1080, 260);
        grids.add(lineChart, 0, 0, 3, 1);

        VBox centerLayout = new VBox(12);
        centerLayout.setAlignment(Pos.TOP_CENTER);
        centerLayout.getChildren().addAll(tituloKpi, kpiContainer, grids);
        content.setCenter(centerLayout);
        root.getChildren().add(content);

        root.widthProperty().addListener((o, old, val) -> canvas.setWidth(val.doubleValue()));
        root.heightProperty().addListener((o, old, val) -> canvas.setHeight(val.doubleValue()));

        return root;
    }

    private void styleChart(Chart chart) {
        chart.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-background-radius: 10;");
        chart.setPrefSize(360, 240);
        for (Node n : chart.lookupAll(".chart-title")) {
            n.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        }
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

    private VBox criarGraficoPizza(String titulo, Map<String, Integer> dados) {
        PieChart chart = new PieChart();
        chart.setTitle(titulo);
        chart.setLegendVisible(false); // Legenda personalizada
        styleChart(chart);

        double total = dados.values().stream().mapToDouble(Integer::doubleValue).sum();
        List<PieChart.Data> chartData = new ArrayList<>();
        List<LegendItem> legendData = new ArrayList<>();

        // Paleta de cores suave/profissional
        String[] colors = {
            "#4E79A7", "#F28E2B", "#E15759", "#76B7B2", "#59A14F",
            "#EDC948", "#B07AA1", "#FF9DA7", "#9C755F", "#BAB0AC"
        };

        int i = 0;
        for (Map.Entry<String, Integer> entry : dados.entrySet()) {
            double val = entry.getValue();
            if (val <= 0) continue; // Ignorar valores zerados

            double pct = (total > 0) ? (val / total * 100) : 0;
            String label = String.format("%.2f%%", pct);

            PieChart.Data d = new PieChart.Data(label, val);
            chartData.add(d);

            String color = colors[i % colors.length];
            legendData.add(new LegendItem(entry.getKey(), color));
            i++;
        }

        chart.getData().addAll(chartData);

        // Criar Legenda Personalizada
        FlowPane legend = new FlowPane();
        legend.setAlignment(Pos.CENTER);
        legend.setHgap(15);
        legend.setVgap(5);
        legend.setPadding(new Insets(5));

        for (LegendItem item : legendData) {
            Circle c = new Circle(5, Color.web(item.color));
            Label l = new Label(item.name);
            l.setStyle("-fx-font-size: 11px; -fx-text-fill: #333;");
            HBox box = new HBox(5, c, l);
            box.setAlignment(Pos.CENTER_LEFT);
            legend.getChildren().add(box);
        }

        // Aplicar cores aos fatias (após renderização)
        Platform.runLater(() -> {
            for (int k = 0; k < chartData.size(); k++) {
                Node n = chartData.get(k).getNode();
                if (n != null) {
                    String c = legendData.get(k).color;
                    n.setStyle("-fx-pie-color: " + c + ";");
                }
            }
        });

        VBox container = new VBox(5, chart, legend);
        container.setAlignment(Pos.CENTER);
        container.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-background-radius: 10; -fx-padding: 10;");
        // Remove style from chart to avoid double background
        chart.setStyle("-fx-background-color: transparent;");
        
        return container;
    }

    private static class LegendItem {
        String name;
        String color;
        LegendItem(String name, String color) { this.name = name; this.color = color; }
    }
}