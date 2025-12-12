package com.gestorjit.controller;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Material;
import com.gestorjit.service.EstoqueService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class EstoqueController {

    private TableView<Material> tabela;
    private MaterialDAO materialDAO;
    private EstoqueService estoqueService; // Injetar se precisar de lógica complexa, ou usar DAO direto para read-only

    public EstoqueController() {
        this.materialDAO = new MaterialDAO();
        this.estoqueService = new EstoqueService();
    }

    public Node getView() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label titulo = new Label("Gestão de Estoque e Materiais");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Toolbar
        HBox toolbar = new HBox(10);
        Button btnNovo = new Button("Novo Material");
        Button btnAtualizar = new Button("Atualizar Lista");
        TextField txtBusca = new TextField();
        txtBusca.setPromptText("Buscar por código ou descrição...");

        btnNovo.setOnAction(e -> mostrarDialogoNovoMaterial());
        btnAtualizar.setOnAction(e -> carregarDados());

        txtBusca.textProperty().addListener((obs, oldVal, newVal) -> {
            // Filtrar
            if (newVal == null || newVal.isEmpty()) {
                carregarDados();
            } else {
                tabela.setItems(FXCollections.observableArrayList(materialDAO.buscar(newVal)));
            }
        });

        toolbar.getChildren().addAll(btnNovo, btnAtualizar, new Label("Buscar:"), txtBusca);

        // Tabela
        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Material, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));

        TableColumn<Material, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        TableColumn<Material, String> colUnid = new TableColumn<>("Unid.");
        colUnid.setCellValueFactory(new PropertyValueFactory<>("unidade"));

        // Coluna de Saldo em Unidades (não embalagens)
        TableColumn<Material, Integer> colFisico = new TableColumn<>("Saldo Unidades");
        colFisico.setCellValueFactory(cellData -> {
            Material m = cellData.getValue();
            int totalUnidades = m.calcularUnidadesTotais();
            return new javafx.beans.property.SimpleIntegerProperty(totalUnidades).asObject();
        });
        // Estilização condicional (ponto de pedido)
        colFisico.setCellFactory(column -> new TableCell<Material, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    Material m = getTableView().getItems().get(getIndex());
                    // Comparar unidades com estoque mínimo * qtd por embalagem
                    int minimoUnidades = m.getEstoqueMinimo() * m.getQuantidadePorEmbalagem();
                    if (m != null && item <= minimoUnidades) {
                        setStyle("-fx-background-color: #ffcccc; -fx-text-fill: red; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        // Coluna de Quota de Empenho (SQE) com indicador visual
        TableColumn<Material, Integer> colEmpenho = new TableColumn<>("Quota Empenho (SQE)");
        colEmpenho.setCellValueFactory(new PropertyValueFactory<>("saldoEmpenho"));
        colEmpenho.setCellFactory(column -> new TableCell<Material, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item <= 0) {
                        setStyle("-fx-background-color: #ffe6cc; -fx-text-fill: #cc6600; -fx-font-weight: bold;");
                        setText(item + " (ESGOTADA)");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        TableColumn<Material, Integer> colSuprimento = new TableColumn<>("Entrada Suprimento (Hist)");
        colSuprimento.setCellValueFactory(new PropertyValueFactory<>("saldoSuprimento"));

        TableColumn<Material, Integer> colMin = new TableColumn<>("Mínimo");
        colMin.setCellValueFactory(new PropertyValueFactory<>("estoqueMinimo"));

        TableColumn<Material, Integer> colQtdEmb = new TableColumn<>("Qtd/Embalagem");
        colQtdEmb.setCellValueFactory(new PropertyValueFactory<>("quantidadePorEmbalagem"));

        @SuppressWarnings("unchecked")
        TableColumn<Material, ?>[] columns = new TableColumn[] { colCodigo, colDesc, colUnid, colFisico, colEmpenho,
                colSuprimento, colMin, colQtdEmb };
        tabela.getColumns().addAll(columns);

        carregarDados();

        root.getChildren().addAll(titulo, toolbar, tabela);
        return root;
    }

    private void carregarDados() {
        List<Material> lista = materialDAO.listarTodos();
        tabela.setItems(FXCollections.observableArrayList(lista));
    }

    private void mostrarDialogoNovoMaterial() {
        Dialog<Material> dialog = new Dialog<>();
        dialog.setTitle("Cadastrar Novo Material");
        dialog.setHeaderText("Insira os dados do novo material");
        dialog.setResizable(true);

        ButtonType btnSalvarType = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvarType, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        content.setMinWidth(350);

        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("Código");
        TextField txtDesc = new TextField();
        txtDesc.setPromptText("Descrição");

        // ComboBox para tipo de unidade
        ComboBox<String> cmbUnidade = new ComboBox<>();
        cmbUnidade.setItems(FXCollections.observableArrayList("UN", "FARDO", "PACOTE", "CAIXA", "KG", "LITRO"));
        cmbUnidade.setPromptText("Selecione a unidade");
        cmbUnidade.setEditable(true); // Permite tipos personalizados

        // Campo para quantidade por embalagem (visível apenas para FARDO, PACOTE,
        // CAIXA)
        Label lblQtdEmb = new Label("Quantidade por Embalagem:");
        TextField txtQtdEmbalagem = new TextField();
        txtQtdEmbalagem.setPromptText("Unidades por embalagem");
        txtQtdEmbalagem.setText("1");

        // Mostrar/ocultar campo de qtd por embalagem baseado na unidade selecionada
        lblQtdEmb.setVisible(false);
        txtQtdEmbalagem.setVisible(false);
        lblQtdEmb.setManaged(false);
        txtQtdEmbalagem.setManaged(false);

        cmbUnidade.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isEmbalagem = newVal != null &&
                    (newVal.equalsIgnoreCase("FARDO") || newVal.equalsIgnoreCase("PACOTE")
                            || newVal.equalsIgnoreCase("CAIXA"));
            lblQtdEmb.setVisible(isEmbalagem);
            txtQtdEmbalagem.setVisible(isEmbalagem);
            lblQtdEmb.setManaged(isEmbalagem);
            txtQtdEmbalagem.setManaged(isEmbalagem);
            if (!isEmbalagem) {
                txtQtdEmbalagem.setText("1");
            }
        });

        TextField txtMin = new TextField();
        txtMin.setPromptText("Estoque Mínimo");

        content.getChildren().addAll(new Label("Código:"), txtCodigo, new Label("Descrição:"), txtDesc,
                new Label("Unidade:"), cmbUnidade, lblQtdEmb, txtQtdEmbalagem, new Label("Estoque Mínimo:"), txtMin);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setMinWidth(400);
        dialog.getDialogPane().setMinHeight(450);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSalvarType) {
                try {
                    String unidade = cmbUnidade.getValue();
                    if (unidade == null || unidade.trim().isEmpty()) {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Selecione ou informe uma unidade!");
                        alert.show();
                        return null;
                    }
                    int min = txtMin.getText().isEmpty() ? 0 : Integer.parseInt(txtMin.getText());
                    int qtdEmb = txtQtdEmbalagem.getText().isEmpty() ? 1 : Integer.parseInt(txtQtdEmbalagem.getText());
                    if (qtdEmb < 1)
                        qtdEmb = 1;

                    Material m = new Material(txtCodigo.getText(), txtDesc.getText(), unidade.toUpperCase(), min);
                    m.setQuantidadePorEmbalagem(qtdEmb);
                    return m;
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Valores numéricos inválidos!");
                    alert.show();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(material -> {
            try {
                estoqueService.cadastrarMaterial(material);
                carregarDados();
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Material cadastrado com sucesso!");
                alert.show();
            } catch (SQLException | IllegalArgumentException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao cadastrar: " + e.getMessage());
                alert.show();
            }
        });
    }
}
