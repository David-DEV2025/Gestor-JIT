package com.gestorjit.controller;

import com.gestorjit.model.Ferramenta;
import com.gestorjit.service.FerramentaService;
import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Material;
import com.gestorjit.model.PedidoLiquidacao;
import com.gestorjit.service.AuthService;
import com.gestorjit.service.LiquidacaoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class LiquidacaoController {

    private final LiquidacaoService liquidacaoService;
    private final MaterialDAO materialDAO;
    private final FerramentaService ferramentaService; // Added
    private TableView<PedidoLiquidacao> tabela;
    private Label lblSaldoEmpenho;
    private Label lblSaldoFisico;

    public LiquidacaoController() {
        this.liquidacaoService = new LiquidacaoService();
        this.materialDAO = new MaterialDAO();
        this.ferramentaService = new FerramentaService(); // Init
    }

    public Node getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Liquidação de Empenho (Pedido de Aquisição)");
        lblTitulo.getStyleClass().add("page-title");
        // lblTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        
        // --- Formulário de Pedido ---
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        grid.setStyle("-fx-background-color: #f4f4f4; -fx-background-radius: 5;");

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

        lblSaldoEmpenho = new Label("-");
        lblSaldoFisico = new Label("-");

        cmbMaterial.setOnAction(e -> {
            Material m = cmbMaterial.getValue();
            if (m != null) {
                lblSaldoEmpenho.setText(String.valueOf(m.getSaldoEmpenho()));
                lblSaldoFisico.setText(String.valueOf(m.getEstoqueFisicoTotal()));
                if (m.isSQEEsgotada()) {
                    lblSaldoEmpenho.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                } else {
                    lblSaldoEmpenho.setStyle("-fx-text-fill: black;");
                }
            }
        });

        TextField txtQtd = new TextField();
        txtQtd.setPromptText("Qtd a Liquidar");

        CheckBox chkEntradaImediata = new CheckBox("Dar entrada no Estoque Físico IMEDIATAMENTE?");
        chkEntradaImediata.setSelected(false);
        
        CheckBox chkFerramenta = new CheckBox("É Ferramenta?");
        CheckBox chkBP = new CheckBox("É Bem Patrimonial?");
        
        Label lblHint = new Label("(Marque se o material JÁ ESTÁ fisicamente no almoxarifado)");
        lblHint.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");

        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observações...");
        txtObs.setPrefRowCount(2);

        Button btnSalvar = new Button("Gerar Pedido de Liquidação");
        btnSalvar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");

        grid.addRow(0, new Label("Material:"), cmbMaterial);
        grid.addRow(1, new Label("Saldo Quota (SQE):"), lblSaldoEmpenho);
        grid.addRow(2, new Label("Estoque Físico:"), lblSaldoFisico);
        grid.addRow(3, new Label("Quantidade:"), txtQtd);
        grid.add(chkEntradaImediata, 1, 4);
        grid.add(lblHint, 1, 5);
        grid.add(new HBox(10, chkFerramenta, chkBP), 1, 6);
        grid.addRow(7, new Label("Observação:"), txtObs);
        grid.add(btnSalvar, 1, 8);

        // --- Tabela de Pedidos Recentes ---
        tabela = new TableView<>();
        tabela.setEditable(true);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<PedidoLiquidacao, Boolean> colSelect = new TableColumn<>("");
        colSelect.setPrefWidth(60);
        // colSelect.setMaxWidth(28); // Removido para visibilidade
        colSelect.setCellValueFactory(cellData -> cellData.getValue().selecionadoProperty());
        colSelect.setCellFactory(CheckBoxTableCell.forTableColumn(colSelect));
        colSelect.setEditable(true);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        TableColumn<PedidoLiquidacao, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataPedido().format(dtf)));
        colData.setStyle("-fx-alignment: CENTER;");

        TableColumn<PedidoLiquidacao, Integer> colNumero = new TableColumn<>("Nº Liquidação");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroLiquidacao"));
        colNumero.setStyle("-fx-alignment: CENTER;");

        TableColumn<PedidoLiquidacao, String> colMaterial = new TableColumn<>("Material");
        colMaterial.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMaterialNome()));
        colMaterial.setStyle("-fx-alignment: CENTER-LEFT;");

        TableColumn<PedidoLiquidacao, Integer> colQtd = new TableColumn<>("Qtd");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colQtd.setStyle("-fx-alignment: CENTER;");

        TableColumn<PedidoLiquidacao, Void> colStatus = new TableColumn<>("Status");
        colStatus.setStyle("-fx-alignment: CENTER;");
        colStatus.setCellFactory(column -> new TableCell<PedidoLiquidacao, Void>() {
            private final Button btnReceber = new Button("Receber");
            private final Label lblStatus = new Label();
            private final HBox pane = new HBox(10, lblStatus, btnReceber);

            {
                btnReceber.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 10px;");
                btnReceber.setOnAction(event -> {
                    PedidoLiquidacao p = getTableView().getItems().get(getIndex());
                    confirmarRecebimento(p);
                });
                pane.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    PedidoLiquidacao p = getTableView().getItems().get(getIndex());
                    String status = p.getStatus();
                    lblStatus.setText(status);
                    
                    if ("PENDENTE".equals(status)) {
                        lblStatus.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                        btnReceber.setVisible(true);
                        if (!pane.getChildren().contains(btnReceber)) {
                            pane.getChildren().add(btnReceber);
                        }
                    } else if ("RECEBIDO".equals(status)) {
                        lblStatus.setStyle("-fx-text-fill: green;");
                        pane.getChildren().remove(btnReceber);
                    } else {
                        lblStatus.setStyle("");
                        pane.getChildren().remove(btnReceber);
                    }
                    setGraphic(pane);
                }
            }
        });

        tabela.getColumns().addAll(java.util.Arrays.asList(colSelect, colNumero, colData, colMaterial, colQtd, colStatus));

        // Ação Salvar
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

                PedidoLiquidacao p = new PedidoLiquidacao();
                p.setMaterialId(cmbMaterial.getValue().getId());
                p.setQuantidade(Integer.parseInt(txtQtd.getText()));
                p.setEntradaFisicaImediata(chkEntradaImediata.isSelected());
                p.setObservacao(txtObs.getText());
                if (AuthService.getUsuarioLogado() != null) {
                    p.setUsuarioId(AuthService.getUsuarioLogado().getId());
                } else {
                    p.setUsuarioId(1);
                }

                liquidacaoService.registrarPedido(p);
                
                // Se entrada imediata e for ferramenta, processar
                if (chkEntradaImediata.isSelected() && chkFerramenta.isSelected()) {
                    processarEntradaFerramenta(mat, p.getQuantidade(), 0.0, chkBP.isSelected()); // Valor 0.0 pois liquidação puxa de empenho, valor já definido na ata/empenho, aqui não temos fácil acesso ao unitário sem consulta extra.
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pedido de Liquidação gerado com sucesso!");
                alert.show();

                // Limpar campos
                txtQtd.clear();
                txtObs.clear();
                cmbMaterial.getSelectionModel().clearSelection();
                lblSaldoEmpenho.setText("-");
                lblSaldoFisico.setText("-");
                chkFerramenta.setSelected(false);
                chkBP.setSelected(false);

                atualizarTabela();

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Quantidade inválida.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        atualizarTabela();

        CheckBox chkTodos = new CheckBox("Selecionar Todos");
        chkTodos.setOnAction(e -> {
            boolean sel = chkTodos.isSelected();
            for (PedidoLiquidacao p : tabela.getItems()) {
                p.setSelecionado(sel);
            }
        });

        Button btnImprimir = new Button("Imprimir Selecionados");
        btnImprimir.setOnAction(e -> imprimirSelecionados());
        
        HBox botoes = new HBox(15, chkTodos, btnImprimir);
        botoes.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        root.getChildren().addAll(lblTitulo, grid, botoes, new Label("Pedidos Recentes:"), tabela);
        return root;
    }

    private void processarEntradaFerramenta(com.gestorjit.model.Material m, int qtd, double valorTotal, boolean isBP) {
        try {
            java.util.List<Ferramenta> ferramentas = ferramentaService.listarFerramentas();
            Ferramenta existente = null;
            String codigoMat = (m.getCodigo() == null) ? "" : m.getCodigo().trim();
            
            for (Ferramenta f : ferramentas) {
                String codigoFer = (f.getCodigo() == null) ? "" : f.getCodigo().trim();
                if (!codigoMat.isEmpty() && codigoMat.equalsIgnoreCase(codigoFer)) {
                    existente = f;
                    break;
                }
            }
            
            if (existente != null) {
                ferramentaService.registrarCompraFerramenta(existente.getId(), qtd, valorTotal, "Entrada via Liquidação de Empenho");
            } else {
                Ferramenta nova = new Ferramenta();
                nova.setCodigo(m.getCodigo());
                nova.setDescricao(m.getDescricao());
                nova.setBemPatrimonial(isBP);
                nova.setNumeroBP(isBP ? "PENDENTE" : "");
                nova.setQuantidadeTotal(qtd);
                nova.setQuantidadeDisponivel(qtd);
                nova.setStatus("DISPONIVEL");
                ferramentaService.cadastrarFerramenta(nova);
            }
        } catch (Exception e) {
            // Silently log or simple alert, as the main transaction succeeded
            System.err.println("Erro ao registrar ferramenta automática: " + e.getMessage());
        }
    }

    private void imprimirSelecionados() {
        List<PedidoLiquidacao> selecionados = tabela.getItems().stream()
                .filter(PedidoLiquidacao::isSelecionado)
                .collect(Collectors.toList());

        // Se nenhum marcado na checkbox, verificar se tem um selecionado na linha (comportamento fallback)
        if (selecionados.isEmpty()) {
            PedidoLiquidacao selectedItem = tabela.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                selecionados.add(selectedItem);
            }
        }

        if (selecionados.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Selecione pelo menos uma liquidação para imprimir.").show();
            return;
        }

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
            boolean sucesso = true;
            for (PedidoLiquidacao p : selecionados) {
                // Para garantir formatação correta, geramos o PDF temporário e usamos WebView para imprimir
                // ou criamos um Node JavaFX equivalente. 
                // Dado a complexidade do relatório PDF (com cabeçalhos, tabelas, etc.), 
                // a melhor forma de garantir fidelidade visual sem reescrever todo o layout em JavaFX Nodes
                // é gerar o PDF e imprimir via sistema operacional se possível, 
                // mas como o requisito é "abrir opções de impressão", o PrinterJob do JavaFX é o caminho.
                
                // Vamos criar uma visualização JavaFX simples para impressão direta
                Node viewImpressao = criarViewImpressao(p);
                if (!job.printPage(viewImpressao)) {
                    sucesso = false;
                    break;
                }
            }
            if (sucesso) {
                job.endJob();
            }
        }
    }

    private Node criarViewImpressao(PedidoLiquidacao p) {
        VBox pagina = new VBox(20);
        pagina.setPadding(new Insets(50)); // Margem padrão
        
        // Cabeçalho com Logo
        HBox cabecalho = new HBox(20);
        cabecalho.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        try {
            ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/images/logo.JIT.png")));
            logo.setFitHeight(60);
            logo.setPreserveRatio(true);
            cabecalho.getChildren().add(logo);
        } catch(Exception ignored){}
        
        VBox titulos = new VBox(5);
        Label lblEmpresa = new Label("GESTOR JIT - CONTROLE DE ESTOQUE");
        lblEmpresa.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label lblDoc = new Label("PEDIDO DE LIQUIDAÇÃO DE EMPENHO");
        lblDoc.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-underline: true;");
        titulos.getChildren().addAll(lblEmpresa, lblDoc);
        cabecalho.getChildren().add(titulos);

        // Corpo do Documento
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setStyle("-fx-font-size: 12px;");
        
        grid.addRow(0, new Label("NÚMERO DA LIQUIDAÇÃO:"), new Label(String.valueOf(p.getNumeroLiquidacao())));
        grid.addRow(1, new Label("DATA DO PEDIDO:"), new Label(p.getDataPedido().toString()));
        grid.addRow(2, new Label("MATERIAL:"), new Label(p.getMaterialNome() + " (Cód: " + p.getMaterialCodigo() + ")"));
        grid.addRow(3, new Label("QUANTIDADE:"), new Label(String.valueOf(p.getQuantidade())));
        grid.addRow(4, new Label("STATUS ATUAL:"), new Label(p.getStatus()));
        grid.addRow(5, new Label("OBSERVAÇÕES:"), new Label(p.getObservacao() == null || p.getObservacao().isEmpty() ? "Nenhuma" : p.getObservacao()));

        // Rodapé / Assinaturas
        VBox assinaturas = new VBox(60);
        assinaturas.setPadding(new Insets(80, 0, 0, 0));
        
        HBox linhaAss = new HBox(50);
        linhaAss.setAlignment(javafx.geometry.Pos.CENTER);
        
        VBox ass1 = new VBox(5);
        ass1.setAlignment(javafx.geometry.Pos.CENTER);
        ass1.getChildren().addAll(new Separator(), new Label("Responsável pela Liquidação"));
        ass1.setMinWidth(200);
        
        VBox ass2 = new VBox(5);
        ass2.setAlignment(javafx.geometry.Pos.CENTER);
        ass2.getChildren().addAll(new Separator(), new Label("Responsável pelo Recebimento"));
        ass2.setMinWidth(200);

        linhaAss.getChildren().addAll(ass1, ass2);
        assinaturas.getChildren().add(linhaAss);

        pagina.getChildren().addAll(cabecalho, new Separator(), grid, assinaturas);
        
        // Ajuste para A4
        pagina.setPrefWidth(595); 
        
        return pagina;
    }

    private void confirmarRecebimento(PedidoLiquidacao p) {
        try {
            liquidacaoService.confirmarRecebimento(p);
            new Alert(Alert.AlertType.INFORMATION, "Recebimento confirmado! Estoque físico atualizado.").show();
            atualizarTabela();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erro: " + e.getMessage()).show();
        }
    }

    private void atualizarTabela() {
        List<PedidoLiquidacao> lista = liquidacaoService.listarTodos();
        tabela.setItems(FXCollections.observableArrayList(lista));
    }
}