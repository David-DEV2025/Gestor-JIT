package com.gestorjit.controller;

import com.gestorjit.util.ManualUsuarioHelper;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Map;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

public class ManualUsuarioController {

    private WebView webView;
    private ListView<String> listTopicos;
    private Map<String, String> conteudoMap;

    public ManualUsuarioController() {
        this.conteudoMap = ManualUsuarioHelper.getTopicos();
    }

    public Node getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // --- Lateral: Lista de Tópicos e Busca ---
        BorderPane leftPane = new BorderPane();
        TextField txtBusca = new TextField();
        txtBusca.setPromptText("Buscar tópico...");

        listTopicos = new ListView<>();
        listTopicos.getItems().addAll(conteudoMap.keySet());

        // Filtro de busca
        txtBusca.textProperty().addListener((obs, oldVal, newVal) -> {
            listTopicos.getItems().clear();
            for (String key : conteudoMap.keySet()) {
                if (key.toLowerCase().contains(newVal.toLowerCase())) {
                    listTopicos.getItems().add(key);
                }
            }
        });

        listTopicos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                exibirTopico(newVal);
            }
        });

        leftPane.setTop(txtBusca);
        leftPane.setCenter(listTopicos);
        leftPane.setPrefWidth(250);
        BorderPane.setMargin(leftPane, new Insets(0, 10, 0, 0));

        // --- Centro: Conteúdo (WebView) ---
        webView = new WebView();

        // --- Topo: Botões ---
        Button btnExportar = new Button("Baixar Manual em PDF");
        btnExportar.setOnAction(e -> exportarManualPDF());

        ToolBar toolbar = new ToolBar(btnExportar);

        root.setTop(toolbar);
        root.setLeft(leftPane);
        root.setCenter(webView);

        // Exibir primeiro tópico por padrão
        if (!conteudoMap.isEmpty()) {
            String first = conteudoMap.keySet().iterator().next();
            listTopicos.getSelectionModel().select(first);
        }

        return root;
    }

    private void exibirTopico(String titulo) {
        String htmlContent = conteudoMap.get(titulo);
        if (htmlContent != null) {
            String fullHtml = "<html><body style='font-family: sans-serif; padding: 20px;'>" + htmlContent
                    + "</body></html>";
            webView.getEngine().loadContent(fullHtml);
        }
    }

    private void exportarManualPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Manual PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("Manual_Usuario_GestorJIT.pdf");

        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try (FileOutputStream fos = new FileOutputStream(file)) {
                Document document = new Document();
                PdfWriter.getInstance(document, fos);
                document.open();

                document.add(new Paragraph("Manual do Usuário - Gestor JIT"));
                document.add(new Paragraph(" "));

                for (Map.Entry<String, String> entry : conteudoMap.entrySet()) {
                    // Título
                    com.lowagie.text.Font fontTitulo = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 16,
                            com.lowagie.text.Font.BOLD);
                    document.add(new Paragraph(entry.getKey(), fontTitulo));
                    document.add(new Paragraph(" "));

                    // Conteúdo (Simples conversão de HTML para texto por enquanto, para não
                    // complicar com parser HTML)
                    // Num sistema real usaria um HTMLWorker ou XMLWorker, mas aqui vamos extrair o
                    // texto básico
                    String texto = entry.getValue().replaceAll("<[^>]*>", ""); // Remove tags HTML basicas
                    document.add(new Paragraph(texto));
                    document.add(new Paragraph(" "));
                    document.add(new Paragraph("--------------------------------------------------"));
                    document.add(new Paragraph(" "));
                }

                document.close();
                new Alert(Alert.AlertType.INFORMATION, "Manual exportado com sucesso!").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro ao exportar manual: " + ex.getMessage()).show();
                ex.printStackTrace();
            }
        }
    }
}
