package com.gestorjit.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class AboutAppController {
    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #f0f2f5, #e6f7ff);");

        // Logo
        try {
            Image logo = new Image(getClass().getResourceAsStream("/images/logo.JIT.png"));
            ImageView iv = new ImageView(logo);
            iv.setFitHeight(150);
            iv.setPreserveRatio(true);
            iv.setEffect(new javafx.scene.effect.DropShadow(20, javafx.scene.paint.Color.rgb(0,0,0,0.15)));
            root.getChildren().add(iv);
        } catch (Exception ignored) {}

        // Título Principal
        Label subtitle = new Label("Sistema de Gestão de Estoque e Ferramentas");
        subtitle.getStyleClass().add("page-title");
        // subtitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #003366;");

        // Container de Informações (Card)
        VBox infoCard = new VBox(15);
        infoCard.setMaxWidth(700);
        infoCard.setPadding(new Insets(30));
        infoCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 5);");
        infoCard.setAlignment(Pos.CENTER_LEFT);

        infoCard.getChildren().addAll(
            criarItemSobre("Sobre:", "Aplicativo desktop para gestão completa de estoque, ferramentas e processos logísticos. Inclui dashboards de KPIs, controle de entradas/saídas e liquidação de empenho."),
            new Separator(),
            criarItemSobre("Versão:", "2.0.0 (Build 2025)"),
            new Separator(),
            criarItemSobre("Tecnologias:", "Java 17 LTS, JavaFX, SQLite, Apache POI (Excel) e OpenPDF."),
            new Separator(),
            criarItemSobre("Licença:", "Uso interno exclusivo - Prefeitura Municipal de Duque de Caxias."),
            new Separator(),
            criarItemSobre("Suporte:", "Ouvidoria Geral do Município (OGM).")
        );

        Label footer = new Label("Desenvolvido com foco em eficiência e transparência.");
        footer.setStyle("-fx-font-size: 12px; -fx-text-fill: #999999; -fx-padding: 20 0 0 0;");

        root.getChildren().addAll(subtitle, infoCard, footer);
        return root;
    }

    private Node criarItemSobre(String label, String value) {
        VBox box = new VBox(5);
        Label l = new Label(label);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #003366; -fx-font-size: 14px;");
        Label v = new Label(value);
        v.setWrapText(true);
        v.setStyle("-fx-text-fill: #333333; -fx-font-size: 14px;");
        box.getChildren().addAll(l, v);
        return box;
    }
}
