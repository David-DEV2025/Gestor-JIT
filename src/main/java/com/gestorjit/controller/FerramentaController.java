package com.gestorjit.controller;

import com.gestorjit.dao.FuncionarioDAO;
import com.gestorjit.model.Ferramenta;
import com.gestorjit.model.Funcionario;
import com.gestorjit.model.RequisicaoFerramenta;
import com.gestorjit.service.FerramentaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class FerramentaController {

    private final FerramentaService ferramentaService;
    private final FuncionarioDAO funcionarioDAO;
    private TableView<RequisicaoFerramenta> tabelaEmprestimos;
    private TableView<Ferramenta> tabelaFerramentas;

    public FerramentaController() {
        this.ferramentaService = new FerramentaService();
        this.funcionarioDAO = new FuncionarioDAO();
    }

    public Node getView() {
        TabPane tabPane = new TabPane();

        tabPane.getTabs().add(new Tab("Empréstimo / Devolução", criarAbaEmprestimo()));
        tabPane.getTabs().add(new Tab("Cadastro de Ferramentas", criarAbaCadastro()));

        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabPane;
    }

    @SuppressWarnings("unchecked")
    private Node criarAbaEmprestimo() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Controle de Empréstimos (Bens e Ferramentas)");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        // Campos
        ComboBox<Ferramenta> cmbFerramenta = new ComboBox<>();
        cmbFerramenta.setPrefWidth(300);
        cmbFerramenta.setConverter(new StringConverter<Ferramenta>() {
            @Override
            public String toString(Ferramenta f) {
                return (f == null) ? null : f.getDescricao() + " (" + f.getQuantidadeDisponivel() + " disp.)";
            }

            @Override
            public Ferramenta fromString(String string) {
                return null;
            }
        });
        cmbFerramenta.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas()));

        ComboBox<Funcionario> cmbFuncionario = new ComboBox<>();
        cmbFuncionario.setPrefWidth(300);
        cmbFuncionario.setConverter(new StringConverter<Funcionario>() {
            @Override
            public String toString(Funcionario f) {
                return (f == null) ? null : f.getNome() + (f.isTerceirizado() ? " (Terceirizado)" : "");
            }

            @Override
            public Funcionario fromString(String string) {
                return null;
            }
        });
        cmbFuncionario.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));

        CheckBox chkTermo = new CheckBox("Termo de Responsabilidade ACEITO e ASSINADO");
        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observações...");
        txtObs.setPrefRowCount(2);

        Button btnEmprestar = new Button("Registrar Saída");
        btnEmprestar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");

        grid.addRow(0, new Label("Ferramenta:"), cmbFerramenta);
        grid.addRow(1, new Label("Funcionário:"), cmbFuncionario);
        grid.add(chkTermo, 1, 2);
        grid.addRow(3, new Label("Observações:"), txtObs);
        grid.add(btnEmprestar, 1, 4);

        // Tabela de Empréstimos Ativos
        tabelaEmprestimos = new TableView<>();
        tabelaEmprestimos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabelaEmprestimos, Priority.ALWAYS);

        TableColumn<RequisicaoFerramenta, String> colData = new TableColumn<>("Data Retirada");
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataRetirada().toString()));

        TableColumn<RequisicaoFerramenta, String> colFerramenta = new TableColumn<>("Ferramenta");
        colFerramenta.setCellValueFactory(new PropertyValueFactory<>("ferramentaNome"));

        TableColumn<RequisicaoFerramenta, String> colFunc = new TableColumn<>("Funcionário");
        colFunc.setCellValueFactory(new PropertyValueFactory<>("funcionarioNome"));

        TableColumn<RequisicaoFerramenta, Void> colAcao = new TableColumn<>("Devolução");
        colAcao.setCellFactory(param -> new TableCell<RequisicaoFerramenta, Void>() {
            private final Button btnDevolver = new Button("Devolver");
            {
                btnDevolver.setOnAction(event -> {
                    RequisicaoFerramenta req = getTableView().getItems().get(getIndex());
                    TextInputDialog dialog = new TextInputDialog();
                    dialog.setTitle("Confirmar Devolução");
                    dialog.setHeaderText("Devolução de: " + req.getFerramentaNome());
                    dialog.setContentText("Observação (opcional):");

                    dialog.showAndWait().ifPresent(obs -> {
                        try {
                            ferramentaService.registrarDevolucao(req.getId(), obs);
                            atualizarTabelas();
                            new Alert(Alert.AlertType.INFORMATION, "Devolução registrada!").show();
                        } catch (Exception e) {
                            new Alert(Alert.AlertType.ERROR, "Erro: " + e.getMessage()).show();
                        }
                    });
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnDevolver);
            }
        });

        tabelaEmprestimos.getColumns().addAll(colData, colFerramenta, colFunc, colAcao);

        btnEmprestar.setOnAction(e -> {
            try {
                if (cmbFerramenta.getValue() == null)
                    throw new Exception("Selecione a ferramenta.");
                if (cmbFuncionario.getValue() == null)
                    throw new Exception("Selecione o funcionário.");
                if (!chkTermo.isSelected())
                    throw new Exception("O termo deve ser aceito.");

                RequisicaoFerramenta req = new RequisicaoFerramenta();
                req.setFerramentaId(cmbFerramenta.getValue().getId());
                req.setFuncionarioId(cmbFuncionario.getValue().getId());
                req.setDataRetirada(LocalDate.now());
                req.setTermoAceito(true);
                req.setObservacao(txtObs.getText());
                req.setStatus("EM_USO");

                ferramentaService.registrarSaida(req);
                new Alert(Alert.AlertType.INFORMATION, "Empréstimo registrado com sucesso!").show();

                chkTermo.setSelected(false);
                txtObs.clear();
                atualizarTabelas();
                cmbFerramenta.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas())); // Recarregar
                                                                                                                  // disponiveis

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        atualizarTabelas();
        root.getChildren().addAll(lblTitulo, grid, new Label("Empréstimos Ativos:"), tabelaEmprestimos);
        return root;
    }

    private Node criarAbaCadastro() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        TextField txtCodigo = new TextField();
        TextField txtDescricao = new TextField();
        CheckBox chkBemPatrimonial = new CheckBox("É Bem Patrimonial?");
        TextField txtBP = new TextField();
        txtBP.setPromptText("Número do BP");
        txtBP.setDisable(true);
        TextField txtQtd = new TextField();
        txtQtd.setPromptText("Quantidade Total");

        chkBemPatrimonial.selectedProperty().addListener((obs, oldVal, newVal) -> {
            txtBP.setDisable(!newVal);
            if (newVal) {
                txtQtd.setText("1");
                txtQtd.setDisable(true); // BPs são únicos normalmente, mas vou deixar 1 fixo por segurança
            } else {
                txtQtd.setDisable(false);
            }
        });

        Button btnSalvar = new Button("Cadastrar Ferramenta");
        btnSalvar.setOnAction(e -> {
            try {
                Ferramenta f = new Ferramenta();
                f.setCodigo(txtCodigo.getText());
                f.setDescricao(txtDescricao.getText());
                f.setBemPatrimonial(chkBemPatrimonial.isSelected());
                f.setNumeroBP(txtBP.getText());
                f.setQuantidadeTotal(Integer.parseInt(txtQtd.getText()));
                f.setStatus("DISPONIVEL");

                ferramentaService.cadastrarFerramenta(f);
                new Alert(Alert.AlertType.INFORMATION, "Ferramenta cadastrada!").show();

                txtCodigo.clear();
                txtDescricao.clear();
                txtBP.clear();
                txtQtd.clear();
                atualizarTabelas();

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        grid.addRow(0, new Label("Código:"), txtCodigo);
        grid.addRow(1, new Label("Descrição:"), txtDescricao);
        grid.add(chkBemPatrimonial, 1, 2);
        grid.addRow(3, new Label("Nº Patrimônio:"), txtBP);
        grid.addRow(4, new Label("Quantidade:"), txtQtd);
        grid.add(btnSalvar, 1, 5);

        // Tabela Simples de Ferramentas
        tabelaFerramentas = new TableView<>();
        tabelaFerramentas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabelaFerramentas, Priority.ALWAYS);

        tabelaFerramentas.getColumns().add(criarColuna("Código", "codigo"));
        tabelaFerramentas.getColumns().add(criarColuna("Descrição", "descricao"));
        tabelaFerramentas.getColumns().add(criarColuna("BP", "numeroBP"));
        tabelaFerramentas.getColumns().add(criarColuna("Total", "quantidadeTotal"));
        tabelaFerramentas.getColumns().add(criarColuna("Disponível", "quantidadeDisponivel"));

        root.getChildren().addAll(new Label("Nova Ferramenta"), grid, new Label("Ferramentas Cadastradas"),
                tabelaFerramentas);
        return root;
    }

    private <T> TableColumn<T, String> criarColuna(String titulo, String propriedade) {
        TableColumn<T, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propriedade));
        return col;
    }

    private void atualizarTabelas() {
        if (tabelaEmprestimos != null)
            tabelaEmprestimos.setItems(FXCollections.observableArrayList(ferramentaService.listarEmprestimosAtivos()));
        if (tabelaFerramentas != null)
            tabelaFerramentas.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas()));
    }
}
