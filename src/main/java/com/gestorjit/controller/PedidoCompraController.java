package com.gestorjit.controller;

import com.gestorjit.model.ItemPedidoCompra;
import com.gestorjit.model.PedidoCompra;
import com.gestorjit.service.PedidoCompraService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PedidoCompraController {

    private final PedidoCompraService pedidoService;
    private TableView<PedidoCompra> tabelaPedidos;
    private TableView<ItemPedidoCompra> tabelaDetalles;

    public PedidoCompraController() {
        this.pedidoService = new PedidoCompraService();
    }

    public Node getView() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(new Tab("Materiais", criarAbaMateriais()));
        tabs.getTabs().add(new Tab("Ferramentas", criarAbaFerramentas()));
        return tabs;
    }

    private Node criarAbaMateriais() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Gestão de Pedidos de Compra (Reposição de Estoque)");
        lblTitulo.getStyleClass().add("page-title");
        // lblTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        // Botões de Ação
        Button btnGerarAutomatico = new Button("Gerar Pedido Automático (Estoque Mínimo)");
        btnGerarAutomatico.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");

        btnGerarAutomatico.setOnAction(e -> {
            try {
                int id = pedidoService.gerarPedidoAutomatico();
                if (id == -1) {
                    new Alert(Alert.AlertType.INFORMATION, "Nenhum material está abaixo do estoque mínimo.").show();
                } else {
                    new Alert(Alert.AlertType.INFORMATION, "Pedido Automático #" + id + " gerado com sucesso!").show();
                    atualizarTabelaPedidos();
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        // Tabela de Pedidos
        tabelaPedidos = new TableView<>();
        tabelaPedidos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaPedidos.setPrefHeight(200);

        TableColumn<PedidoCompra, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<PedidoCompra, Integer> colNum = new TableColumn<>("Nº Pedido");
        colNum.setCellValueFactory(new PropertyValueFactory<>("numeroPedido"));

        TableColumn<PedidoCompra, String> colData = new TableColumn<>("Data Geração");
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataGeracao().toString()));

        TableColumn<PedidoCompra, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<PedidoCompra, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().isGeradoAutomaticamente() ? "Automático" : "Manual"));

        tabelaPedidos.getColumns().addAll(java.util.Arrays.asList(colId, colNum, colData, colStatus, colTipo));

        // Ao selecionar um pedido, mostrar itens
        tabelaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                atualizarDetalhes(newVal.getId());
            } else {
                tabelaDetalles.getItems().clear();
            }
        });

        // Tabela de Detalhes (Itens)
        tabelaDetalles = new TableView<>();
        tabelaDetalles.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabelaDetalles, Priority.ALWAYS);

        TableColumn<ItemPedidoCompra, String> colMaterial = new TableColumn<>("Material");
        colMaterial.setCellValueFactory(new PropertyValueFactory<>("materialNome"));

        TableColumn<ItemPedidoCompra, String> colCod = new TableColumn<>("Código");
        colCod.setCellValueFactory(new PropertyValueFactory<>("materialCodigo"));

        TableColumn<ItemPedidoCompra, Integer> colQtdSugerida = new TableColumn<>("Qtd Sugerida");
        colQtdSugerida.setCellValueFactory(new PropertyValueFactory<>("quantidadeSugerida"));

        TableColumn<ItemPedidoCompra, Integer> colQtdFinal = new TableColumn<>("Qtd Final");
        colQtdFinal.setCellValueFactory(new PropertyValueFactory<>("quantidadeFinal"));

        tabelaDetalles.getColumns().addAll(java.util.Arrays.asList(colCod, colMaterial, colQtdSugerida, colQtdFinal));

        atualizarTabelaPedidos();

        Button btnImprimir = new Button("Imprimir Pedido Selecionado");
        btnImprimir.setOnAction(e -> {
            PedidoCompra p = tabelaPedidos.getSelectionModel().getSelectedItem();
            if (p != null) {
                try {
                    String base = System.getenv("LOCALAPPDATA"); if (base == null || base.isEmpty()) base = System.getProperty("user.home");
                    String caminho = base + "\\GestorJIT\\logs\\pedido_compra_" + p.getNumeroPedido() + ".pdf";
                    com.gestorjit.util.ReportGenerators.gerarImpressaoPedidoCompraPDF(caminho, p, pedidoService.listarItensPedido(p.getId()));
                    new Alert(Alert.AlertType.INFORMATION, "Impressão gerada em: " + caminho).show();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
                }
            } else {
                new Alert(Alert.AlertType.WARNING, "Selecione um pedido para imprimir.").show();
            }
        });
        root.getChildren().addAll(lblTitulo, btnGerarAutomatico, btnImprimir, new Label("Histórico de Pedidos"), tabelaPedidos,
                new Label("Itens do Pedido Selecionado"), tabelaDetalles);
        return root;
    }

    private Node criarAbaFerramentas() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        Label lbl = new Label("Ferramentas com necessidade de reposição (disponível = 0)");
        lbl.getStyleClass().add("page-title");
        // lbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        TableView<com.gestorjit.model.Ferramenta> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<com.gestorjit.model.Ferramenta, String> c1 = new TableColumn<>("Código");
        c1.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        TableColumn<com.gestorjit.model.Ferramenta, String> c2 = new TableColumn<>("Descrição");
        c2.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        TableColumn<com.gestorjit.model.Ferramenta, Integer> c3 = new TableColumn<>("Total");
        c3.setCellValueFactory(new PropertyValueFactory<>("quantidadeTotal"));
        TableColumn<com.gestorjit.model.Ferramenta, Integer> c4 = new TableColumn<>("Disponível");
        c4.setCellValueFactory(new PropertyValueFactory<>("quantidadeDisponivel"));
        table.getColumns().addAll(java.util.Arrays.asList(c1, c2, c3, c4));
        java.util.List<com.gestorjit.model.Ferramenta> todas = new com.gestorjit.dao.FerramentaDAO().listarTodas();
        table.setItems(FXCollections.observableArrayList(todas.stream().filter(f -> f.getQuantidadeDisponivel() <= 0).toList()));
        Button btnExportar = new Button("Exportar sugestão (PDF)");
        btnExportar.setOnAction(e -> {
            try {
                String base = System.getenv("LOCALAPPDATA"); if (base == null || base.isEmpty()) base = System.getProperty("user.home");
                String caminho = base + "\\GestorJIT\\logs\\sugestao_compra_ferramentas_" + System.currentTimeMillis() + ".pdf";
                com.lowagie.text.Document doc = new com.lowagie.text.Document();
                com.lowagie.text.pdf.PdfWriter.getInstance(doc, new java.io.FileOutputStream(caminho));
                doc.open();
                com.lowagie.text.Image img = null;
                try {
                    byte[] bytes = this.getClass().getResourceAsStream("/images/logo.JIT.png").readAllBytes();
                    img = com.lowagie.text.Image.getInstance(bytes);
                    img.scaleToFit(100, 100);
                    img.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                    doc.add(img);
                } catch (Exception ignored) {}
                com.lowagie.text.Paragraph p = new com.lowagie.text.Paragraph("Sugestão de Compra — Ferramentas");
                p.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                doc.add(p);
                doc.add(new com.lowagie.text.Paragraph(" "));
                com.lowagie.text.pdf.PdfPTable t = new com.lowagie.text.pdf.PdfPTable(3);
                t.setWidthPercentage(100);
                t.addCell("Código"); t.addCell("Descrição"); t.addCell("Total");
                for (com.gestorjit.model.Ferramenta f : table.getItems()) {
                    t.addCell(f.getCodigo()); t.addCell(f.getDescricao()); t.addCell(String.valueOf(f.getQuantidadeTotal()));
                }
                doc.add(t); doc.close();
                new Alert(Alert.AlertType.INFORMATION, "PDF gerado em: " + caminho).show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });
        root.getChildren().addAll(lbl, table, btnExportar);
        return root;
    }

    private void atualizarTabelaPedidos() {
        tabelaPedidos.setItems(FXCollections.observableArrayList(pedidoService.listarPedidos()));
    }

    private void atualizarDetalhes(int pedidoId) {
        tabelaDetalles.setItems(FXCollections.observableArrayList(pedidoService.listarItensPedido(pedidoId)));
    }
}
