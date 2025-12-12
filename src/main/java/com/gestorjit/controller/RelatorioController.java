package com.gestorjit.controller;

import com.gestorjit.util.ReportGenerators;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;

public class RelatorioController {

    public Node getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Central de Relatórios");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        root.getChildren().add(lblTitulo);

        root.getChildren()
                .add(criarBotaoRelatorio("Relatório de Estoque Atualizado (PDF)", e -> exportarPDF("Estoque")));
        root.getChildren()
                .add(criarBotaoRelatorio("Relatório de Entradas - Empenho (PDF)", e -> exportarPDF("EntradasEmpenho")));
        root.getChildren().add(criarBotaoRelatorio("Relatório de Entradas - Suprimento (PDF)",
                e -> exportarPDF("EntradasSuprimento")));
        root.getChildren()
                .add(criarBotaoRelatorio("Relatório de Entradas - Geral (PDF)", e -> exportarPDF("EntradasGeral")));
        root.getChildren().add(criarBotaoRelatorio("Relatório de Saídas (PDF)", e -> exportarPDF("Saidas")));
        root.getChildren()
                .add(criarBotaoRelatorio("Relatório de Estoque Mínimo (PDF)", e -> exportarPDF("EstoqueBaixo")));
        root.getChildren()
                .add(criarBotaoRelatorio("Relatório de Ferramentas em Uso (PDF)", e -> exportarPDF("Ferramentas")));
        root.getChildren()
                .add(criarBotaoRelatorio("Relatório de Desperdícios (PDF)", e -> exportarPDF("Desperdicio")));

        root.getChildren().add(new Label("Exportação Excel (.xlsx)"));
        root.getChildren()
                .add(criarBotaoRelatorio("Exportar Estoque para Excel (.xlsx)", e -> exportarExcel("Estoque")));
        root.getChildren().add(criarBotaoRelatorio("Exportar Entradas - Empenho para Excel (.xlsx)",
                e -> exportarExcel("EntradasEmpenho")));
        root.getChildren().add(criarBotaoRelatorio("Exportar Entradas - Suprimento para Excel (.xlsx)",
                e -> exportarExcel("EntradasSuprimento")));
        root.getChildren().add(criarBotaoRelatorio("Exportar Entradas - Geral para Excel (.xlsx)",
                e -> exportarExcel("EntradasGeral")));
        root.getChildren().add(criarBotaoRelatorio("Exportar Saídas para Excel (.xlsx)", e -> exportarExcel("Saidas")));

        return root;
    }

    private Button criarBotaoRelatorio(String texto, javafx.event.EventHandler<javafx.event.ActionEvent> acao) {
        Button btn = new Button(texto);
        btn.setMaxWidth(350);
        btn.setOnAction(acao);
        return btn;
    }

    private void exportarPDF(String tipo) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Relatório PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("Relatorio_" + tipo + ".pdf");

        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                switch (tipo) {
                    case "Estoque":
                        ReportGenerators.gerarRelatorioEstoquePDF(file.getAbsolutePath());
                        break;
                    case "EntradasEmpenho":
                        ReportGenerators.gerarRelatorioEntradasPDF(file.getAbsolutePath(), "EMPENHO");
                        break;
                    case "EntradasSuprimento":
                        ReportGenerators.gerarRelatorioEntradasPDF(file.getAbsolutePath(), "SUPRIMENTO");
                        break;
                    case "EntradasGeral":
                        ReportGenerators.gerarRelatorioEntradasPDF(file.getAbsolutePath(), null);
                        break;
                    case "Saidas":
                        ReportGenerators.gerarRelatorioSaidasPDF(file.getAbsolutePath());
                        break;
                    case "EstoqueBaixo":
                        ReportGenerators.gerarRelatorioEstoqueBaixoPDF(file.getAbsolutePath());
                        break;
                    case "Ferramentas":
                        ReportGenerators.gerarRelatorioFerramentasEmUsoPDF(file.getAbsolutePath());
                        break;
                    case "Desperdicio":
                        ReportGenerators.gerarRelatorioDesperdicioPDF(file.getAbsolutePath());
                        break;
                }
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Relatório gerado com sucesso!");
                alert.show();
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao gerar relatório: " + ex.getMessage());
                alert.show();
                ex.printStackTrace();
            }
        }
    }

    private void exportarExcel(String tipo) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Planilha Excel");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
        fileChooser.setInitialFileName("Planilha_" + tipo + ".xlsx");

        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                switch (tipo) {
                    case "Estoque":
                        ReportGenerators.gerarRelatorioEstoqueExcel(file.getAbsolutePath());
                        break;
                    case "EntradasEmpenho":
                        ReportGenerators.gerarRelatorioEntradasExcel(file.getAbsolutePath(), "EMPENHO");
                        break;
                    case "EntradasSuprimento":
                        ReportGenerators.gerarRelatorioEntradasExcel(file.getAbsolutePath(), "SUPRIMENTO");
                        break;
                    case "EntradasGeral":
                        ReportGenerators.gerarRelatorioEntradasExcel(file.getAbsolutePath(), null);
                        break;
                    case "Saidas":
                        ReportGenerators.gerarRelatorioSaidasExcel(file.getAbsolutePath());
                        break;
                }
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Planilha Excel gerada com sucesso!");
                alert.show();
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao gerar planilha: " + ex.getMessage());
                alert.show();
                ex.printStackTrace();
            }
        }
    }
}
