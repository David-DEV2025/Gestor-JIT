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

public class DesperdicioController {

    private final DesperdicioService desperdicioService;
    private final MaterialDAO materialDAO;
    private Label lblSaldoFisico;

    public DesperdicioController() {
        this.desperdicioService = new DesperdicioService();
        this.materialDAO = new MaterialDAO();
    }

    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Baixa por Desperdício / Avaria");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #d9534f;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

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

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Quantidade inválida.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        root.getChildren().addAll(lblTitulo, grid);
        return root;
    }
}
