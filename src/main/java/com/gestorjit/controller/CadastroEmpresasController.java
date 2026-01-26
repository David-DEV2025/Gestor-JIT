package com.gestorjit.controller;

import com.gestorjit.dao.EmpresaDAO;
import com.gestorjit.model.Empresa;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javafx.stage.FileChooser;
import com.gestorjit.util.ReportGenerators;
import java.io.File;

public class CadastroEmpresasController {

    private final EmpresaDAO empresaDAO;
    private TableView<Empresa> tbEmpresas;

    public CadastroEmpresasController() {
        this.empresaDAO = new EmpresaDAO();
    }

    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lbl = new Label("Cadastro de Empresas");
        lbl.getStyleClass().add("page-title");

        HBox box = new HBox(15);
        TextField txtRazao = new TextField();
        txtRazao.setPromptText("Razão Social");
        CheckBox chkAtiva = new CheckBox("Ativa");
        CheckBox chkInativa = new CheckBox("Inativa");
        chkAtiva.setSelected(true);
        chkInativa.selectedProperty().addListener((o, ov, nv) -> { if (nv) chkAtiva.setSelected(false); });
        chkAtiva.selectedProperty().addListener((o, ov, nv) -> { if (nv) chkInativa.setSelected(false); });
        Button btnSalvar = new Button("Salvar Empresa");

        btnSalvar.setOnAction(e -> {
            try {
                if (txtRazao.getText().isEmpty())
                    throw new Exception("Informe a Razão Social.");
                Empresa emp = new Empresa();
                emp.setRazaoSocial(txtRazao.getText());
                emp.setAtivo(chkAtiva.isSelected());
                empresaDAO.salvar(emp);
                new Alert(Alert.AlertType.INFORMATION, "Empresa salva!").show();
                txtRazao.clear();
                chkAtiva.setSelected(true);
                chkInativa.setSelected(false);
                atualizarTabela();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        box.getChildren().addAll(new Label("Razão Social:"), txtRazao, new Label("Status:"), chkAtiva, chkInativa, btnSalvar);

        tbEmpresas = new TableView<>();
        TableColumn<Empresa, String> colRazao = new TableColumn<>("Razão Social");
        colRazao.setCellValueFactory(new PropertyValueFactory<>("razaoSocial"));
        TableColumn<Empresa, String> colStatusEmp = new TableColumn<>("Status");
        colStatusEmp.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isAtivo() ? "Ativa" : "Inativa"));
        TableColumn<Empresa, Void> colAcao = new TableColumn<>("Ações");
        colAcao.setCellFactory(param -> new TableCell<Empresa, Void>() {
            private final Button btnToggle = new Button("Inativar");
            {
                btnToggle.setOnAction(event -> {
                    Empresa emp = getTableView().getItems().get(getIndex());
                    try {
                        emp.setAtivo(!emp.isAtivo());
                        empresaDAO.atualizar(emp);
                        atualizarTabela();
                    } catch (Exception e) {
                        new Alert(Alert.AlertType.ERROR, "Erro: " + e.getMessage()).show();
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Empresa emp = getTableView().getItems().get(getIndex());
                    btnToggle.setText(emp.isAtivo() ? "Inativar" : "Ativar");
                    setGraphic(btnToggle);
                }
            }
        });
        tbEmpresas.getColumns().addAll(java.util.Arrays.asList(colRazao, colStatusEmp, colAcao));
        tbEmpresas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tbEmpresas.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(tbEmpresas, javafx.scene.layout.Priority.ALWAYS);

        // Filtro por status
        HBox filtros = new HBox(10);
        ComboBox<String> cbStatus = new ComboBox<>();
        cbStatus.setPromptText("Filtrar por Status");
        cbStatus.getItems().addAll("Todos", "Ativa", "Inativa");
        cbStatus.setValue("Todos");
        cbStatus.setOnAction(e -> aplicarFiltro(cbStatus.getValue()));

        Button btnRelatorio = new Button("Gerar Relatório");
        btnRelatorio.setOnAction(e -> {
            try {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Salvar Relatório de Empresas");
                fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
                    new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
                );
                fileChooser.setInitialFileName("Relatorio_Empresas_" + System.currentTimeMillis());
                File file = fileChooser.showSaveDialog(root.getScene().getWindow());

                if (file != null) {
                    String filtro = cbStatus.getValue();
                    if (file.getName().endsWith(".pdf")) {
                        ReportGenerators.gerarRelatorioEmpresasPDF(file.getAbsolutePath(), filtro);
                    } else {
                        ReportGenerators.gerarRelatorioEmpresasExcel(file.getAbsolutePath(), filtro);
                    }
                    new Alert(Alert.AlertType.INFORMATION, "Relatório gerado com sucesso!").show();
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro ao gerar relatório: " + ex.getMessage()).show();
            }
        });

        filtros.getChildren().addAll(new Label("Filtro:"), cbStatus, btnRelatorio);

        root.getChildren().addAll(lbl, box, filtros, tbEmpresas);
        atualizarTabela();
        return root;
    }

    private void aplicarFiltro(String status) {
        var lista = empresaDAO.listarTodas();
        if ("Ativa".equals(status)) {
            lista.removeIf(e -> !e.isAtivo());
        } else if ("Inativa".equals(status)) {
            lista.removeIf(Empresa::isAtivo);
        }
        tbEmpresas.setItems(FXCollections.observableArrayList(lista));
    }

    private void atualizarTabela() {
        tbEmpresas.setItems(FXCollections.observableArrayList(empresaDAO.listarTodas()));
    }
}
