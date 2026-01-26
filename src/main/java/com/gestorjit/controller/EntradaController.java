package com.gestorjit.controller;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Entrada;
import com.gestorjit.model.Ferramenta;
import com.gestorjit.model.Material;
import com.gestorjit.service.EstoqueService;
import com.gestorjit.service.FerramentaService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class EntradaController {

    private EstoqueService estoqueService;
    private MaterialDAO materialDAO;
    private FerramentaService ferramentaService; // Added
    private ComboBox<Material> cmbMaterialEmpenho;
    private ComboBox<Material> cmbMaterialSuprimento;

    public EntradaController() {
        this.estoqueService = new EstoqueService();
        this.materialDAO = new MaterialDAO();
        this.ferramentaService = new FerramentaService(); // Init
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
        lblTitulo.getStyleClass().add("page-title");
        // lblTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        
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
        txtQtdEmpenho.focusedProperty().addListener((obs, was, focused) -> { if (!focused) formatQuantidadeField(txtQtdEmpenho); });
        
        CheckBox chkFerramenta = new CheckBox("É Ferramenta?");
        CheckBox chkBP = new CheckBox("É Bem Patrimonial?");
        chkBP.disableProperty().bind(chkFerramenta.selectedProperty().not()); // Só habilita BP se for ferramenta (ou independente? Usuário disse 'e/ou'. Vou deixar independente mas BP costuma ser tipo de ferramenta. Mas pode ser movel. Vou deixar independente.)
        chkBP.disableProperty().unbind(); // Reset
        
        Button btnSalvar = new Button("Registrar Empenho");

        grid.addRow(0, new Label("Material:"), cmbMaterialEmpenho);
        grid.addRow(1, new Label("Data do Empenho:"), dtData);
        grid.addRow(2, new Label("Valor Unitário (R$):"), txtValorUnit);
        grid.addRow(3, new Label("Quantidade Empenho:"), txtQtdEmpenho);
        grid.add(new HBox(10, chkFerramenta, chkBP), 1, 4);

        btnSalvar.setOnAction(e -> {
            try {
                if (cmbMaterialEmpenho.getValue() == null)
                    throw new Exception("Selecione um material.");
                
                int qtd = Integer.parseInt(txtQtdEmpenho.getText());
                double valUnit = Double.parseDouble(txtValorUnit.getText().replace(",", "."));
                
                Entrada an = new Entrada();
                an.setMaterialId(cmbMaterialEmpenho.getValue().getId());
                an.setMaterialNome(cmbMaterialEmpenho.getValue().getDescricao());
                an.setTipo("EMPENHO");
                an.setDataEntrada(dtData.getValue());
                an.setQuantidade(qtd);
                an.setValorUnitario(valUnit);
                an.setValorTotal(an.getQuantidade() * an.getValorUnitario());

                estoqueService.registrarEntrada(an);
                
                // Se marcado como ferramenta, processar entrada no módulo de ferramentas
                if (chkFerramenta.isSelected()) {
                    processarEntradaFerramenta(cmbMaterialEmpenho.getValue(), qtd, an.getValorTotal(), chkBP.isSelected());
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Empenho registrado!");
                alert.show();
                limparCampos(cmbMaterialEmpenho, txtQtdAta, txtValorUnit, txtQtdEmpenho);
                chkFerramenta.setSelected(false); chkBP.setSelected(false);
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
        lblTitulo.getStyleClass().add("page-title");
        // lblTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        cmbMaterialSuprimento = criarComboMaterial();
        DatePicker dtData = new DatePicker(LocalDate.now());
        TextField txtValorUnit = new TextField();
        TextField txtQtd = new TextField();
        txtQtd.focusedProperty().addListener((obs, was, focused) -> { if (!focused) formatQuantidadeField(txtQtd); });
        
        CheckBox chkFerramenta = new CheckBox("É Ferramenta?");
        CheckBox chkBP = new CheckBox("É Bem Patrimonial?");
        
        Button btnSalvar = new Button("Registrar Compra");

        grid.addRow(0, new Label("Material:"), cmbMaterialSuprimento);
        grid.addRow(1, new Label("Data Compra:"), dtData);
        grid.addRow(2, new Label("Valor Unitário (R$):"), txtValorUnit);
        grid.addRow(3, new Label("Quantidade Empenho:"), txtQtd);
        grid.add(new HBox(10, chkFerramenta, chkBP), 1, 4);

        btnSalvar.setOnAction(e -> {
            try {
                if (cmbMaterialSuprimento.getValue() == null)
                    throw new Exception("Selecione um material.");
                
                int qtd = Integer.parseInt(txtQtd.getText());
                double valUnit = Double.parseDouble(txtValorUnit.getText().replace(",", "."));
                
                Entrada an = new Entrada();
                an.setMaterialId(cmbMaterialSuprimento.getValue().getId());
                an.setTipo("SUPRIMENTO");
                an.setDataEntrada(dtData.getValue());
                an.setQuantidade(qtd);
                an.setValorUnitario(valUnit);
                an.setValorTotal(an.getQuantidade() * an.getValorUnitario());

                estoqueService.registrarEntrada(an);

                if (chkFerramenta.isSelected()) {
                    processarEntradaFerramenta(cmbMaterialSuprimento.getValue(), qtd, an.getValorTotal(), chkBP.isSelected());
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Suprimento registrado!");
                alert.show();
                limparCampos(cmbMaterialSuprimento, txtValorUnit, txtQtd);
                chkFerramenta.setSelected(false); chkBP.setSelected(false);
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage());
                alert.show();
            }
        });

        root.getChildren().addAll(lblTitulo, grid, btnSalvar);
        return root;
    }

    private void processarEntradaFerramenta(Material m, int qtd, double valorTotal, boolean isBP) {
        try {
            // Tenta encontrar ferramenta pelo código
            java.util.List<Ferramenta> ferramentas = ferramentaService.listarFerramentas();
            Ferramenta existente = null;
            
            // Normaliza strings para comparação segura
            String codigoMat = (m.getCodigo() == null) ? "" : m.getCodigo().trim();
            
            for (Ferramenta f : ferramentas) {
                String codigoFer = (f.getCodigo() == null) ? "" : f.getCodigo().trim();
                if (!codigoMat.isEmpty() && codigoMat.equalsIgnoreCase(codigoFer)) {
                    existente = f;
                    break;
                }
            }
            
            if (existente != null) {
                // Já existe: registra compra (aumenta saldo)
                ferramentaService.registrarCompraFerramenta(existente.getId(), qtd, valorTotal, "Entrada via Módulo de Estoque (Material: " + m.getDescricao() + ")");
            } else {
                // Não existe: cria nova ferramenta
                Ferramenta nova = new Ferramenta();
                nova.setCodigo(m.getCodigo());
                nova.setDescricao(m.getDescricao());
                nova.setBemPatrimonial(isBP);
                nova.setNumeroBP(isBP ? "PENDENTE" : ""); // Se for BP, precisa editar depois para por número real
                nova.setQuantidadeTotal(qtd);
                nova.setQuantidadeDisponivel(qtd); // Assume tudo disponível
                nova.setStatus("DISPONIVEL");
                
                ferramentaService.cadastrarFerramenta(nova);
                
                // O método cadastrar não retorna ID nem objeto atualizado com ID (dependendo do DAO), 
                // então não chamamos registrarCompraFerramenta para evitar duplicidade de saldo ou erro de ID 0.
                // O cadastro já inicializa com a quantidadeTotal informada.
            }
        } catch (Exception e) {
            new Alert(Alert.AlertType.WARNING, "Entrada de estoque registrada, mas falha ao registrar ferramenta: " + e.getMessage()).show();
            e.printStackTrace();
        }
    }

    private void formatQuantidadeField(TextField tf) {
        try {
            String raw = tf.getText();
            if (raw == null || raw.trim().isEmpty()) return;
            double val = Double.parseDouble(raw.replace(",", "."));
            if (Math.floor(val) == val) {
                tf.setText(String.valueOf((long) val));
            } else {
                java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.00");
                tf.setText(df.format(val).replace(".", "").replace(",", ".")); // normaliza para ponto decimal
            }
        } catch (Exception ignored) {}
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
