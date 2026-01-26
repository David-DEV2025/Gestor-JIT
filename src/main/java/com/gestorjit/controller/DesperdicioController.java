package com.gestorjit.controller;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Material;
import com.gestorjit.model.SaidaDesperdicio;
import com.gestorjit.service.AuthService;
import com.gestorjit.service.DesperdicioService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.util.stream.Collectors;
import java.util.List;
import javafx.print.PrinterJob;

public class DesperdicioController {

    private final DesperdicioService desperdicioService;
    private final MaterialDAO materialDAO;
    private Label lblSaldoFisico;
    private TableView<SaidaDesperdicio> table;

    public DesperdicioController() {
        this.desperdicioService = new DesperdicioService();
        this.materialDAO = new MaterialDAO();
    }

    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Baixa por Desperdício / Avaria");
        lblTitulo.getStyleClass().add("page-title");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        ComboBox<Material> cmbMaterial = new ComboBox<>();
        cmbMaterial.setPrefWidth(500); // Aumentado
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

        lblSaldoFisico = new Label("-");

        cmbMaterial.setOnAction(e -> {
            Material m = cmbMaterial.getValue();
            if (m != null) {
                lblSaldoFisico.setText(String.valueOf(m.getEstoqueFisicoTotal()));
                if (m.isAbaixoDoMinimo()) {
                    lblSaldoFisico.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                } else {
                    lblSaldoFisico.setStyle("-fx-text-fill: black;");
                }
            }
        });

        TextField txtQtd = new TextField();
        txtQtd.setPromptText("Quantidade Perdida");

        ComboBox<String> cmbMotivo = new ComboBox<>();
        cmbMotivo.setItems(FXCollections.observableArrayList(SaidaDesperdicio.getMotivosDisponiveis()));
        cmbMotivo.setPromptText("Selecione o Motivo");

        TextArea txtJustificativa = new TextArea();
        txtJustificativa.setPromptText("Descreva OBRIGATORIAMENTE o que ocorreu com o material...");
        txtJustificativa.setPrefRowCount(3);

        Button btnSalvar = new Button("Confirmar Baixa");
        btnSalvar.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-weight: bold;");

        grid.addRow(0, new Label("Material:"), cmbMaterial);
        grid.addRow(1, new Label("Estoque Físico Atual:"), lblSaldoFisico);
        grid.addRow(2, new Label("Quantidade:"), txtQtd);
        grid.addRow(3, new Label("Motivo:"), cmbMotivo);
        grid.addRow(4, new Label("Justificativa:"), txtJustificativa);
        grid.add(btnSalvar, 1, 5);

        btnSalvar.setOnAction(e -> {
            try {
                if (cmbMaterial.getValue() == null)
                    throw new Exception("Selecione um material.");
                
                // --- REGRA DE OURO (Trava de Segurança) ---
                Material mat = cmbMaterial.getValue();
                if (mat.isSQEEsgotada()) {
                    new Alert(Alert.AlertType.ERROR, "Saldo previsto insuficiente. Operação não permitida.").show();
                    return;
                }

                if (txtQtd.getText().isEmpty())
                    throw new Exception("Informe a quantidade.");
                if (cmbMotivo.getValue() == null)
                    throw new Exception("Selecione o motivo.");
                if (txtJustificativa.getText().isEmpty())
                    throw new Exception("A justificativa é obrigatória.");

                SaidaDesperdicio s = new SaidaDesperdicio();
                s.setMaterialId(cmbMaterial.getValue().getId());
                s.setQuantidade(Integer.parseInt(txtQtd.getText()));
                s.setMotivo(cmbMotivo.getValue());
                s.setJustificativa(txtJustificativa.getText());
                s.setDataSaida(LocalDate.now());
                if (AuthService.getUsuarioLogado() != null) {
                    s.setUsuarioId(AuthService.getUsuarioLogado().getId());
                } else {
                    s.setUsuarioId(1);
                }

                boolean atingiuMinimo = desperdicioService.registrarDesperdicio(s);

                Alert alert = new Alert(Alert.AlertType.WARNING, "Baixa por desperdício registrada com sucesso!");
                alert.show();

                if (atingiuMinimo) {
                    Alert alertMin = new Alert(Alert.AlertType.WARNING);
                    alertMin.setTitle("Estoque Mínimo");
                    alertMin.setContentText("Este item atingiu o estoque mínimo após a baixa.");
                    alertMin.show();
                }

                // Limpar e atualizar
                txtQtd.clear();
                txtJustificativa.clear();
                cmbMotivo.getSelectionModel().clearSelection();
                Material mAtualizado = materialDAO.buscarPorId(cmbMaterial.getValue().getId());
                lblSaldoFisico.setText(String.valueOf(mAtualizado.getEstoqueFisicoTotal()));
                
                atualizarTabela();

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Quantidade inválida.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        root.getChildren().addAll(lblTitulo, grid);
        
        table = new TableView<>();
        table.setEditable(true);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<SaidaDesperdicio, Boolean> cSelect = new TableColumn<>("");
        cSelect.setPrefWidth(80);
        cSelect.setCellValueFactory(cell -> cell.getValue().selecionadoProperty());
        cSelect.setCellFactory(CheckBoxTableCell.forTableColumn(cSelect));
        cSelect.setEditable(true);

        TableColumn<SaidaDesperdicio, String> cData = new TableColumn<>("Data");
        cData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataSaida().toString()));
        cData.setStyle("-fx-alignment: CENTER;");
        
        TableColumn<SaidaDesperdicio, String> cMat = new TableColumn<>("Material");
        cMat.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMaterialNome()));
        cMat.setStyle("-fx-alignment: CENTER;");
        
        TableColumn<SaidaDesperdicio, Integer> cQtd = new TableColumn<>("Qtd");
        cQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        cQtd.setStyle("-fx-alignment: CENTER;");
        
        TableColumn<SaidaDesperdicio, String> cMot = new TableColumn<>("Motivo");
        cMot.setCellValueFactory(new PropertyValueFactory<>("motivo"));
        cMot.setStyle("-fx-alignment: CENTER;");
        
        table.getColumns().addAll(java.util.Arrays.asList(cSelect, cData, cMat, cQtd, cMot));
        atualizarTabela();
        
        Button btnPrint = new Button("Imprimir Registros Selecionados");
        btnPrint.setOnAction(e -> imprimirSelecionados());
        
        CheckBox chkTodos = new CheckBox("Selecionar Todos");
        chkTodos.setOnAction(e -> {
            boolean sel = chkTodos.isSelected();
            for(SaidaDesperdicio s : table.getItems()) s.setSelecionado(sel);
        });

        HBox botoes = new HBox(10, chkTodos, btnPrint);
        
        root.getChildren().addAll(new Label("Registros de Desperdício"), botoes, table);
        return root;
    }
    
    private void atualizarTabela() {
        table.setItems(FXCollections.observableArrayList(new com.gestorjit.dao.SaidaDesperdicioDAO().listarTodas()));
    }
    
    private void imprimirSelecionados() {
        List<SaidaDesperdicio> selecionados = table.getItems().stream()
            .filter(SaidaDesperdicio::isSelecionado)
            .collect(Collectors.toList());
            
        if(selecionados.isEmpty()) {
             new Alert(Alert.AlertType.WARNING, "Selecione ao menos um registro.").show();
             return;
        }
        
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
             VBox page = new VBox(20);
             page.setPadding(new Insets(40));
             
             // Cabeçalho Padrão Gestor JIT
             try {
                 javafx.scene.image.ImageView logo = new javafx.scene.image.ImageView(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/logo.JIT.png")));
                 logo.setFitHeight(60); logo.setPreserveRatio(true);
                 page.getChildren().add(logo);
             } catch(Exception ignored){}
             
             Label titulo = new Label("RELAÇÃO DE BAIXAS POR DESPERDÍCIO");
             titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
             page.getChildren().add(titulo);
             page.getChildren().add(new Separator());
             
             GridPane grid = new GridPane();
             grid.setHgap(10); grid.setVgap(5);
             grid.addRow(0, new Label("DATA"), new Label("MATERIAL"), new Label("QTD"), new Label("MOTIVO"), new Label("JUSTIFICATIVA"));
             int row = 1;
             for(SaidaDesperdicio s : selecionados) {
                 grid.addRow(row++, 
                     new Label(s.getDataSaida().toString()),
                     new Label(s.getMaterialNome()),
                     new Label(String.valueOf(s.getQuantidade())),
                     new Label(s.getMotivo()),
                     new Label(s.getJustificativa())
                 );
             }
             page.getChildren().add(grid);
             page.getChildren().add(new Separator());
             page.getChildren().add(new Label("Gerado em: " + java.time.LocalDateTime.now()));

             if(job.printPage(page)) job.endJob();
        }
    }
}
