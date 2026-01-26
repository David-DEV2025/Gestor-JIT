package com.gestorjit.controller;

import com.gestorjit.util.ManualUsuarioHelper;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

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
        listTopicos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                FontAwesomeSolid icon = getIconForTopico(item);
                if (icon != null) {
                    setText(removerEmojiInicial(item));
                    FontIcon fontIcon = new FontIcon(icon);
                    fontIcon.setIconSize(14);
                    fontIcon.setIconColor(Color.web("#003366"));
                    setGraphic(fontIcon);
                    setGraphicTextGap(8);
                } else {
                    setText(item);
                    setGraphic(null);
                }
            }
        });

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
        // Adiciona listener para links clicados no HTML
        webView.getEngine().setOnAlert(event -> {
            // Não usado, mas pode ser útil para debug
        });
        webView.getEngine().locationProperty().addListener((obs, oldLoc, newLoc) -> {
            if (newLoc != null && newLoc.startsWith("about:blank#")) {
                String hash = newLoc.substring("about:blank#".length());
                // Procura o tópico correspondente ao hash
                for (String key : conteudoMap.keySet()) {
                    String normalized = key.toLowerCase().replaceAll("[^a-z0-9]", "");
                    if (hash.equals(normalized)) {
                        listTopicos.getSelectionModel().select(key);
                        break;
                    }
                }
            }
        });

        // --- Topo: Título e Botões ---
        Label titulo = new Label("Manual / Ajuda");
        titulo.getStyleClass().add("page-title");
        // titulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Button btnExportar = new Button("Baixar Manual em PDF");
        btnExportar.setOnAction(e -> exportarManualPDF());
        Button btnImprimir = new Button("Imprimir Manual");
        btnImprimir.setOnAction(e -> imprimirManual());

        ToolBar toolbar = new ToolBar(titulo, new Separator(), btnExportar, btnImprimir);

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
            // Adiciona âncoras para navegação
            StringBuilder sb = new StringBuilder();
            sb.append("<html><body style='font-family: sans-serif; padding: 20px;'>");
            sb.append(htmlContent);
            sb.append("<script>document.querySelectorAll('a[href^=\\'#]').forEach(function(a){a.onclick=function(e){e.preventDefault();window.location.hash=a.getAttribute('href').substring(1);};});</script>");
            sb.append("</body></html>");
            webView.getEngine().loadContent(sb.toString());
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

    private static FontAwesomeSolid getIconForTopico(String topico) {
        String t = topico.toLowerCase();
        if (t.contains("limpeza")) {
            return FontAwesomeSolid.BROOM;
        }
        if (t.contains("recupero minha senha")) {
            return FontAwesomeSolid.KEY;
        }
        if (t.contains("falhas") && t.contains("erros")) {
            return FontAwesomeSolid.EXCLAMATION_TRIANGLE;
        }
        if (t.contains("logs") && t.contains("diagn")) {
            return FontAwesomeSolid.FILE_ALT;
        }
        if (t.contains("histórico") && t.contains("auditoria")) {
            return FontAwesomeSolid.ARCHIVE;
        }
        return null;
    }

    private static String removerEmojiInicial(String texto) {
        return texto.replaceFirst("^[^\\p{L}\\p{N}]+\\s*", "");
    }

    private void imprimirManual() {
        try {
            javafx.print.PrinterJob job = javafx.print.PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(null)) {
                boolean success = job.printPage(webView);
                if (success) {
                    job.endJob();
                    new Alert(Alert.AlertType.INFORMATION, "Manual enviado para impressão.").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Falha ao imprimir o manual.").show();
                }
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erro ao imprimir: " + ex.getMessage()).show();
        }
    }
}
