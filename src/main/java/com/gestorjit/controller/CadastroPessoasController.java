package com.gestorjit.controller;

import com.gestorjit.dao.EmpresaDAO;
import com.gestorjit.dao.FuncionarioDAO;
import com.gestorjit.model.Empresa;
import com.gestorjit.model.Funcionario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import javafx.print.PrinterJob;
import java.util.List;
import java.util.stream.Collectors;

public class CadastroPessoasController {

    private final FuncionarioDAO funcionarioDAO;
    private final EmpresaDAO empresaDAO;

    private TableView<Funcionario> tbFuncionarios;
    private ComboBox<String> cbFiltroVinculo;
    private ComboBox<String> cbFiltroStatus;
    private List<Funcionario> listaCompleta;

    public CadastroPessoasController() {
        this.funcionarioDAO = new FuncionarioDAO();
        this.empresaDAO = new EmpresaDAO();
    }

    public Node getView() {
        return criarAbaFuncionarios();
    }

    @SuppressWarnings("unchecked")
    private Node criarAbaFuncionarios() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lbl = new Label("Cadastro de Funcionários (Internos e Terceirizados)");
        lbl.getStyleClass().add("page-title");
        // lbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        TextField txtNome = new TextField();
        txtNome.setPrefWidth(500); // Aumentado
        TextField txtMatricula = new TextField();
        
        CheckBox chkServidor = new CheckBox("É Servidor?");
        CheckBox chkTerceiro = new CheckBox("É Terceirizado?");
        chkServidor.selectedProperty().addListener((o, ov, nv) -> { if(nv) chkTerceiro.setSelected(false); });
        chkTerceiro.selectedProperty().addListener((o, ov, nv) -> { if(nv) chkServidor.setSelected(false); });

        CheckBox chkAtivo = new CheckBox("Ativo");
        CheckBox chkInativo = new CheckBox("Inativo");
        chkAtivo.setSelected(true);
        chkInativo.selectedProperty().addListener((o, ov, nv) -> { if (nv) chkAtivo.setSelected(false); });
        chkAtivo.selectedProperty().addListener((o, ov, nv) -> { if (nv) chkInativo.setSelected(false); });
        
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Interno", "Externo");
        cbTipo.setValue("Interno");
        
        TextField txtLotacao = new TextField();
        txtLotacao.setPromptText("Informe a Lotação");
        txtLotacao.setVisible(false);
        cbTipo.setOnAction(e -> txtLotacao.setVisible("Externo".equals(cbTipo.getValue())));

        ComboBox<Empresa> cmbEmpresa = new ComboBox<>();
        cmbEmpresa.setPrefWidth(500); // Aumentado

        cmbEmpresa.setConverter(new StringConverter<Empresa>() {
            @Override public String toString(Empresa e) { return (e == null) ? null : e.getRazaoSocial(); }
            @Override public Empresa fromString(String string) { return null; }
        });

        cmbEmpresa.setDisable(true);
        chkTerceiro.selectedProperty().addListener((obs, oldVal, newVal) -> {
            cmbEmpresa.setDisable(!newVal);
            txtMatricula.setDisable(newVal);
            if (newVal) txtMatricula.clear();
        });

        Button btnSalvar = new Button("Salvar Funcionário");
        btnSalvar.setOnAction(e -> {
            try {
                Funcionario f = new Funcionario();
                f.setNome(txtNome.getText());
                f.setMatricula(txtMatricula.getText());
                f.setTerceirizado(chkTerceiro.isSelected());
                f.setServidor(chkServidor.isSelected());
                f.setAtivo(chkAtivo.isSelected());
                f.setTipo(cbTipo.getValue());
                if ("Externo".equals(f.getTipo())) {
                    f.setLotacao(txtLotacao.getText());
                }

                if (chkTerceiro.isSelected()) {
                    if (cmbEmpresa.getValue() == null) throw new Exception("Selecione a empresa do terceirizado.");
                    f.setEmpresaId(cmbEmpresa.getValue().getId());
                }

                funcionarioDAO.salvar(f);
                new Alert(Alert.AlertType.INFORMATION, "Funcionário salvo!").show();

                txtNome.clear();
                txtMatricula.clear();
                cmbEmpresa.getSelectionModel().clearSelection();
                chkAtivo.setSelected(true);
                chkInativo.setSelected(false);
                chkServidor.setSelected(false);
                chkTerceiro.setSelected(false);
                txtLotacao.clear();
                carregarDados();

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        grid.addRow(0, new Label("Nome:"), txtNome);
        grid.addRow(1, new Label("Matrícula (Interno):"), txtMatricula);
        grid.addRow(2, new Label("Vínculo:"), new HBox(10, chkServidor, chkTerceiro));
        grid.addRow(3, new Label("Tipo:"), new HBox(10, cbTipo, txtLotacao));
        grid.addRow(4, new Label("Empresa (Terceiro):"), cmbEmpresa);
        grid.addRow(5, new Label("Status:"), new HBox(10, chkAtivo, chkInativo));
        grid.add(btnSalvar, 1, 6);

        tbFuncionarios = new TableView<>();
        
        TableColumn<Funcionario, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setStyle("-fx-alignment: CENTER;");

        TableColumn<Funcionario, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(cell -> {
            Funcionario f = cell.getValue();
            String tipo = f.isTerceirizado() ? "Terceirizado" : (f.isServidor() ? "Servidor" : "Interno");
            return new SimpleStringProperty(tipo);
        });
        colTipo.setStyle("-fx-alignment: CENTER;");

        TableColumn<Funcionario, String> colLocal = new TableColumn<>("Local/Empresa");
        colLocal.setCellValueFactory(cell -> {
            Funcionario f = cell.getValue();
            if (f.isTerceirizado()) return new SimpleStringProperty(f.getEmpresaNome());
            if ("Externo".equals(f.getTipo())) return new SimpleStringProperty("Ext: " + f.getLotacao());
            return new SimpleStringProperty("Interno");
        });
        colLocal.setStyle("-fx-alignment: CENTER;");

        TableColumn<Funcionario, Void> colAcao = new TableColumn<>("Ações");
        colAcao.setStyle("-fx-alignment: CENTER;");
        colAcao.setCellFactory(param -> new TableCell<Funcionario, Void>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnToggleAtivo = new Button("Inativar");
            {
                btnEditar.setOnAction(event -> mostrarDialogoEditarFuncionario(getTableView().getItems().get(getIndex())));
                btnToggleAtivo.setOnAction(event -> {
                    Funcionario f = getTableView().getItems().get(getIndex());
                    try {
                        f.setAtivo(!f.isAtivo());
                        funcionarioDAO.atualizar(f);
                        carregarDados();
                        new Alert(Alert.AlertType.INFORMATION, "Status atualizado!").show();
                    } catch (Exception e) {
                        new Alert(Alert.AlertType.ERROR, "Erro: " + e.getMessage()).show();
                    }
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Funcionario f = getTableView().getItems().get(getIndex());
                    btnToggleAtivo.setText(f.isAtivo() ? "Inativar" : "Ativar");
                    setGraphic(new HBox(10, btnEditar, btnToggleAtivo));
                }
            }
        });

        TableColumn<Funcionario, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isAtivo() ? "Ativo" : "Inativo"));
        colStatus.setStyle("-fx-alignment: CENTER;");

        tbFuncionarios.getColumns().addAll(colNome, colTipo, colLocal, colStatus, colAcao);
        tbFuncionarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Filtros
        cbFiltroVinculo = new ComboBox<>();
        cbFiltroVinculo.getItems().addAll("Todos", "Servidor", "Terceirizado");
        cbFiltroVinculo.setValue("Todos");
        cbFiltroVinculo.setOnAction(e -> aplicarFiltros());

        cbFiltroStatus = new ComboBox<>();
        cbFiltroStatus.getItems().addAll("Todos", "Ativo", "Inativo");
        cbFiltroStatus.setValue("Todos");
        cbFiltroStatus.setOnAction(e -> aplicarFiltros());
        
        Button btnImprimir = new Button("Imprimir Relação");
        btnImprimir.setOnAction(e -> imprimirRelatorio());

        HBox filtros = new HBox(10, new Label("Vínculo:"), cbFiltroVinculo, new Label("Status:"), cbFiltroStatus, btnImprimir);
        filtros.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(lbl, grid, filtros, tbFuncionarios);
        cmbEmpresa.setItems(FXCollections.observableArrayList(empresaDAO.listarTodas()));
        carregarDados();

        return root;
    }
    
    private void carregarDados() {
        listaCompleta = funcionarioDAO.listarTodos();
        aplicarFiltros();
    }
    
    private void aplicarFiltros() {
        if (listaCompleta == null) return;
        List<Funcionario> filtrada = listaCompleta.stream()
            .filter(f -> {
                String vinculo = cbFiltroVinculo.getValue();
                if ("Servidor".equals(vinculo)) return f.isServidor();
                if ("Terceirizado".equals(vinculo)) return f.isTerceirizado();
                return true;
            })
            .filter(f -> {
                String status = cbFiltroStatus.getValue();
                if ("Ativo".equals(status)) return f.isAtivo();
                if ("Inativo".equals(status)) return !f.isAtivo();
                return true;
            })
            .collect(Collectors.toList());
        tbFuncionarios.setItems(FXCollections.observableArrayList(filtrada));
    }
    
    private void imprimirRelatorio() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
            VBox page = new VBox(5);
            page.setPadding(new Insets(20));
            page.getChildren().add(new Label("Relatório de Funcionários - Gestor JIT"));
            page.getChildren().add(new Label("Gerado em: " + java.time.LocalDateTime.now()));
            page.getChildren().add(new Separator());
            
            for (Funcionario f : tbFuncionarios.getItems()) {
                String linha = String.format("%s | %s | %s", 
                    f.getNome(), 
                    f.isTerceirizado() ? "Terceirizado" : "Servidor/Interno",
                    f.isAtivo() ? "Ativo" : "Inativo");
                page.getChildren().add(new Label(linha));
            }
            
            if (job.printPage(page)) job.endJob();
        }
    }

    private void mostrarDialogoEditarFuncionario(Funcionario funcionario) {
        Dialog<Funcionario> dialog = new Dialog<>();
        dialog.setTitle("Editar Funcionário");
        dialog.setHeaderText("Altere os dados do funcionário");
        dialog.setResizable(true);

        ButtonType btnSalvarType = new ButtonType("Salvar Alterações", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvarType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        TextField txtNome = new TextField(funcionario.getNome());
        TextField txtMatricula = new TextField(funcionario.getMatricula());
        
        CheckBox chkServidor = new CheckBox("É Servidor?");
        chkServidor.setSelected(funcionario.isServidor());
        CheckBox chkTerceiro = new CheckBox("É Terceirizado?");
        chkTerceiro.setSelected(funcionario.isTerceirizado());
        
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Interno", "Externo");
        cbTipo.setValue(funcionario.getTipo() != null ? funcionario.getTipo() : "Interno");
        
        TextField txtLotacao = new TextField(funcionario.getLotacao());
        txtLotacao.setPromptText("Lotação");
        txtLotacao.setVisible("Externo".equals(cbTipo.getValue()));
        cbTipo.setOnAction(e -> txtLotacao.setVisible("Externo".equals(cbTipo.getValue())));

        ComboBox<Empresa> cmbEmpresa = new ComboBox<>();
        cmbEmpresa.setPrefWidth(200);
        cmbEmpresa.setConverter(new StringConverter<Empresa>() {
            @Override public String toString(Empresa e) { return (e == null) ? null : e.getRazaoSocial(); }
            @Override public Empresa fromString(String string) { return null; }
        });
        cmbEmpresa.setItems(FXCollections.observableArrayList(empresaDAO.listarTodas()));
        if (funcionario.isTerceirizado()) {
            for (Empresa emp : cmbEmpresa.getItems()) {
                if (emp.getId() == funcionario.getEmpresaId()) {
                    cmbEmpresa.setValue(emp);
                    break;
                }
            }
        }
        cmbEmpresa.setDisable(!funcionario.isTerceirizado());
        txtMatricula.setDisable(funcionario.isTerceirizado());

        chkTerceiro.selectedProperty().addListener((obs, oldVal, newVal) -> {
            cmbEmpresa.setDisable(!newVal);
            txtMatricula.setDisable(newVal);
            if (newVal) txtMatricula.clear();
        });

        grid.addRow(0, new Label("Nome:"), txtNome);
        grid.addRow(1, new Label("Matrícula (Interno):"), txtMatricula);
        grid.addRow(2, new Label("Vínculo:"), new HBox(10, chkServidor, chkTerceiro));
        grid.addRow(3, new Label("Tipo:"), new HBox(10, cbTipo, txtLotacao));
        grid.addRow(4, new Label("Empresa (Terceiro):"), cmbEmpresa);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(400);
        dialog.getDialogPane().setMinHeight(350);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSalvarType) {
                try {
                    funcionario.setNome(txtNome.getText());
                    funcionario.setMatricula(txtMatricula.getText());
                    funcionario.setTerceirizado(chkTerceiro.isSelected());
                    funcionario.setServidor(chkServidor.isSelected());
                    funcionario.setTipo(cbTipo.getValue());
                    funcionario.setLotacao("Externo".equals(cbTipo.getValue()) ? txtLotacao.getText() : null);
                    
                    if (chkTerceiro.isSelected()) {
                        if (cmbEmpresa.getValue() == null)
                            throw new Exception("Selecione a empresa do terceirizado.");
                        funcionario.setEmpresaId(cmbEmpresa.getValue().getId());
                    } else {
                        funcionario.setEmpresaId(0);
                    }
                    return funcionario;
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Valores inválidos! " + e.getMessage()).show();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(f -> {
            try {
                funcionarioDAO.atualizar(f);
                carregarDados();
                new Alert(Alert.AlertType.INFORMATION, "Funcionário atualizado com sucesso!").show();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Erro ao atualizar: " + e.getMessage()).show();
            }
        });
    }
}