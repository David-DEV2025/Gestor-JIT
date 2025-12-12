package com.gestorjit.controller;

import com.gestorjit.dao.EmpresaDAO;
import com.gestorjit.dao.FuncionarioDAO;
import com.gestorjit.model.Empresa;
import com.gestorjit.model.Funcionario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class CadastroPessoasController {

    private final FuncionarioDAO funcionarioDAO;
    private final EmpresaDAO empresaDAO;

    private TableView<Funcionario> tbFuncionarios;
    private TableView<Empresa> tbEmpresas;

    public CadastroPessoasController() {
        this.funcionarioDAO = new FuncionarioDAO();
        this.empresaDAO = new EmpresaDAO();
    }

    public Node getView() {
        TabPane tabPane = new TabPane();
        tabPane.getTabs().add(new Tab("Funcionários", criarAbaFuncionarios()));
        tabPane.getTabs().add(new Tab("Empresas (Terceiros)", criarAbaEmpresas()));
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabPane;
    }

    @SuppressWarnings("unchecked")
    private Node criarAbaFuncionarios() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lbl = new Label("Cadastro de Funcionários (Internos e Terceirizados)");
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        TextField txtNome = new TextField();
        TextField txtMatricula = new TextField();
        CheckBox chkTerceiro = new CheckBox("É Terceirizado?");
        ComboBox<Empresa> cmbEmpresa = new ComboBox<>();
        cmbEmpresa.setPrefWidth(200);

        cmbEmpresa.setConverter(new StringConverter<Empresa>() {
            @Override
            public String toString(Empresa e) {
                return (e == null) ? null : e.getRazaoSocial();
            }

            @Override
            public Empresa fromString(String string) {
                return null;
            }
        });

        // Logica de exibição da empresa
        cmbEmpresa.setDisable(true);
        chkTerceiro.selectedProperty().addListener((obs, oldVal, newVal) -> {
            cmbEmpresa.setDisable(!newVal);
            txtMatricula.setDisable(newVal); // Terceiro nao tem matricula interna? ou tem? vamos assumir que interno
                                             // tem matricula, terceiro nao
            if (newVal)
                txtMatricula.clear();
        });

        Button btnSalvar = new Button("Salvar Funcionário");
        btnSalvar.setOnAction(e -> {
            try {
                Funcionario f = new Funcionario();
                f.setNome(txtNome.getText());
                f.setMatricula(txtMatricula.getText());
                f.setTerceirizado(chkTerceiro.isSelected());
                f.setAtivo(true);

                if (chkTerceiro.isSelected()) {
                    if (cmbEmpresa.getValue() == null)
                        throw new Exception("Selecione a empresa do terceirizado.");
                    f.setEmpresaId(cmbEmpresa.getValue().getId());
                }

                funcionarioDAO.salvar(f);
                new Alert(Alert.AlertType.INFORMATION, "Funcionário salvo!").show();

                txtNome.clear();
                txtMatricula.clear();
                cmbEmpresa.getSelectionModel().clearSelection();
                atualizarTabelas();

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        grid.addRow(0, new Label("Nome:"), txtNome);
        grid.addRow(1, new Label("Matrícula (Interno):"), txtMatricula);
        grid.add(chkTerceiro, 1, 2);
        grid.addRow(3, new Label("Empresa (Terceiro):"), cmbEmpresa);
        grid.add(btnSalvar, 1, 4);

        tbFuncionarios = new TableView<>();

        TableColumn<Funcionario, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        TableColumn<Funcionario, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().isTerceirizado() ? "Terceirizado" : "Interno"));

        TableColumn<Funcionario, String> colEmpresa = new TableColumn<>("Empresa");
        colEmpresa.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmpresaNome()));

        tbFuncionarios.getColumns().addAll(colNome, colTipo, colEmpresa);
        tbFuncionarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        root.getChildren().addAll(lbl, grid, tbFuncionarios);

        // Atualiza combo ao exibir
        cmbEmpresa.setItems(FXCollections.observableArrayList(empresaDAO.listarTodas()));

        return root;
    }

    private Node criarAbaEmpresas() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lbl = new Label("Cadastro de Empresas Parceiras");
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        HBox box = new HBox(15);
        TextField txtRazao = new TextField();
        txtRazao.setPromptText("Razão Social");
        Button btnSalvar = new Button("Salvar Empresa");

        btnSalvar.setOnAction(e -> {
            try {
                if (txtRazao.getText().isEmpty())
                    throw new Exception("Informe a Razão Social.");
                Empresa emp = new Empresa();
                emp.setRazaoSocial(txtRazao.getText());
                emp.setAtivo(true);
                empresaDAO.salvar(emp);

                new Alert(Alert.AlertType.INFORMATION, "Empresa salva!").show();
                txtRazao.clear();
                atualizarTabelas();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        box.getChildren().addAll(new Label("Razão Social:"), txtRazao, btnSalvar);

        tbEmpresas = new TableView<>();
        TableColumn<Empresa, String> colRazao = new TableColumn<>("Razão Social");
        colRazao.setCellValueFactory(new PropertyValueFactory<>("razaoSocial"));
        tbEmpresas.getColumns().add(colRazao);
        tbEmpresas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        root.getChildren().addAll(lbl, box, tbEmpresas);
        return root;
    }

    private void atualizarTabelas() {
        if (tbFuncionarios != null)
            tbFuncionarios.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));
        if (tbEmpresas != null)
            tbEmpresas.setItems(FXCollections.observableArrayList(empresaDAO.listarTodas()));
    }
}
