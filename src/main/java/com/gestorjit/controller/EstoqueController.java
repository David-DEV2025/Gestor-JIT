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
import javafx.scene.layout.Priority;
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
        titulo.getStyleClass().add("page-title");
        // titulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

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
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Material, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCodigo.setStyle("-fx-alignment: CENTER;");

        TableColumn<Material, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colDesc.setStyle("-fx-alignment: CENTER;");

        TableColumn<Material, String> colUnid = new TableColumn<>("Unid.");
        colUnid.setCellValueFactory(new PropertyValueFactory<>("unidade"));
        colUnid.setStyle("-fx-alignment: CENTER;");

        // Coluna de Saldo em Unidades (não embalagens)
        TableColumn<Material, Integer> colFisico = new TableColumn<>("Saldo Unidades");
        colFisico.setCellValueFactory(cellData -> {
            Material m = cellData.getValue();
            int totalUnidades = m.calcularUnidadesTotais();
            return new javafx.beans.property.SimpleIntegerProperty(totalUnidades).asObject();
        });
        colFisico.setStyle("-fx-alignment: CENTER;");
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
                    if (item > 0) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Colunas de Saídas e Desperdícios
        TableColumn<Material, Integer> colSaidas = new TableColumn<>("Saídas");
        colSaidas.setCellValueFactory(cell -> {
            int idMat = cell.getValue().getId();
            int total = new com.gestorjit.dao.SaidaDAO().contarPorMaterial(idMat);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        colSaidas.setStyle("-fx-alignment: CENTER;");

        TableColumn<Material, Integer> colDesperdicios = new TableColumn<>("Desperdícios");
        colDesperdicios.setCellValueFactory(cell -> {
            int idMat = cell.getValue().getId();
            int total = new com.gestorjit.dao.SaidaDesperdicioDAO().contarPorMaterial(idMat);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        colDesperdicios.setStyle("-fx-alignment: CENTER;");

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
        colSuprimento.setStyle("-fx-alignment: CENTER;");

        TableColumn<Material, Integer> colMin = new TableColumn<>("Mínimo");
        colMin.setCellValueFactory(new PropertyValueFactory<>("estoqueMinimo"));
        colMin.setStyle("-fx-alignment: CENTER;");

        TableColumn<Material, Integer> colQtdEmb = new TableColumn<>("Qtd/Embalagem");
        colQtdEmb.setCellValueFactory(new PropertyValueFactory<>("quantidadePorEmbalagem"));
        colQtdEmb.setStyle("-fx-alignment: CENTER;");

        // Coluna de ação (Editar)
        TableColumn<Material, Void> colAcao = new TableColumn<>("Ações");
        colAcao.setStyle("-fx-alignment: CENTER;");
        colAcao.setCellFactory(param -> new TableCell<Material, Void>() {
            private final Button btnEditar = new Button("Editar");
            {
                btnEditar.setOnAction(event -> {
                    Material material = getTableView().getItems().get(getIndex());
                    mostrarDialogoEditarMaterial(material);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnEditar);
            }
        });

        @SuppressWarnings("unchecked")
        TableColumn<Material, ?>[] columns = new TableColumn[] { colCodigo, colDesc, colUnid, colFisico, colSaidas, colDesperdicios, colEmpenho,
                colSuprimento, colMin, colQtdEmb, colAcao };
        tabela.getColumns().addAll(columns);

        carregarDados();

        root.getChildren().addAll(titulo, toolbar, tabela);
        return root;
    }

    private void mostrarDialogoEditarMaterial(Material material) {
        Dialog<Material> dialog = new Dialog<>();
        dialog.setTitle("Editar Material");
        dialog.setHeaderText("Altere os dados do material");
        dialog.setResizable(true);

        ButtonType btnSalvarType = new ButtonType("Salvar Alterações", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvarType, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        content.setMinWidth(350);

        TextField txtCodigo = new TextField(material.getCodigo());
        txtCodigo.setPromptText("Código");
        TextField txtDesc = new TextField(material.getDescricao());
        txtDesc.setPromptText("Descrição");

        ComboBox<String> cmbUnidade = new ComboBox<>();
        cmbUnidade.setItems(FXCollections.observableArrayList("UN", "FARDO", "PACOTE", "CAIXA", "KG", "LITRO"));
        cmbUnidade.setPromptText("Selecione a unidade");
        cmbUnidade.setEditable(true);
        cmbUnidade.setValue(material.getUnidade());

        Label lblQtdEmb = new Label("Quantidade por Embalagem:");
        TextField txtQtdEmbalagem = new TextField(String.valueOf(material.getQuantidadePorEmbalagem()));
        txtQtdEmbalagem.setPromptText("Unidades por embalagem");

        boolean isEmbalagem = material.getUnidade() != null &&
                (material.getUnidade().equalsIgnoreCase("FARDO") || material.getUnidade().equalsIgnoreCase("PACOTE") || material.getUnidade().equalsIgnoreCase("CAIXA"));
        lblQtdEmb.setVisible(isEmbalagem);
        txtQtdEmbalagem.setVisible(isEmbalagem);
        lblQtdEmb.setManaged(isEmbalagem);
        txtQtdEmbalagem.setManaged(isEmbalagem);

        cmbUnidade.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean embalagem = newVal != null &&
                    (newVal.equalsIgnoreCase("FARDO") || newVal.equalsIgnoreCase("PACOTE") || newVal.equalsIgnoreCase("CAIXA"));
            lblQtdEmb.setVisible(embalagem);
            txtQtdEmbalagem.setVisible(embalagem);
            lblQtdEmb.setManaged(embalagem);
            txtQtdEmbalagem.setManaged(embalagem);
            if (!embalagem) {
                txtQtdEmbalagem.setText("1");
            }
        });

        TextField txtMin = new TextField(String.valueOf(material.getEstoqueMinimo()));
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

                    material.setCodigo(txtCodigo.getText());
                    material.setDescricao(txtDesc.getText());
                    material.setUnidade(unidade.toUpperCase());
                    material.setQuantidadePorEmbalagem(qtdEmb);
                    material.setEstoqueMinimo(min);
                    return material;
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Valores numéricos inválidos!");
                    alert.show();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(mat -> {
            try {
                materialDAO.atualizar(mat);
                carregarDados();
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Material atualizado com sucesso!");
                alert.show();
            } catch (SQLException | IllegalArgumentException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao atualizar: " + e.getMessage());
                alert.show();
            }
        });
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