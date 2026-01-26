package com.gestorjit.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.net.URI;

public class AboutAuthorController {
    public Node getView() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #f0f2f5, #e6f7ff);");

        VBox content = new VBox(8);
        content.setPadding(new Insets(0, 30, 30, 30));
        content.setAlignment(Pos.TOP_CENTER);

        try {
            Image foto = new Image(getClass().getResourceAsStream("/images/autor.png"));
            ImageView iv = new ImageView(foto);
            iv.setFitHeight(140);
            iv.setPreserveRatio(true);
            iv.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 5);");
            content.getChildren().add(iv);
        } catch (Exception ignored) {}

        Label title = new Label("Sobre o Autor");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #003366;");

        try {
            Image logoImg = new Image(getClass().getResourceAsStream("/images/logo.JIT.png"));
            ImageView logoView = new ImageView(logoImg);
            logoView.setFitHeight(180);
            logoView.setPreserveRatio(true);
            StackPane.setAlignment(logoView, Pos.TOP_LEFT);
            StackPane.setMargin(logoView, new Insets(0, 0, 0, 10));
            root.getChildren().add(logoView);
        } catch (Exception ignored) {}

        VBox infoCard = new VBox(15);
        infoCard.setMaxWidth(700);
        infoCard.setPadding(new Insets(30));
        infoCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 5);");
        infoCard.setAlignment(Pos.CENTER_LEFT);

        infoCard.getChildren().addAll(
            criarItemSobre("Nome:", "David Antonio de Freitas"),
            new Separator(),
            criarItemSobre("Cargo:", "Diretor de Análise de Dados (2025)"),
            new Separator(),
            criarItemSobre("Matrícula:", "45.651-9"),
            new Separator(),
            criarItemSobre("Lotação:", "Ouvidoria Geral do Município - OGM / Prefeitura de Duque de Caxias"),
            new Separator(),
            criarItemSobre("Formação:", "Administração de Empresas\nAnálise e Desenvolvimento de Sistemas"),
            new Separator(),
            criarItemSobre("Contatos do Autor:", "Celular (WhatsApp): (21)97722-5468\nE-mail: dfreitas001.adm@gmail.com / dfreitas.adm@outlook.com"),
            new Separator(),
            criarLinkedInSection()
        );

        content.getChildren().addAll(title, infoCard);
        root.getChildren().add(content);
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

    private Node criarLinkedInSection() {
        VBox box = new VBox(5);
        Label l = new Label("LinkedIn:");
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #003366; -fx-font-size: 14px;");
        
        String url = "www.linkedin.com/in/david-a-freitas";
        Label v = new Label(url);
        v.setStyle("-fx-text-fill: #0077b5; -fx-font-size: 14px;");
        
        Button btn = new Button("Acessar Perfil");
        btn.setStyle("-fx-background-color: #0077b5; -fx-text-fill: white; -fx-font-weight: bold;");
        btn.setOnAction(e -> {
            try {
                Desktop.getDesktop().browse(new URI("https://" + url));
            } catch (Exception ex) {
            }
        });
        
        box.getChildren().addAll(l, v, btn);
        return box;
    }
}
