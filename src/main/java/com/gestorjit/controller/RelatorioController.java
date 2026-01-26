package com.gestorjit.controller;

import com.gestorjit.util.ReportGenerators;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;

public class RelatorioController {

    public Node getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Central de Relatórios");
        lblTitulo.getStyleClass().add("page-title");
        root.getChildren().add(lblTitulo);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(10));
        
        // Estilo comum para caixas
        String boxStyle = "-fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 15; -fx-background-color: #fcfcfc;";
        String labelStyle = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333; -fx-padding: 0 0 10 0;";

        // Grupo 1: Estoque e Materiais
        VBox groupEstoque = new VBox(10);
        groupEstoque.setStyle(boxStyle);
        Label lbl1 = new Label("📦 Estoque e Materiais"); lbl1.setStyle(labelStyle);
        groupEstoque.getChildren().add(lbl1);
        adicionarLinhaRelatorio(groupEstoque, "Estoque Atualizado", e -> exportarPDF("Estoque"), e -> exportarExcel("Estoque"));
        adicionarLinhaRelatorio(groupEstoque, "Estoque Mínimo", e -> exportarPDF("EstoqueBaixo"), e -> exportarExcel("EstoqueBaixo"));
        adicionarLinhaRelatorio(groupEstoque, "Pedido Compra (Estoque Mín)", e -> exportarPDF("PedidoCompraEstoqueMinimo"), e -> exportarExcel("PedidoCompraEstoqueMinimo"));
        
        // Grupo 2: Movimentações
        VBox groupMov = new VBox(10);
        groupMov.setStyle(boxStyle);
        Label lbl2 = new Label("🔄 Entradas e Saídas"); lbl2.setStyle(labelStyle);
        groupMov.getChildren().add(lbl2);
        adicionarLinhaRelatorio(groupMov, "Entradas - Empenho", e -> exportarPDF("EntradasEmpenho"), e -> exportarExcel("EntradasEmpenho"));
        adicionarLinhaRelatorio(groupMov, "Entradas - Suprimento", e -> exportarPDF("EntradasSuprimento"), e -> exportarExcel("EntradasSuprimento"));
        adicionarLinhaRelatorio(groupMov, "Entradas - Geral", e -> exportarPDF("EntradasGeral"), e -> exportarExcel("EntradasGeral"));
        adicionarLinhaRelatorio(groupMov, "Saídas (Requisições)", e -> exportarPDF("Saidas"), e -> exportarExcel("Saidas"));

        // Grupo 3: Ferramentas e Patrimônio
        VBox groupFerr = new VBox(10);
        groupFerr.setStyle(boxStyle);
        Label lbl3 = new Label("🛠️ Ferramentas e Patrimônio"); lbl3.setStyle(labelStyle);
        groupFerr.getChildren().add(lbl3);
        adicionarLinhaRelatorio(groupFerr, "Ferramentas em Uso", e -> exportarPDF("Ferramentas"), e -> exportarExcel("Ferramentas"));
        adicionarLinhaRelatorio(groupFerr, "Desperdícios / Baixas", e -> exportarPDF("Desperdicio"), e -> exportarExcel("Desperdicio"));

        // Grupo 4: Cadastros
        VBox groupCad = new VBox(10);
        groupCad.setStyle(boxStyle);
        Label lbl4 = new Label("👥 Cadastros (Pessoas/Empresas)"); lbl4.setStyle(labelStyle);
        groupCad.getChildren().add(lbl4);
        adicionarLinhaRelatorio(groupCad, "Empresas", e -> exportarPDF("Empresas"), e -> exportarExcel("Empresas"));
        adicionarLinhaRelatorio(groupCad, "Funcionários Ativos", e -> exportarPDF("FuncionariosAtivos"), e -> exportarExcel("FuncionariosAtivos"));
        adicionarLinhaRelatorio(groupCad, "Funcionários Inativos", e -> exportarPDF("FuncionariosInativos"), e -> exportarExcel("FuncionariosInativos"));
        adicionarLinhaRelatorio(groupCad, "Func. Ativos Terceirizados", e -> exportarPDF("FuncionariosAtivosTerceirizados"), e -> exportarExcel("FuncionariosAtivosTerceirizados"));
        adicionarLinhaRelatorio(groupCad, "Func. Ativos Servidores", e -> exportarPDF("FuncionariosAtivosServidores"), e -> exportarExcel("FuncionariosAtivosServidores"));

        grid.add(groupEstoque, 0, 0);
        grid.add(groupMov, 1, 0);
        grid.add(groupFerr, 0, 1);
        grid.add(groupCad, 1, 1);
        
        // Ajustar redimensionamento
        javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
        cc.setPercentWidth(50);
        grid.getColumnConstraints().addAll(cc, cc);
        
        root.getChildren().add(grid);
        return root;
    }

    private void adicionarLinhaRelatorio(VBox root, String nomeRelatorio, 
                                         javafx.event.EventHandler<javafx.event.ActionEvent> acaoPDF,
                                         javafx.event.EventHandler<javafx.event.ActionEvent> acaoExcel) {
        javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(15);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        Label lbl = new Label(nomeRelatorio);
        lbl.setPrefWidth(250);
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Button btnPDF = new Button("📄 PDF");
        btnPDF.setOnAction(acaoPDF);
        btnPDF.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button btnExcel = new Button("📊 Excel");
        btnExcel.setOnAction(acaoExcel);
        btnExcel.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        
        row.getChildren().addAll(lbl, btnPDF, btnExcel);
        root.getChildren().add(row);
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
                        ReportGenerators.gerarRelatorioEstoqueMinimoPDF(file.getAbsolutePath());
                        break;
                    case "Ferramentas":
                        ReportGenerators.gerarRelatorioFerramentasEmUsoPDF(file.getAbsolutePath());
                        break;
                    case "Desperdicio":
                        ReportGenerators.gerarRelatorioDesperdicioPDF(file.getAbsolutePath());
                        break;
                    case "Empresas":
                        ReportGenerators.gerarRelatorioEmpresasPDF(file.getAbsolutePath(), "Todos");
                        break;
                    case "FuncionariosAtivos":
                        ReportGenerators.gerarRelatorioFuncionariosAtivos(file.getAbsolutePath());
                        break;
                    case "FuncionariosInativos":
                        ReportGenerators.gerarRelatorioFuncionariosInativos(file.getAbsolutePath());
                        break;
                    case "FuncionariosAtivosTerceirizados":
                        ReportGenerators.gerarRelatorioFuncionariosAtivosTerceirizados(file.getAbsolutePath());
                        break;
                    case "FuncionariosAtivosServidores":
                        ReportGenerators.gerarRelatorioFuncionariosAtivosServidores(file.getAbsolutePath());
                        break;
                    case "PedidoCompraEstoqueMinimo":
                        ReportGenerators.gerarRelatorioPedidoCompraEstoqueMinimo(file.getAbsolutePath());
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
                    case "EstoqueBaixo":
                        ReportGenerators.gerarRelatorioEstoqueMinimoExcel(file.getAbsolutePath());
                        break;
                    case "Ferramentas":
                        ReportGenerators.gerarRelatorioFerramentasExcel(file.getAbsolutePath());
                        break;
                    case "Desperdicio":
                        ReportGenerators.gerarRelatorioDesperdicioExcel(file.getAbsolutePath());
                        break;
                    case "Empresas":
                        ReportGenerators.gerarRelatorioEmpresasExcel(file.getAbsolutePath(), "Todos");
                        break;
                    case "FuncionariosAtivos":
                        ReportGenerators.gerarRelatorioFuncionariosAtivosExcel(file.getAbsolutePath());
                        break;
                    case "FuncionariosInativos":
                        ReportGenerators.gerarRelatorioFuncionariosInativosExcel(file.getAbsolutePath());
                        break;
                    case "FuncionariosAtivosTerceirizados":
                        ReportGenerators.gerarRelatorioFuncionariosAtivosTerceirizadosExcel(file.getAbsolutePath());
                        break;
                    case "FuncionariosAtivosServidores":
                        ReportGenerators.gerarRelatorioFuncionariosAtivosServidoresExcel(file.getAbsolutePath());
                        break;
                    case "PedidoCompraEstoqueMinimo":
                        ReportGenerators.gerarRelatorioPedidoCompraEstoqueMinimoExcel(file.getAbsolutePath());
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