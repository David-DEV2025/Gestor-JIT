package com.gestorjit.controller;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Entrada;
import com.gestorjit.model.Material;
import com.gestorjit.service.EstoqueService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class EntradaController {

    private EstoqueService estoqueService;
    private MaterialDAO materialDAO;
    private ComboBox<Material> cmbMaterialEmpenho;
    private ComboBox<Material> cmbMaterialSuprimento;

    public EntradaController() {
        this.estoqueService = new EstoqueService();
        this.materialDAO = new MaterialDAO();
    }

    public Node getView() {
        TabPane tabPane = new TabPane();

        Tab tabEmpenho = new Tab("Entrada por Empenho (SRP/Ata)");
        tabEmpenho.setContent(criarFormEmpenho());
        tabEmpenho.setClosable(false);

        Tab tabSuprimento = new Tab("Entrada por Suprimento (Compra Real)");
        tabSuprimento.setContent(criarFormSuprimento());
        tabSuprimento.setClosable(false);

        tabPane.getTabs().addAll(tabEmpenho, tabSuprimento);
        return tabPane;
    }

    private Node criarFormEmpenho() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Quota de Empenho (Previsão)");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label lblExplicacao = new Label("⚠️ Nota: Esta entrada registra apenas a QUOTA (previsão de compra).\n" +
                "O Estoque Físico NÃO será alterado. Use 'Entrada por Suprimento' para entradas físicas.");
        lblExplicacao.setStyle("-fx-font-size: 11px; -fx-text-fill: #666; -fx-wrap-text: true;");
        lblExplicacao.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        cmbMaterialEmpenho = criarComboMaterial();
        DatePicker dtData = new DatePicker(LocalDate.now());
        TextField txtQtdAta = new TextField(); // Apenas informativo no registro da Entrada inicial?
        TextField txtValorUnit = new TextField();

        // No requisito 1a: "Quantidade Total da Ata" e "Quantidade Total do Primeiro
        // Empenho"
        // Vamos focar no registro da entrada que afeta o estoque (Primeiro Empenho)
        // Mas podemos guardar a info da Ata se quisermos (talvez num campo obs ou
        // extensão da tabela, por hora simplificado)

        TextField txtQtdEmpenho = new TextField(); // Essa é a qtd que entra
        Button btnSalvar = new Button("Registrar Empenho");

        grid.addRow(0, new Label("Material:"), cmbMaterialEmpenho);
        grid.addRow(1, new Label("Data do Empenho:"), dtData);
        grid.addRow(2, new Label("Valor Unitário (R$):"), txtValorUnit);
        grid.addRow(3, new Label("Qtd. Primeiro Empenho (Entrada):"), txtQtdEmpenho);

        btnSalvar.setOnAction(e -> {
            try {
                if (cmbMaterialEmpenho.getValue() == null)
                    throw new Exception("Selecione um material.");
                Entrada an = new Entrada();
                an.setMaterialId(cmbMaterialEmpenho.getValue().getId());
                an.setMaterialNome(cmbMaterialEmpenho.getValue().getDescricao());
                an.setTipo("EMPENHO");
                an.setDataEntrada(dtData.getValue());
                an.setQuantidade(Integer.parseInt(txtQtdEmpenho.getText()));
                an.setValorUnitario(Double.parseDouble(txtValorUnit.getText().replace(",", ".")));
                an.setValorTotal(an.getQuantidade() * an.getValorUnitario());

                estoqueService.registrarEntrada(an);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Empenho registrado!");
                alert.show();
                limparCampos(cmbMaterialEmpenho, txtQtdAta, txtValorUnit, txtQtdEmpenho);
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage());
                alert.show();
            }
        });

        root.getChildren().addAll(lblTitulo, lblExplicacao, grid, btnSalvar);
        return root;
    }

    private Node criarFormSuprimento() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Compra Direta (Suprimento de Fundos)");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        cmbMaterialSuprimento = criarComboMaterial();
        DatePicker dtData = new DatePicker(LocalDate.now());
        TextField txtValorUnit = new TextField();
        TextField txtQtd = new TextField();
        Button btnSalvar = new Button("Registrar Compra");

        grid.addRow(0, new Label("Material:"), cmbMaterialSuprimento);
        grid.addRow(1, new Label("Data Compra:"), dtData);
        grid.addRow(2, new Label("Valor Unitário (R$):"), txtValorUnit);
        grid.addRow(3, new Label("Quantidade Adquirida:"), txtQtd);

        btnSalvar.setOnAction(e -> {
            try {
                if (cmbMaterialSuprimento.getValue() == null)
                    throw new Exception("Selecione um material.");
                Entrada an = new Entrada();
                an.setMaterialId(cmbMaterialSuprimento.getValue().getId());
                an.setTipo("SUPRIMENTO");
                an.setDataEntrada(dtData.getValue());
                an.setQuantidade(Integer.parseInt(txtQtd.getText()));
                an.setValorUnitario(Double.parseDouble(txtValorUnit.getText().replace(",", ".")));
                an.setValorTotal(an.getQuantidade() * an.getValorUnitario());

                estoqueService.registrarEntrada(an);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Suprimento registrado!");
                alert.show();
                limparCampos(cmbMaterialSuprimento, txtValorUnit, txtQtd);
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage());
                alert.show();
            }
        });

        root.getChildren().addAll(lblTitulo, grid, btnSalvar);
        return root;
    }

    private ComboBox<Material> criarComboMaterial() {
        ComboBox<Material> cmb = new ComboBox<>();
        cmb.setConverter(new StringConverter<Material>() {
            @Override
            public String toString(Material m) {
                if (m == null)
                    return null;
                return m.getCodigo() + " - " + m.getDescricao();
            }

            @Override
            public Material fromString(String string) {
                return null;
            }
        });
        // Carregar itens
        cmb.setItems(FXCollections.observableArrayList(materialDAO.listarTodos()));
        return cmb;
    }

    private void limparCampos(Node... nodes) {
        for (Node n : nodes) {
            if (n instanceof TextField)
                ((TextField) n).clear();
            if (n instanceof ComboBox)
                ((ComboBox<?>) n).setValue(null);
        }
    }
}
