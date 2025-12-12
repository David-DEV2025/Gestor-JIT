package com.gestorjit.controller;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Material;
import com.gestorjit.model.PedidoLiquidacao;
import com.gestorjit.service.AuthService;
import com.gestorjit.service.LiquidacaoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;

public class LiquidacaoController {

    private final LiquidacaoService liquidacaoService;
    private final MaterialDAO materialDAO;
    private TableView<PedidoLiquidacao> tabela;
    private Label lblSaldoEmpenho;
    private Label lblSaldoFisico;

    public LiquidacaoController() {
        this.liquidacaoService = new LiquidacaoService();
        this.materialDAO = new MaterialDAO();
    }

    @SuppressWarnings("unchecked")
    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Liquidação de Empenho (Pedido de Aquisição)");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // --- Formulário de Pedido ---
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        grid.setStyle("-fx-background-color: #f4f4f4; -fx-background-radius: 5;");

        ComboBox<Material> cmbMaterial = new ComboBox<>();
        cmbMaterial.setPrefWidth(300);
        cmbMaterial.setConverter(new StringConverter<Material>() {
            @Override
            public String toString(Material m) {
                return (m == null) ? null : m.getCodigo() + " - " + m.getDescricao();
            }

            @Override
            public Material fromString(String string) {
                return null;
            }
        });
        cmbMaterial.setItems(FXCollections.observableArrayList(materialDAO.listarTodos()));

        lblSaldoEmpenho = new Label("-");
        lblSaldoFisico = new Label("-");

        cmbMaterial.setOnAction(e -> {
            Material m = cmbMaterial.getValue();
            if (m != null) {
                lblSaldoEmpenho.setText(String.valueOf(m.getSaldoEmpenho()));
                lblSaldoFisico.setText(String.valueOf(m.getEstoqueFisicoTotal()));
                if (m.isSQEEsgotada()) {
                    lblSaldoEmpenho.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                } else {
                    lblSaldoEmpenho.setStyle("-fx-text-fill: black;");
                }
            }
        });

        TextField txtQtd = new TextField();
        txtQtd.setPromptText("Qtd a Liquidar");

        CheckBox chkEntradaImediata = new CheckBox("Dar entrada no Estoque Físico IMEDIATAMENTE?");
        chkEntradaImediata.setSelected(false);
        Label lblHint = new Label("(Marque se o material JÁ ESTÁ fisicamente no almoxarifado)");
        lblHint.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");

        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observações...");
        txtObs.setPrefRowCount(2);

        Button btnSalvar = new Button("Gerar Pedido de Liquidação");
        btnSalvar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");

        grid.addRow(0, new Label("Material:"), cmbMaterial);
        grid.addRow(1, new Label("Saldo Quota (SQE):"), lblSaldoEmpenho);
        grid.addRow(2, new Label("Estoque Físico:"), lblSaldoFisico);
        grid.addRow(3, new Label("Quantidade:"), txtQtd);
        grid.add(chkEntradaImediata, 1, 4);
        grid.add(lblHint, 1, 5);
        grid.addRow(6, new Label("Observação:"), txtObs);
        grid.add(btnSalvar, 1, 7);

        // --- Tabela de Pedidos Recentes ---
        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<PedidoLiquidacao, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataPedido().toString()));

        TableColumn<PedidoLiquidacao, String> colMaterial = new TableColumn<>("Material");
        colMaterial.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMaterialNome()));

        TableColumn<PedidoLiquidacao, Integer> colQtd = new TableColumn<>("Qtd");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));

        TableColumn<PedidoLiquidacao, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Estilizar status
        colStatus.setCellFactory(column -> new TableCell<PedidoLiquidacao, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("PENDENTE".equals(item)) {
                        setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                    } else if ("RECEBIDO".equals(item)) {
                        setStyle("-fx-text-fill: green;");
                    }
                }
            }
        });

        TableColumn<PedidoLiquidacao, Void> colAcao = new TableColumn<>("Ação");
        colAcao.setCellFactory(param -> new TableCell<PedidoLiquidacao, Void>() {
            private final Button btnReceber = new Button("Receber");
            {
                btnReceber.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 10px;");
                btnReceber.setOnAction(event -> {
                    PedidoLiquidacao p = getTableView().getItems().get(getIndex());
                    confirmarRecebimento(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    PedidoLiquidacao p = getTableView().getItems().get(getIndex());
                    if (p.isPendente()) {
                        setGraphic(btnReceber);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        tabela.getColumns().addAll(colData, colMaterial, colQtd, colStatus, colAcao);

        // Ação Salvar
        btnSalvar.setOnAction(e -> {
            try {
                if (cmbMaterial.getValue() == null)
                    throw new Exception("Selecione um material.");
                if (txtQtd.getText().isEmpty())
                    throw new Exception("Informe a quantidade.");

                PedidoLiquidacao p = new PedidoLiquidacao();
                p.setMaterialId(cmbMaterial.getValue().getId());
                p.setQuantidade(Integer.parseInt(txtQtd.getText()));
                p.setEntradaFisicaImediata(chkEntradaImediata.isSelected());
                p.setObservacao(txtObs.getText());
                if (AuthService.getUsuarioLogado() != null) {
                    p.setUsuarioId(AuthService.getUsuarioLogado().getId());
                } else {
                    p.setUsuarioId(1);
                }

                liquidacaoService.registrarPedido(p);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pedido de Liquidação gerado com sucesso!");
                alert.show();

                // Limpar campos
                txtQtd.clear();
                txtObs.clear();
                cmbMaterial.getSelectionModel().clearSelection();
                lblSaldoEmpenho.setText("-");
                lblSaldoFisico.setText("-");

                atualizarTabela();

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Quantidade inválida.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        atualizarTabela();

        root.getChildren().addAll(lblTitulo, grid, new Label("Pedidos Recentes:"), tabela);
        return root;
    }

    private void confirmarRecebimento(PedidoLiquidacao p) {
        try {
            liquidacaoService.confirmarRecebimento(p);
            new Alert(Alert.AlertType.INFORMATION, "Recebimento confirmado! Estoque físico atualizado.").show();
            atualizarTabela();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erro: " + e.getMessage()).show();
        }
    }

    private void atualizarTabela() {
        List<PedidoLiquidacao> lista = liquidacaoService.listarTodos();
        tabela.setItems(FXCollections.observableArrayList(lista));
    }
}
