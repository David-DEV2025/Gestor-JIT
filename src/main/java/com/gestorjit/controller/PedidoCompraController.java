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

    @SuppressWarnings("unchecked")
    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Gestão de Pedidos de Compra (Reposição de Estoque)");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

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

        TableColumn<PedidoCompra, String> colData = new TableColumn<>("Data Geração");
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataGeracao().toString()));

        TableColumn<PedidoCompra, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<PedidoCompra, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().isGeradoAutomaticamente() ? "Automático" : "Manual"));

        tabelaPedidos.getColumns().addAll(colId, colData, colStatus, colTipo);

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

        tabelaDetalles.getColumns().addAll(colCod, colMaterial, colQtdSugerida, colQtdFinal);

        atualizarTabelaPedidos();

        root.getChildren().addAll(lblTitulo, btnGerarAutomatico, new Label("Histórico de Pedidos"), tabelaPedidos,
                new Label("Itens do Pedido Selecionado"), tabelaDetalles);
        return root;
    }

    private void atualizarTabelaPedidos() {
        tabelaPedidos.setItems(FXCollections.observableArrayList(pedidoService.listarPedidos()));
    }

    private void atualizarDetalhes(int pedidoId) {
        tabelaDetalles.setItems(FXCollections.observableArrayList(pedidoService.listarItensPedido(pedidoId)));
    }
}
