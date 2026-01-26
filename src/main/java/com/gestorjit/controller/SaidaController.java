package com.gestorjit.controller;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Material;
import com.gestorjit.model.Saida;
import com.gestorjit.service.AuthService;
import com.gestorjit.service.EstoqueService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;

/**
 * Controller para Saída de Material (Requisição Normal).
 * SEMPRE debita apenas do estoque físico.
 * NÃO há mais "tipo de abatimento" - a lógica de liquidação de empenho
 * foi movida para o LiquidacaoController.
 */
public class SaidaController {

    private final EstoqueService estoqueService;
    private final MaterialDAO materialDAO;
    private Label lblSaldoFisico;
    private Label lblSaldoEmpenho;
    private Label lblInfoEmbalagem;
    private RadioButton rbSairEmbalagem;
    private RadioButton rbSairUnidades;
    private Material materialSelecionado;

    public SaidaController() {
        this.estoqueService = new EstoqueService();
        this.materialDAO = new MaterialDAO();
    }

    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Requisição / Saída");
        lblTitulo.getStyleClass().add("page-title");
        // lblTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        
        // Nota informativa
        Label lblNota = new Label("ℹ️ A saída debita diretamente do estoque físico.");
        lblNota.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        // Componentes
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

        // Labels Informativos de Saldo
        lblSaldoFisico = new Label("-");
        lblSaldoEmpenho = new Label("-");
        lblInfoEmbalagem = new Label("");
        lblInfoEmbalagem.setStyle("-fx-font-style: italic; -fx-text-fill: #666;");

        // Opção de saída em embalagens ou unidades
        ToggleGroup groupTipoSaida = new ToggleGroup();
        rbSairEmbalagem = new RadioButton("Sair em Embalagens");
        rbSairEmbalagem.setToggleGroup(groupTipoSaida);
        rbSairEmbalagem.setSelected(true);
        rbSairUnidades = new RadioButton("Sair em Unidades");
        rbSairUnidades.setToggleGroup(groupTipoSaida);

        HBox boxTipoSaida = new HBox(15, new Label("Tipo de Saída:"), rbSairEmbalagem, rbSairUnidades);
        boxTipoSaida.setVisible(false);
        boxTipoSaida.setManaged(false);

        cmbMaterial.setOnAction(e -> {
            materialSelecionado = cmbMaterial.getValue();
            atualizarSaldos(materialSelecionado);

            // Mostrar opção de tipo de saída apenas para embalagens múltiplas
            if (materialSelecionado != null && materialSelecionado.getQuantidadePorEmbalagem() > 1) {
                boxTipoSaida.setVisible(true);
                boxTipoSaida.setManaged(true);
                lblInfoEmbalagem.setText("1 " + materialSelecionado.getUnidade() + " = " +
                        materialSelecionado.getQuantidadePorEmbalagem() + " unidades");
            } else {
                boxTipoSaida.setVisible(false);
                boxTipoSaida.setManaged(false);
                lblInfoEmbalagem.setText("");
                rbSairEmbalagem.setSelected(true);
            }
        });

        TextField txtQtd = new TextField();
        txtQtd.setPromptText("Informe a quantidade");
        DatePicker dtData = new DatePicker(LocalDate.now());

        // Campo de observação (opcional)
        TextField txtObservacao = new TextField();
        txtObservacao.setPromptText("Observação (opcional)");
        txtObservacao.setPrefWidth(300);

        Button btnRegistrar = new Button("Confirmar Saída");
        btnRegistrar.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-weight: bold;");

        // Layout
        int row = 0;
        grid.addRow(row++, new Label("Selecione o Material:"), cmbMaterial);
        grid.add(lblInfoEmbalagem, 1, row++);

        grid.addRow(row++, new Label("Estoque Físico Atual:"), lblSaldoFisico);
        grid.addRow(row++, new Label("Saldo de Empenho (SQE):"), lblSaldoEmpenho);

        grid.addRow(row++, new Label("Data da Requisição:"), dtData);
        grid.add(boxTipoSaida, 0, row++, 2, 1);
        grid.addRow(row++, new Label("Quantidade Requisitada:"), txtQtd);
        grid.addRow(row++, new Label("Observação:"), txtObservacao);

        grid.add(btnRegistrar, 0, row);

        // Ação
        btnRegistrar.setOnAction(e -> {
            try {
                Material m = cmbMaterial.getValue();
                if (m == null)
                    throw new Exception("Selecione um material.");

                // --- REGRA DE OURO (Trava de Segurança) ---
                // Verifica se o saldo de empenho permite a saída
                if (m.isSQEEsgotada()) {
                    new Alert(Alert.AlertType.ERROR, "Saldo previsto insuficiente. Operação não permitida.").show();
                    return;
                }

                if (txtQtd.getText().isEmpty())
                    throw new Exception("Informe a quantidade.");
                if (m.calcularUnidadesTotais() <= 0) {
                    new Alert(Alert.AlertType.ERROR, "Saldo insuficiente. Operação não permitida.").show();
                    return;
                }

                int quantidadeInformada = Integer.parseInt(txtQtd.getText());
                int quantidadeUnidadesParaSair;

                // Se material tem embalagem múltipla e escolheu sair em unidades
                if (m.getQuantidadePorEmbalagem() > 1 && rbSairUnidades.isSelected()) {
                    // Sair em unidades - verificar se há estoque suficiente
                    int unidadesDisponiveis = m.calcularUnidadesTotais();
                    if (quantidadeInformada > unidadesDisponiveis) {
                        throw new Exception("Estoque insuficiente! Disponível: " + unidadesDisponiveis + " unidades.");
                    }
                    quantidadeUnidadesParaSair = quantidadeInformada;
                } else {
                    // Saída direta em embalagens - converter para unidades
                    quantidadeUnidadesParaSair = quantidadeInformada * m.getQuantidadePorEmbalagem();
                    int unidadesDisponiveis = m.calcularUnidadesTotais();
                    if (quantidadeUnidadesParaSair > unidadesDisponiveis) {
                        throw new Exception("Estoque insuficiente! Disponível: " + m.getEstoqueFisicoTotal() + " "
                                + m.getUnidade() + "(s).");
                    }
                }

                // Registrar saída
                Saida saida = new Saida();
                saida.setMaterialId(m.getId());
                saida.setDataSaida(dtData.getValue());
                saida.setQuantidade(quantidadeUnidadesParaSair);
                saida.setObservacao(txtObservacao.getText());
                if (AuthService.getUsuarioLogado() != null) {
                    saida.setUsuarioId(AuthService.getUsuarioLogado().getId());
                } else {
                    saida.setUsuarioId(1); // Fallback admin
                }

                boolean atingiuMinimo = estoqueService.registrarSaidaUnidades(saida, m.getQuantidadePorEmbalagem());

                String mensagem = "Saída registrada com sucesso!\n";
                if (m.getQuantidadePorEmbalagem() > 1) {
                    mensagem += "Retirado: " + quantidadeUnidadesParaSair + " unidades";
                }
                Alert alertSucesso = new Alert(Alert.AlertType.INFORMATION, mensagem);
                alertSucesso.show();

                // Verificar se atingiu estoque mínimo (ALERTA)
                if (atingiuMinimo) {
                    Alert alertMinimo = new Alert(Alert.AlertType.WARNING);
                    alertMinimo.setTitle("⚠️ ESTOQUE MÍNIMO");
                    alertMinimo.setHeaderText("Estoque Mínimo Atingido!");
                    alertMinimo.setContentText(
                            "O material:\n\n" +
                                    "\"" + m.getDescricao() + "\"\n\n" +
                                    "atingiu o nível de ESTOQUE MÍNIMO.\n\n" +
                                    "Considere incluí-lo no próximo Pedido de Compras.");
                    alertMinimo.showAndWait();
                }

                txtQtd.clear();
                txtObservacao.clear();
                // Atualizar saldos na tela
                Material materialAtualizado = materialDAO.buscarPorId(m.getId());
                materialSelecionado = materialAtualizado;
                atualizarSaldos(materialSelecionado);

            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Quantidade deve ser um número inteiro válido.");
                alert.show();
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage());
                alert.show();
            }
        });

        root.getChildren().addAll(lblTitulo, lblNota, grid);
        return root;
    }

    private void atualizarSaldos(Material m) {
        if (m != null) {
            // Exibir saldo com informação de embalagem
            if (m.getQuantidadePorEmbalagem() > 1) {
                lblSaldoFisico.setText(m.getEstoqueFisicoTotal() + " " + m.getUnidade() + "(s) (" +
                        m.calcularUnidadesTotais() + " unidades)");
            } else {
                lblSaldoFisico.setText(String.valueOf(m.getEstoqueFisicoTotal()));
            }
            lblSaldoEmpenho.setText(String.valueOf(m.getSaldoEmpenho()));

            // Destaque visual para estoque baixo
            if (m.isAbaixoDoMinimo()) {
                lblSaldoFisico.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                lblSaldoFisico.setStyle("-fx-text-fill: black;");
            }

            // Destaque visual para SQE esgotada
            if (m.isSQEEsgotada()) {
                lblSaldoEmpenho.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
            } else {
                lblSaldoEmpenho.setStyle("-fx-text-fill: black;");
            }
        }
    }
}