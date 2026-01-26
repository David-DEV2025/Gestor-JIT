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
import javafx.print.PrinterJob;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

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
        tabPane.getTabs().add(new Tab("Registrar Entrada (Compra)", criarAbaEntrada()));
        tabPane.getTabs().add(new Tab("Baixa por Desperdício", criarAbaBaixa()));

        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabPane;
    }

    private Node criarAbaEntrada() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label secCompraTitulo = new Label("Registrar Entrada (Compra) de Ferramenta");
        secCompraTitulo.getStyleClass().add("page-title");

        GridPane compraGrid = new GridPane();
        compraGrid.setHgap(15);
        compraGrid.setVgap(15);
        
        ComboBox<Ferramenta> cmbFerrCompra = new ComboBox<>();
        cmbFerrCompra.setConverter(new StringConverter<Ferramenta>() {
            @Override public String toString(Ferramenta f){ return f==null?null:f.getDescricao(); }
            @Override public Ferramenta fromString(String s){ return null; }
        });
        cmbFerrCompra.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas()));
        
        TextField txtQtdCompra = new TextField();
        txtQtdCompra.setPromptText("Quantidade");
        TextField txtValorCompra = new TextField();
        txtValorCompra.setPromptText("Valor Total (R$)");
        TextArea txtObsCompra = new TextArea();
        txtObsCompra.setPromptText("Observação (opcional)");
        txtObsCompra.setPrefRowCount(2);
        
        Button btnRegistrarCompra = new Button("Registrar Compra");
        
        // Tabela de Compras
        TableView<com.gestorjit.model.CompraFerramenta> tabelaCompras = new TableView<>();
        tabelaCompras.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabelaCompras, Priority.ALWAYS);

        TableColumn<com.gestorjit.model.CompraFerramenta, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataCompra().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        
        TableColumn<com.gestorjit.model.CompraFerramenta, Integer> colQtd = new TableColumn<>("Qtd");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        
        TableColumn<com.gestorjit.model.CompraFerramenta, Double> colValor = new TableColumn<>("Valor Total");
        colValor.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
        
        TableColumn<com.gestorjit.model.CompraFerramenta, String> colObs = new TableColumn<>("Obs");
        colObs.setCellValueFactory(new PropertyValueFactory<>("observacao"));
        
        tabelaCompras.getColumns().addAll(java.util.Arrays.asList(colData, colQtd, colValor, colObs));
        
        try {
            tabelaCompras.setItems(FXCollections.observableArrayList(new com.gestorjit.dao.CompraFerramentaDAO().listarTodas()));
        } catch(Exception ignored){}

        btnRegistrarCompra.setOnAction(e -> {
            try {
                Ferramenta fSel = cmbFerrCompra.getValue();
                if(fSel == null) throw new Exception("Selecione a ferramenta.");
                int qtd = Integer.parseInt(txtQtdCompra.getText());
                double valor = txtValorCompra.getText().isEmpty()?0.0:Double.parseDouble(txtValorCompra.getText().replace(",", "."));
                
                ferramentaService.registrarCompraFerramenta(fSel.getId(), qtd, valor, txtObsCompra.getText());
                
                new Alert(Alert.AlertType.INFORMATION, "Entrada por compra registrada!").show();
                txtQtdCompra.clear(); txtValorCompra.clear(); txtObsCompra.clear();
                cmbFerrCompra.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas()));
                
                // Atualizar lista de compras
                try {
                    tabelaCompras.setItems(FXCollections.observableArrayList(new com.gestorjit.dao.CompraFerramentaDAO().listarTodas()));
                } catch(Exception ex){}
                atualizarTabelas(); // Atualiza outras abas se necessário
                
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        compraGrid.addRow(0, new Label("Ferramenta:"), cmbFerrCompra);
        compraGrid.addRow(1, new Label("Quantidade:"), txtQtdCompra);
        compraGrid.addRow(2, new Label("Valor Total (R$):"), txtValorCompra);
        compraGrid.addRow(3, new Label("Observações:"), txtObsCompra);
        compraGrid.add(btnRegistrarCompra, 1, 4);

        root.getChildren().addAll(secCompraTitulo, compraGrid, new Label("Histórico de Entradas:"), tabelaCompras);
        return root;
    }

    private Node criarAbaBaixa() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        Label titulo = new Label("Baixa de Ferramentas por Desperdício");
        titulo.getStyleClass().add("page-title");

        GridPane grid = new GridPane();
        grid.setHgap(15); grid.setVgap(15);
        
        ComboBox<Ferramenta> cmbFerr = new ComboBox<>();
        cmbFerr.setConverter(new StringConverter<Ferramenta>() {
            @Override public String toString(Ferramenta f){ return f==null?null:f.getDescricao(); }
            @Override public Ferramenta fromString(String s){ return null; }
        });
        cmbFerr.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas()));
        cmbFerr.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(cmbFerr, Priority.ALWAYS);

        ComboBox<Funcionario> cmbFunc = new ComboBox<>();
        cmbFunc.setConverter(new StringConverter<Funcionario>() {
            @Override public String toString(Funcionario f){ return f==null?null:f.getNome(); }
            @Override public Funcionario fromString(String s){ return null; }
        });
        cmbFunc.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));
        cmbFunc.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(cmbFunc, Priority.ALWAYS);

        TextField txtQtd = new TextField(); txtQtd.setPromptText("Quantidade");
        txtQtd.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(txtQtd, Priority.ALWAYS);

        ToggleGroup motivos = new ToggleGroup();
        RadioButton rbDesgaste = new RadioButton("Desgaste normal");
        RadioButton rbMalUso = new RadioButton("Mal uso");
        rbDesgaste.setToggleGroup(motivos); rbMalUso.setToggleGroup(motivos); rbDesgaste.setSelected(true);
        
        TextArea txtObs = new TextArea(); txtObs.setPromptText("Observações"); txtObs.setPrefRowCount(2);
        Button btnBaixar = new Button("Registrar Baixa");
        
        btnBaixar.setOnAction(e -> {
            try {
                Ferramenta fSel = cmbFerr.getValue();
                int funcId = cmbFunc.getValue()!=null?cmbFunc.getValue().getId():0;
                int qtd = Integer.parseInt(txtQtd.getText());
                String motivo = rbMalUso.isSelected() ? "MAL_USO" : "DESGASTE_NORMAL";
                ferramentaService.registrarBaixaFerramenta(fSel.getId(), funcId, qtd, motivo, txtObs.getText());
                new Alert(Alert.AlertType.INFORMATION, "Baixa registrada!").show();
                txtQtd.clear(); txtObs.clear(); rbDesgaste.setSelected(true);
                cmbFerr.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas()));
                atualizarTabelas();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });
        
        grid.addRow(0, new Label("Ferramenta:"), cmbFerr);
        grid.addRow(1, new Label("Funcionário (responsável):"), cmbFunc);
        grid.addRow(2, new Label("Quantidade:"), txtQtd);
        HBox motivoBox = new HBox(15, rbDesgaste, rbMalUso);
        grid.addRow(3, new Label("Motivo:"), motivoBox);
        grid.addRow(4, new Label("Observações:"), txtObs);
        grid.add(btnBaixar, 1, 5);
        root.getChildren().addAll(titulo, grid);

        // Tabela
        TableView<com.gestorjit.model.BaixaFerramenta> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setEditable(true);

        TableColumn<com.gestorjit.model.BaixaFerramenta, Boolean> colSelect = new TableColumn<>("");
        colSelect.setPrefWidth(40);
        colSelect.setMaxWidth(40);
        colSelect.setCellValueFactory(cell -> cell.getValue().selecionadoProperty());
        colSelect.setCellFactory(CheckBoxTableCell.forTableColumn(colSelect));
        colSelect.setEditable(true);

        TableColumn<com.gestorjit.model.BaixaFerramenta, String> cData = new TableColumn<>("Data");
        cData.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getDataBaixa().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        
        TableColumn<com.gestorjit.model.BaixaFerramenta, Integer> cQtd = new TableColumn<>("Qtd");
        cQtd.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("quantidade"));
        
        TableColumn<com.gestorjit.model.BaixaFerramenta, String> cMotivo = new TableColumn<>("Motivo");
        cMotivo.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("motivo"));
        
        table.getColumns().addAll(java.util.Arrays.asList(colSelect, cData, cQtd, cMotivo));
        table.setItems(javafx.collections.FXCollections.observableArrayList(new com.gestorjit.dao.BaixaFerramentaDAO().listarTodas()));

        // Controles de Impressão
        HBox printBox = new HBox(15);
        printBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        ComboBox<String> cmbPrintMotivo = new ComboBox<>();
        cmbPrintMotivo.setItems(FXCollections.observableArrayList("Todos", "Desgaste normal", "Mal uso"));
        cmbPrintMotivo.setValue("Todos");
        
        CheckBox chkPrintSelected = new CheckBox("Imprimir Apenas Selecionados");
        
        Button btnPrint = new Button("Imprimir");
        btnPrint.setOnAction(e -> {
            try {
                java.util.List<com.gestorjit.model.BaixaFerramenta> todos = table.getItems();
                java.util.List<com.gestorjit.model.BaixaFerramenta> filtrados = todos.stream()
                    .filter(b -> {
                        if (chkPrintSelected.isSelected() && !b.isSelecionado()) return false;
                        String m = cmbPrintMotivo.getValue();
                        if (m.equals("Todos")) return true;
                        if (m.equals("Desgaste normal") && "DESGASTE_NORMAL".equals(b.getMotivo())) return true;
                        if (m.equals("Mal uso") && "MAL_USO".equals(b.getMotivo())) return true;
                        return false;
                    })
                    .collect(Collectors.toList());

                if (filtrados.isEmpty()) {
                    new Alert(Alert.AlertType.WARNING, "Nenhum registro encontrado para os filtros selecionados.").show();
                    return;
                }

                String base = System.getenv("LOCALAPPDATA"); if (base == null || base.isEmpty()) base = System.getProperty("user.home");
                String caminho = base + "\\GestorJIT\\logs\\baixas_ferramentas_" + System.currentTimeMillis() + ".pdf";
                
                com.gestorjit.util.ReportGenerators.gerarRelatorioBaixasFerramentasFiltrado(caminho, filtrados);
                new Alert(Alert.AlertType.INFORMATION, "PDF gerado em: " + caminho).show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });
        
        printBox.getChildren().addAll(new Label("Filtro Impressão:"), cmbPrintMotivo, chkPrintSelected, btnPrint);

        root.getChildren().addAll(new Label("Registros de Baixa"), table, printBox);
        return root;
    }

    private Node criarAbaEmprestimo() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Controle de Empréstimos (Bens e Ferramentas)");
        lblTitulo.getStyleClass().add("page-title");
        // lblTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        // Campos
        ComboBox<Ferramenta> cmbFerramenta = new ComboBox<>();
        cmbFerramenta.setPrefWidth(500); // Aumentado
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
        cmbFuncionario.setPrefWidth(500); // Aumentado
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
        Button btnImpTermo = new Button("Imprimir Requisição / Termo");
        btnImpTermo.setVisible(false);
        btnImpTermo.setOnAction(e -> imprimirTermoPrevia(cmbFerramenta.getValue(), cmbFuncionario.getValue()));
        
        chkTermo.selectedProperty().addListener((obs, oldV, newV) -> btnImpTermo.setVisible(newV));

        HBox boxTermo = new HBox(10, chkTermo, btnImpTermo);
        
        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observações...");
        txtObs.setPrefRowCount(2);

        Button btnEmprestar = new Button("Registrar Saída");
        btnEmprestar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");

        grid.addRow(0, new Label("Ferramenta:"), cmbFerramenta);
        grid.addRow(1, new Label("Funcionário:"), cmbFuncionario);
        grid.add(boxTermo, 1, 2);
        grid.addRow(3, new Label("Observações:"), txtObs);
        grid.add(btnEmprestar, 1, 4);

        // Tabela de Empréstimos Ativos
        tabelaEmprestimos = new TableView<>();
        tabelaEmprestimos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaEmprestimos.setEditable(true);
        VBox.setVgrow(tabelaEmprestimos, Priority.ALWAYS);

        TableColumn<RequisicaoFerramenta, Boolean> colSel = new TableColumn<>("");
        colSel.setPrefWidth(60);
        // colSel.setMaxWidth(40); // Removido para permitir visibilidade
        colSel.setCellValueFactory(cell -> cell.getValue().selecionadoProperty());
        colSel.setCellFactory(CheckBoxTableCell.forTableColumn(colSel));
        
        TableColumn<RequisicaoFerramenta, String> colData = new TableColumn<>("Data Retirada");
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDataRetirada().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        colData.setStyle("-fx-alignment: CENTER;");

        TableColumn<RequisicaoFerramenta, String> colFerramenta = new TableColumn<>("Ferramenta");
        colFerramenta.setCellValueFactory(new PropertyValueFactory<>("ferramentaNome"));
        colFerramenta.setStyle("-fx-alignment: CENTER;");

        TableColumn<RequisicaoFerramenta, String> colFunc = new TableColumn<>("Funcionário");
        colFunc.setCellValueFactory(new PropertyValueFactory<>("funcionarioNome"));
        colFunc.setStyle("-fx-alignment: CENTER;");

        TableColumn<RequisicaoFerramenta, Void> colAcao = new TableColumn<>("Devolução");
        colAcao.setStyle("-fx-alignment: CENTER;");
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

        tabelaEmprestimos.getColumns().addAll(java.util.Arrays.asList(colSel, colData, colFerramenta, colFunc, colAcao));

        // Botões de Relatório
        Button btnSelTodos = new Button("Selecionar Todos");
        btnSelTodos.setOnAction(e -> {
            boolean val = !tabelaEmprestimos.getItems().isEmpty() && !tabelaEmprestimos.getItems().get(0).isSelecionado();
            tabelaEmprestimos.getItems().forEach(i -> i.setSelecionado(val));
            tabelaEmprestimos.refresh();
        });
        
        MenuButton btnImprimir = new MenuButton("Imprimir Relatórios");
        MenuItem miSel = new MenuItem("Imprimir Selecionados");
        miSel.setOnAction(e -> imprimirRelatorio(tabelaEmprestimos.getItems().stream().filter(RequisicaoFerramenta::isSelecionado).collect(Collectors.toList()), "RELATÓRIO DE SAÍDAS - SELECIONADOS"));
        
        MenuItem miFerr = new MenuItem("Relação de Saídas de Ferramentas");
        miFerr.setOnAction(e -> imprimirRelatorio(tabelaEmprestimos.getItems().stream().filter(r -> !r.isFerramentaBP()).collect(Collectors.toList()), "RELAÇÃO DE SAÍDAS DE FERRAMENTAS"));
        
        MenuItem miBP = new MenuItem("Relação de Saídas de Bem Patrimonial");
        miBP.setOnAction(e -> imprimirRelatorio(tabelaEmprestimos.getItems().stream().filter(RequisicaoFerramenta::isFerramentaBP).collect(Collectors.toList()), "RELAÇÃO DE SAÍDAS DE BEM PATRIMONIAL"));
        
        btnImprimir.getItems().addAll(miSel, miFerr, miBP);
        
        HBox botoesRel = new HBox(10, btnSelTodos, btnImprimir);

        btnEmprestar.setOnAction(e -> {
            try {
                if (cmbFerramenta.getValue() == null)
                    throw new Exception("Selecione a ferramenta.");
                if (cmbFuncionario.getValue() == null)
                    throw new Exception("Selecione o funcionário.");
                if (!chkTermo.isSelected())
                    throw new Exception("O termo deve ser aceito.");
                if (cmbFerramenta.getValue().getQuantidadeDisponivel() <= 0) {
                    new Alert(Alert.AlertType.ERROR, "Saldo insuficiente. Operação não permitida.").show();
                    return;
                }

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
                cmbFerramenta.setItems(FXCollections.observableArrayList(ferramentaService.listarFerramentas())); 

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        atualizarTabelas();
        root.getChildren().addAll(lblTitulo, grid, new Label("Empréstimos Ativos:"), botoesRel, tabelaEmprestimos);
        return root;
    }

    // Métodos de Impressão Auxiliares
    private void imprimirTermoPrevia(Ferramenta f, Funcionario func) {
        if(f == null || func == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione Ferramenta e Funcionário.").show();
            return;
        }
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
             VBox page = new VBox(20);
             page.setPadding(new Insets(50));
             
             adicionarCabecalho(page, "REQUISIÇÃO DE FERRAMENTA / BP");
             
             GridPane grid = new GridPane();
             grid.setHgap(10); grid.setVgap(10);
             grid.addRow(0, new Label("DATA:"), new Label(LocalDate.now().toString()));
             grid.addRow(1, new Label("FUNCIONÁRIO:"), new Label(func.getNome()));
             grid.addRow(2, new Label("MATRÍCULA:"), new Label(func.getMatricula()));
             grid.addRow(3, new Label("ITEM:"), new Label(f.getDescricao()));
             grid.addRow(4, new Label("CÓDIGO:"), new Label(f.getCodigo()));
             grid.addRow(5, new Label("TIPO:"), new Label(f.isBemPatrimonial() ? "BEM PATRIMONIAL" : "FERRAMENTA DE USO COMUM"));
             page.getChildren().add(grid);
             
             page.getChildren().add(new Separator());
             
             Label termo = new Label("TERMO DE RESPONSABILIDADE\n\n" +
                 "Declaro ter recebido o item acima discriminado em perfeito estado de conservação e funcionamento, " +
                 "assumindo total responsabilidade por sua guarda e utilização.\n" +
                 "Comprometo-me a devolvê-lo nas mesmas condições, ou comunicar imediatamente qualquer dano ou extravio, " +
                 "estando ciente de que poderei ser responsabilizado pelos prejuízos causados conforme normas internas.");
             termo.setWrapText(true);
             termo.setTextAlignment(javafx.scene.text.TextAlignment.JUSTIFY);
             page.getChildren().add(termo);
             
             VBox assinatura = new VBox(5);
             assinatura.setAlignment(javafx.geometry.Pos.CENTER);
             assinatura.setPadding(new Insets(100, 0, 0, 0));
             assinatura.getChildren().addAll(new Separator(), new Label(func.getNome()), new Label("Assinatura do Responsável"));
             assinatura.setMaxWidth(400);
             
             page.getChildren().add(assinatura);

             if(job.printPage(page)) job.endJob();
        }
    }

    private void imprimirRelatorio(java.util.List<RequisicaoFerramenta> lista, String tituloRel) {
        if(lista.isEmpty()) {
             new Alert(Alert.AlertType.WARNING, "Nenhum registro para imprimir.").show();
             return;
        }
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
             VBox page = new VBox(20);
             page.setPadding(new Insets(40));
             
             adicionarCabecalho(page, tituloRel);
             
             GridPane grid = new GridPane();
             grid.setHgap(10); grid.setVgap(5);
             grid.addRow(0, new Label("DATA"), new Label("FUNCIONÁRIO"), new Label("FERRAMENTA"), new Label("STATUS"));
             
             int row = 1;
             for(RequisicaoFerramenta r : lista) {
                 grid.addRow(row++, 
                     new Label(r.getDataRetirada().toString()),
                     new Label(r.getFuncionarioNome()),
                     new Label(r.getFerramentaNome()),
                     new Label(r.getStatus())
                 );
             }
             page.getChildren().add(grid);
             page.getChildren().add(new Separator());
             page.getChildren().add(new Label("Gerado em: " + java.time.LocalDateTime.now()));

             if(job.printPage(page)) job.endJob();
        }
    }

    private void adicionarCabecalho(VBox page, String tituloTexto) {
         HBox cabecalho = new HBox(20);
         cabecalho.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
         try {
             ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/images/logo.JIT.png")));
             logo.setFitHeight(50); logo.setPreserveRatio(true);
             cabecalho.getChildren().add(logo);
         } catch(Exception ignored){}
         
         VBox titulos = new VBox(5);
         Label lblEmpresa = new Label("GESTOR JIT - CONTROLE DE FERRAMENTAS");
         lblEmpresa.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
         Label lblDoc = new Label(tituloTexto);
         lblDoc.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-underline: true;");
         titulos.getChildren().addAll(lblEmpresa, lblDoc);
         cabecalho.getChildren().add(titulos);
         
         page.getChildren().addAll(cabecalho, new Separator());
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
        TableColumn<Ferramenta, Integer> colEmprestimos = new TableColumn<>("Empréstimos");
        colEmprestimos.setPrefWidth(100);
        colEmprestimos.setStyle("-fx-alignment: CENTER;");
        colEmprestimos.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.RequisicaoFerramentaDAO().contarPorFerramenta(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        TableColumn<Ferramenta, Integer> colDesperd = new TableColumn<>("Desperdícios");
        colDesperd.setPrefWidth(100);
        colDesperd.setStyle("-fx-alignment: CENTER;");
        colDesperd.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.BaixaFerramentaDAO().contarPorFerramenta(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        tabelaFerramentas.getColumns().addAll(java.util.Arrays.asList(colEmprestimos, colDesperd));

        // Coluna de ação (Editar)
        TableColumn<Ferramenta, Void> colAcao = new TableColumn<>("Ações");
        colAcao.setCellFactory(param -> new TableCell<Ferramenta, Void>() {
            private final Button btnEditar = new Button("Editar");
            {
                btnEditar.setOnAction(event -> {
                    Ferramenta ferramenta = getTableView().getItems().get(getIndex());
                    mostrarDialogoEditarFerramenta(ferramenta);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnEditar);
            }
        });
        tabelaFerramentas.getColumns().add(colAcao);
        
        Label titulo = new Label("Cadastro de Ferramentas");
        titulo.getStyleClass().add("page-title");
        
        root.getChildren().addAll(titulo, grid, new Label("Ferramentas cadastradas:"), tabelaFerramentas);
        atualizarTabelas();
        return root;
    }

    private void mostrarDialogoEditarFerramenta(Ferramenta ferramenta) {
        Dialog<Ferramenta> dialog = new Dialog<>();
        dialog.setTitle("Editar Ferramenta");
        dialog.setHeaderText("Altere os dados da ferramenta");
        dialog.setResizable(true);

        ButtonType btnSalvarType = new ButtonType("Salvar Alterações", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvarType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        TextField txtCodigo = new TextField(ferramenta.getCodigo());
        TextField txtDescricao = new TextField(ferramenta.getDescricao());
        CheckBox chkBemPatrimonial = new CheckBox("É Bem Patrimonial?");
        chkBemPatrimonial.setSelected(ferramenta.isBemPatrimonial());
        TextField txtBP = new TextField(ferramenta.getNumeroBP());
        txtBP.setPromptText("Número do BP");
        txtBP.setDisable(!ferramenta.isBemPatrimonial());
        TextField txtQtd = new TextField(String.valueOf(ferramenta.getQuantidadeTotal()));
        txtQtd.setPromptText("Quantidade Total");
        txtQtd.setDisable(ferramenta.isBemPatrimonial());

        chkBemPatrimonial.selectedProperty().addListener((obs, oldVal, newVal) -> {
            txtBP.setDisable(!newVal);
            txtQtd.setDisable(newVal);
            if (newVal) {
                txtQtd.setText("1");
            }
        });

        grid.addRow(0, new Label("Código:"), txtCodigo);
        grid.addRow(1, new Label("Descrição:"), txtDescricao);
        grid.add(chkBemPatrimonial, 1, 2);
        grid.addRow(3, new Label("Nº Patrimônio:"), txtBP);
        grid.addRow(4, new Label("Quantidade:"), txtQtd);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(400);
        dialog.getDialogPane().setMinHeight(300);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSalvarType) {
                try {
                    ferramenta.setCodigo(txtCodigo.getText());
                    ferramenta.setDescricao(txtDescricao.getText());
                    ferramenta.setBemPatrimonial(chkBemPatrimonial.isSelected());
                    ferramenta.setNumeroBP(txtBP.getText());
                    ferramenta.setQuantidadeTotal(Integer.parseInt(txtQtd.getText()));
                    // Status e quantidadeDisponivel não são editados aqui
                    return ferramenta;
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Valores inválidos!").show();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(f -> {
            try {
                ferramentaService.atualizarFerramenta(f);
                atualizarTabelas();
                new Alert(Alert.AlertType.INFORMATION, "Ferramenta atualizada com sucesso!").show();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Erro ao atualizar: " + e.getMessage()).show();
            }
        });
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