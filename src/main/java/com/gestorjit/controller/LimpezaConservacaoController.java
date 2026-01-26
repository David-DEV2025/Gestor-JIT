package com.gestorjit.controller;

import com.gestorjit.dao.FuncionarioDAO;
import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.limpeza.dao.AmbienteLimpezaDAO;
import com.gestorjit.limpeza.dao.ConsumoLimpezaDAO;
import com.gestorjit.limpeza.dao.EscalaItemLimpezaDAO;
import com.gestorjit.limpeza.dao.EscalaLimpezaDAO;
import com.gestorjit.limpeza.dao.ExecucaoLimpezaDAO;
import com.gestorjit.limpeza.dao.TarefaLimpezaDAO;
import com.gestorjit.limpeza.model.AmbienteLimpeza;
import com.gestorjit.limpeza.model.EscalaItemLimpeza;
import com.gestorjit.limpeza.model.EscalaLimpeza;
import com.gestorjit.limpeza.model.ExecucaoLimpeza;
import com.gestorjit.limpeza.model.RelatorioConsumoLinha;
import com.gestorjit.limpeza.model.RelatorioExecucaoResumo;
import com.gestorjit.limpeza.model.TarefaLimpeza;
import com.gestorjit.limpeza.service.LimpezaConsumoService;
import com.gestorjit.limpeza.service.LimpezaEscalaService;
import com.gestorjit.model.Funcionario;
import com.gestorjit.model.Material;
import com.gestorjit.service.AuthService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LimpezaConservacaoController {

    private final AmbienteLimpezaDAO ambienteDAO;
    private final TarefaLimpezaDAO tarefaDAO;
    private final EscalaLimpezaDAO escalaDAO;
    private final EscalaItemLimpezaDAO escalaItemDAO;
    private final ExecucaoLimpezaDAO execucaoDAO;
    private final ConsumoLimpezaDAO consumoDAO;
    private final MaterialDAO materialDAO;
    private final FuncionarioDAO funcionarioDAO;
    private final LimpezaEscalaService escalaService;
    private final LimpezaConsumoService consumoService;

    private TableView<AmbienteLimpeza> tbAmbientes;
    private TableView<TarefaLimpeza> tbTarefas;
    private TableView<EscalaItemLimpeza> tbEscalaItens;
    private TableView<ExecucaoLimpeza> tbExecucoes;

    private ComboBox<AmbienteLimpeza> cmbAmbienteTarefa;
    private ComboBox<TarefaLimpeza> cmbTarefaEscala;
    private ComboBox<Funcionario> cmbFuncionarioEscala;
    private ComboBox<Funcionario> cmbSubstitutoEscala;
    private ComboBox<EscalaLimpeza> cmbEscala;

    private ComboBox<TarefaLimpeza> cmbTarefaExecucao;
    private ComboBox<Funcionario> cmbExecutorExecucao;
    private ComboBox<Material> cmbMaterialExecucao;
    private Spinner<Integer> spQtdUnidadesExecucao;

    private ComboBox<Funcionario> cmbFiltroServidorRel;
    private ComboBox<AmbienteLimpeza> cmbFiltroAmbienteRel;
    private DatePicker dpInicioRel;
    private DatePicker dpFimRel;

    private Tab tabFluxograma;
    private DatePicker dpFluxogramaReferencia;
    private Spinner<Integer> spDiasPlanejamentoFluxograma;
    private Label lblResumoFluxograma;
    private VBox boxFluxogramaLinhas;

    public LimpezaConservacaoController() {
        this.ambienteDAO = new AmbienteLimpezaDAO();
        this.tarefaDAO = new TarefaLimpezaDAO();
        this.escalaDAO = new EscalaLimpezaDAO();
        this.escalaItemDAO = new EscalaItemLimpezaDAO();
        this.execucaoDAO = new ExecucaoLimpezaDAO();
        this.consumoDAO = new ConsumoLimpezaDAO();
        this.materialDAO = new MaterialDAO();
        this.funcionarioDAO = new FuncionarioDAO();
        this.escalaService = new LimpezaEscalaService();
        this.consumoService = new LimpezaConsumoService();
    }

    public Node getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Limpeza e Conservação");
        lblTitulo.getStyleClass().add("page-title");

        TabPane tabs = new TabPane();
        tabs.getTabs().add(criarTabAmbientes());
        tabs.getTabs().add(criarTabTarefas());
        tabs.getTabs().add(criarTabEscala());
        tabs.getTabs().add(criarTabExecucao());
        tabs.getTabs().add(criarTabFluxograma());
        tabs.getTabs().add(criarTabRelatorios());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        root.getChildren().addAll(lblTitulo, tabs);
        return root;
    }

    private Tab criarTabAmbientes() {
        Tab tab = new Tab("Ambientes");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("Código (ex: SL-231)");
        TextField txtDescricao = new TextField();
        txtDescricao.setPromptText("Descrição");
        TextField txtSetor = new TextField();
        txtSetor.setPromptText("Setor (opcional)");
        CheckBox chkAtivo = new CheckBox("Ativo");
        chkAtivo.setSelected(true);

        Button btnSalvar = new Button("Salvar");
        Button btnAtualizar = new Button("Atualizar Lista");

        tbAmbientes = new TableView<>();
        tbAmbientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<AmbienteLimpeza, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));

        TableColumn<AmbienteLimpeza, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        TableColumn<AmbienteLimpeza, String> colSetor = new TableColumn<>("Setor");
        colSetor.setCellValueFactory(new PropertyValueFactory<>("setor"));

        TableColumn<AmbienteLimpeza, Boolean> colAtivo = new TableColumn<>("Ativo");
        colAtivo.setCellValueFactory(new PropertyValueFactory<>("ativo"));

        tbAmbientes.getColumns().add(colCodigo);
        tbAmbientes.getColumns().add(colDesc);
        tbAmbientes.getColumns().add(colSetor);
        tbAmbientes.getColumns().add(colAtivo);

        tbAmbientes.getSelectionModel().selectedItemProperty().addListener((o, old, sel) -> {
            if (sel == null) {
                return;
            }
            txtCodigo.setText(sel.getCodigo());
            txtDescricao.setText(sel.getDescricao());
            txtSetor.setText(sel.getSetor());
            chkAtivo.setSelected(sel.isAtivo());
        });

        btnSalvar.setOnAction(e -> {
            try {
                if (txtCodigo.getText() == null || txtCodigo.getText().trim().isEmpty()) {
                    throw new Exception("Informe o código do ambiente.");
                }
                if (txtDescricao.getText() == null || txtDescricao.getText().trim().isEmpty()) {
                    throw new Exception("Informe a descrição do ambiente.");
                }

                AmbienteLimpeza sel = tbAmbientes.getSelectionModel().getSelectedItem();
                AmbienteLimpeza a = sel != null ? sel : new AmbienteLimpeza();
                a.setCodigo(txtCodigo.getText().trim());
                a.setDescricao(txtDescricao.getText().trim());
                a.setSetor(txtSetor.getText() != null ? txtSetor.getText().trim() : null);
                a.setAtivo(chkAtivo.isSelected());

                if (sel == null) {
                    ambienteDAO.salvar(a);
                } else {
                    ambienteDAO.atualizar(a);
                }
                limparCampos(txtCodigo, txtDescricao, txtSetor);
                chkAtivo.setSelected(true);
                tbAmbientes.getSelectionModel().clearSelection();
                carregarAmbientes();
                atualizarCombosAmbiente();
                atualizarFluxograma();
                new Alert(Alert.AlertType.INFORMATION, "Ambiente salvo com sucesso.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        btnAtualizar.setOnAction(e -> {
            carregarAmbientes();
            atualizarCombosAmbiente();
        });

        root.getChildren().addAll(
                new Label("Cadastro de Ambientes"),
                txtCodigo, txtDescricao, txtSetor, chkAtivo,
                new VBox(5, btnSalvar, btnAtualizar),
                tbAmbientes
        );

        carregarAmbientes();
        tab.setContent(root);
        return tab;
    }

    private Tab criarTabTarefas() {
        Tab tab = new Tab("Tarefas");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        cmbAmbienteTarefa = new ComboBox<>();
        cmbAmbienteTarefa.setPromptText("Ambiente");
        cmbAmbienteTarefa.setItems(FXCollections.observableArrayList(ambienteDAO.listarTodos()));

        TextField txtTipo = new TextField();
        txtTipo.setPromptText("Tipo (limpeza, conservação, reposição...)");

        Spinner<Integer> spFreq = new Spinner<>();
        spFreq.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));

        TextField txtTempo = new TextField();
        txtTempo.setPromptText("Tempo estimado (min) opcional");

        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observações operacionais");
        txtObs.setPrefRowCount(3);

        CheckBox chkAtivo = new CheckBox("Ativo");
        chkAtivo.setSelected(true);

        Button btnSalvar = new Button("Salvar");
        Button btnAtualizar = new Button("Atualizar Lista");

        tbTarefas = new TableView<>();
        tbTarefas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<TarefaLimpeza, String> colAmb = new TableColumn<>("Ambiente");
        colAmb.setCellValueFactory(new PropertyValueFactory<>("ambienteCodigo"));

        TableColumn<TarefaLimpeza, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));

        TableColumn<TarefaLimpeza, Integer> colFreq = new TableColumn<>("Frequência/dia");
        colFreq.setCellValueFactory(new PropertyValueFactory<>("frequenciaDiaria"));

        TableColumn<TarefaLimpeza, Integer> colTempo = new TableColumn<>("Tempo (min)");
        colTempo.setCellValueFactory(new PropertyValueFactory<>("tempoEstimadoMin"));

        TableColumn<TarefaLimpeza, Boolean> colAtivo = new TableColumn<>("Ativo");
        colAtivo.setCellValueFactory(new PropertyValueFactory<>("ativo"));

        tbTarefas.getColumns().add(colAmb);
        tbTarefas.getColumns().add(colTipo);
        tbTarefas.getColumns().add(colFreq);
        tbTarefas.getColumns().add(colTempo);
        tbTarefas.getColumns().add(colAtivo);

        tbTarefas.getSelectionModel().selectedItemProperty().addListener((o, old, sel) -> {
            if (sel == null) {
                return;
            }
            cmbAmbienteTarefa.getSelectionModel().select(
                    cmbAmbienteTarefa.getItems().stream().filter(a -> a.getId() == sel.getAmbienteId()).findFirst().orElse(null)
            );
            txtTipo.setText(sel.getTipo());
            spFreq.getValueFactory().setValue(sel.getFrequenciaDiaria());
            txtTempo.setText(sel.getTempoEstimadoMin() != null ? String.valueOf(sel.getTempoEstimadoMin()) : "");
            txtObs.setText(sel.getObservacoes());
            chkAtivo.setSelected(sel.isAtivo());
        });

        btnSalvar.setOnAction(e -> {
            try {
                if (cmbAmbienteTarefa.getValue() == null) {
                    throw new Exception("Selecione o ambiente.");
                }
                if (txtTipo.getText() == null || txtTipo.getText().trim().isEmpty()) {
                    throw new Exception("Informe o tipo da tarefa.");
                }

                Integer tempo = null;
                if (txtTempo.getText() != null && !txtTempo.getText().trim().isEmpty()) {
                    tempo = Integer.parseInt(txtTempo.getText().trim());
                }

                TarefaLimpeza sel = tbTarefas.getSelectionModel().getSelectedItem();
                TarefaLimpeza t = sel != null ? sel : new TarefaLimpeza();
                t.setAmbienteId(cmbAmbienteTarefa.getValue().getId());
                t.setTipo(txtTipo.getText().trim());
                t.setFrequenciaDiaria(spFreq.getValue());
                t.setTempoEstimadoMin(tempo);
                t.setObservacoes(txtObs.getText());
                t.setAtivo(chkAtivo.isSelected());

                if (sel == null) {
                    tarefaDAO.salvar(t);
                } else {
                    tarefaDAO.atualizar(t);
                }

                tbTarefas.getSelectionModel().clearSelection();
                limparCampos(txtTipo, txtTempo);
                txtObs.clear();
                chkAtivo.setSelected(true);
                carregarTarefas();
                atualizarCombosTarefas();
                atualizarFluxograma();
                new Alert(Alert.AlertType.INFORMATION, "Tarefa salva com sucesso.").show();
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Tempo estimado inválido.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        btnAtualizar.setOnAction(e -> {
            atualizarCombosAmbiente();
            carregarTarefas();
            atualizarCombosTarefas();
        });

        root.getChildren().addAll(
                new Label("Cadastro de Tarefas"),
                cmbAmbienteTarefa,
                txtTipo,
                new Label("Frequência diária:"),
                spFreq,
                txtTempo,
                txtObs,
                chkAtivo,
                new VBox(5, btnSalvar, btnAtualizar),
                tbTarefas
        );

        carregarTarefas();
        tab.setContent(root);
        return tab;
    }

    private Tab criarTabEscala() {
        Tab tab = new Tab("Escala");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        cmbEscala = new ComboBox<>();
        cmbEscala.setPromptText("Selecione a escala");
        cmbEscala.setItems(FXCollections.observableArrayList(escalaDAO.listarTodas()));

        DatePicker dpInicioEscala = new DatePicker(LocalDate.now());
        DatePicker dpFimEscala = new DatePicker();
        Button btnCriarEscala = new Button("Criar Escala");

        btnCriarEscala.setOnAction(e -> {
            try {
                Integer usuarioId = AuthService.getUsuarioLogado() != null ? AuthService.getUsuarioLogado().getId() : 1;
                int escalaId = escalaService.criarEscala(dpInicioEscala.getValue(), dpFimEscala.getValue(), usuarioId);
                atualizarCombosEscala();
                cmbEscala.getSelectionModel().select(
                        cmbEscala.getItems().stream().filter(s -> s.getId() == escalaId).findFirst().orElse(null)
                );
                carregarItensEscala();
                new Alert(Alert.AlertType.INFORMATION, "Escala criada com sucesso.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        cmbTarefaEscala = new ComboBox<>();
        cmbTarefaEscala.setPromptText("Tarefa");
        cmbTarefaEscala.setItems(FXCollections.observableArrayList(tarefaDAO.listarTodas()));

        cmbFuncionarioEscala = new ComboBox<>();
        cmbFuncionarioEscala.setPromptText("Servidor responsável");
        cmbFuncionarioEscala.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));

        cmbSubstitutoEscala = new ComboBox<>();
        cmbSubstitutoEscala.setPromptText("Substituto (opcional)");
        cmbSubstitutoEscala.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));

        DatePicker dpInicioVinculo = new DatePicker(LocalDate.now());
        DatePicker dpFimVinculo = new DatePicker();
        TextField txtObs = new TextField();
        txtObs.setPromptText("Observação (opcional)");

        Button btnAdicionar = new Button("Adicionar Item");
        Button btnDesativar = new Button("Desativar Selecionado");
        Button btnAtualizar = new Button("Atualizar");

        tbEscalaItens = new TableView<>();
        tbEscalaItens.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<EscalaItemLimpeza, String> colAmb = new TableColumn<>("Ambiente");
        colAmb.setCellValueFactory(new PropertyValueFactory<>("ambienteCodigo"));

        TableColumn<EscalaItemLimpeza, String> colTarefa = new TableColumn<>("Tarefa");
        colTarefa.setCellValueFactory(new PropertyValueFactory<>("tarefaTipo"));

        TableColumn<EscalaItemLimpeza, String> colResp = new TableColumn<>("Responsável");
        colResp.setCellValueFactory(new PropertyValueFactory<>("funcionarioNome"));

        TableColumn<EscalaItemLimpeza, String> colSub = new TableColumn<>("Substituto");
        colSub.setCellValueFactory(new PropertyValueFactory<>("substitutoFuncionarioNome"));

        TableColumn<EscalaItemLimpeza, LocalDate> colIni = new TableColumn<>("Início");
        colIni.setCellValueFactory(new PropertyValueFactory<>("dataInicio"));

        TableColumn<EscalaItemLimpeza, LocalDate> colFim = new TableColumn<>("Fim");
        colFim.setCellValueFactory(new PropertyValueFactory<>("dataFim"));

        TableColumn<EscalaItemLimpeza, Boolean> colAtivo = new TableColumn<>("Ativo");
        colAtivo.setCellValueFactory(new PropertyValueFactory<>("ativo"));

        tbEscalaItens.getColumns().add(colAmb);
        tbEscalaItens.getColumns().add(colTarefa);
        tbEscalaItens.getColumns().add(colResp);
        tbEscalaItens.getColumns().add(colSub);
        tbEscalaItens.getColumns().add(colIni);
        tbEscalaItens.getColumns().add(colFim);
        tbEscalaItens.getColumns().add(colAtivo);

        cmbEscala.setOnAction(e -> carregarItensEscala());

        btnAdicionar.setOnAction(e -> {
            try {
                if (cmbEscala.getValue() == null) {
                    throw new Exception("Selecione uma escala.");
                }
                if (cmbTarefaEscala.getValue() == null) {
                    throw new Exception("Selecione uma tarefa.");
                }
                if (cmbFuncionarioEscala.getValue() == null) {
                    throw new Exception("Selecione um responsável.");
                }

                EscalaItemLimpeza item = new EscalaItemLimpeza();
                item.setEscalaId(cmbEscala.getValue().getId());
                item.setTarefaId(cmbTarefaEscala.getValue().getId());
                item.setFuncionarioId(cmbFuncionarioEscala.getValue().getId());
                item.setDataInicio(dpInicioVinculo.getValue());
                item.setDataFim(dpFimVinculo.getValue());
                item.setSubstitutoFuncionarioId(cmbSubstitutoEscala.getValue() != null ? cmbSubstitutoEscala.getValue().getId() : null);
                item.setObservacao(txtObs.getText());

                Integer usuarioId = AuthService.getUsuarioLogado() != null ? AuthService.getUsuarioLogado().getId() : 1;
                escalaService.adicionarItem(item, usuarioId);
                carregarItensEscala();
                limparCampos(txtObs);
                cmbTarefaEscala.getSelectionModel().clearSelection();
                cmbFuncionarioEscala.getSelectionModel().clearSelection();
                cmbSubstitutoEscala.getSelectionModel().clearSelection();
                atualizarFluxograma();
                new Alert(Alert.AlertType.INFORMATION, "Item adicionado.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        btnDesativar.setOnAction(e -> {
            try {
                if (cmbEscala.getValue() == null) {
                    throw new Exception("Selecione uma escala.");
                }
                EscalaItemLimpeza sel = tbEscalaItens.getSelectionModel().getSelectedItem();
                if (sel == null) {
                    throw new Exception("Selecione um item da escala.");
                }
                Integer usuarioId = AuthService.getUsuarioLogado() != null ? AuthService.getUsuarioLogado().getId() : 1;
                escalaService.desativarItem(cmbEscala.getValue().getId(), sel.getId(), usuarioId, "Desativado via tela");
                carregarItensEscala();
                atualizarFluxograma();
                new Alert(Alert.AlertType.INFORMATION, "Item desativado.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        btnAtualizar.setOnAction(e -> {
            atualizarCombosEscala();
            atualizarCombosTarefas();
            atualizarCombosFuncionarios();
            carregarItensEscala();
        });

        root.getChildren().addAll(
                new Label("Escalas"),
                cmbEscala,
                new Label("Nova escala:"),
                dpInicioEscala,
                dpFimEscala,
                btnCriarEscala,
                new Label("Itens da escala:"),
                cmbTarefaEscala,
                cmbFuncionarioEscala,
                cmbSubstitutoEscala,
                dpInicioVinculo,
                dpFimVinculo,
                txtObs,
                new VBox(5, btnAdicionar, btnDesativar, btnAtualizar),
                tbEscalaItens
        );

        atualizarCombosEscala();
        tab.setContent(root);
        return tab;
    }

    private Tab criarTabExecucao() {
        Tab tab = new Tab("Execução e Consumo");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        cmbTarefaExecucao = new ComboBox<>();
        cmbTarefaExecucao.setPromptText("Tarefa executada");
        cmbTarefaExecucao.setItems(FXCollections.observableArrayList(tarefaDAO.listarTodas()));

        cmbExecutorExecucao = new ComboBox<>();
        cmbExecutorExecucao.setPromptText("Servidor executor");
        cmbExecutorExecucao.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));

        cmbMaterialExecucao = new ComboBox<>();
        cmbMaterialExecucao.setPromptText("Material consumido");
        cmbMaterialExecucao.setItems(FXCollections.observableArrayList(materialDAO.listarTodos()));

        spQtdUnidadesExecucao = new Spinner<>();
        spQtdUnidadesExecucao.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100000, 1));

        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observação (opcional)");
        txtObs.setPrefRowCount(3);

        TextArea txtDiv = new TextArea();
        txtDiv.setPromptText("Divergência previsto x realizado (opcional)");
        txtDiv.setPrefRowCount(2);

        Button btnRegistrar = new Button("Registrar Execução");
        Button btnEstornar = new Button("Estornar Selecionada");
        Button btnAtualizar = new Button("Atualizar");

        tbExecucoes = new TableView<>();
        tbExecucoes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ExecucaoLimpeza, String> colData = new TableColumn<>("Data/Hora");
        colData.setCellValueFactory(cell -> {
            LocalDateTime dt = cell.getValue().getDataHora();
            String s = dt != null ? dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
            return new javafx.beans.property.SimpleStringProperty(s);
        });

        TableColumn<ExecucaoLimpeza, String> colAmb = new TableColumn<>("Ambiente");
        colAmb.setCellValueFactory(new PropertyValueFactory<>("ambienteCodigo"));

        TableColumn<ExecucaoLimpeza, String> colTarefa = new TableColumn<>("Tarefa");
        colTarefa.setCellValueFactory(new PropertyValueFactory<>("tarefaTipo"));

        TableColumn<ExecucaoLimpeza, String> colExec = new TableColumn<>("Executor");
        colExec.setCellValueFactory(new PropertyValueFactory<>("executorNome"));

        tbExecucoes.getColumns().add(colData);
        tbExecucoes.getColumns().add(colAmb);
        tbExecucoes.getColumns().add(colTarefa);
        tbExecucoes.getColumns().add(colExec);

        btnRegistrar.setOnAction(e -> {
            try {
                if (cmbTarefaExecucao.getValue() == null) {
                    throw new Exception("Selecione a tarefa.");
                }
                if (cmbExecutorExecucao.getValue() == null) {
                    throw new Exception("Selecione o servidor executor.");
                }
                if (cmbMaterialExecucao.getValue() == null) {
                    throw new Exception("Selecione o material.");
                }

                TarefaLimpeza tarefa = cmbTarefaExecucao.getValue();
                Funcionario executor = cmbExecutorExecucao.getValue();
                Material material = cmbMaterialExecucao.getValue();

                ExecucaoLimpeza ex = new ExecucaoLimpeza();
                ex.setTarefaId(tarefa.getId());
                ex.setAmbienteId(tarefa.getAmbienteId());
                ex.setExecutorFuncionarioId(executor.getId());
                ex.setDataHora(LocalDateTime.now());
                ex.setObservacao(txtObs.getText());
                ex.setDivergencia(txtDiv.getText());
                Integer usuarioId = AuthService.getUsuarioLogado() != null ? AuthService.getUsuarioLogado().getId() : 1;
                ex.setUsuarioId(usuarioId);

                consumoService.registrarExecucaoComConsumo(ex, material.getId(), spQtdUnidadesExecucao.getValue());
                carregarExecucoesRecentes();
                atualizarFluxograma();
                txtObs.clear();
                txtDiv.clear();
                new Alert(Alert.AlertType.INFORMATION, "Execução registrada e consumo lançado no estoque.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        btnEstornar.setOnAction(e -> {
            try {
                ExecucaoLimpeza sel = tbExecucoes.getSelectionModel().getSelectedItem();
                if (sel == null) {
                    throw new Exception("Selecione uma execução na lista.");
                }

                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirmar estorno");
                confirm.setHeaderText("Estornar execução selecionada?");
                confirm.setContentText("Isso estorna o consumo no estoque e remove a execução.");

                if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                    return;
                }

                consumoService.estornarExecucao(sel.getId());
                carregarExecucoesRecentes();
                atualizarFluxograma();
                new Alert(Alert.AlertType.INFORMATION, "Execução estornada com sucesso.").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
            }
        });

        btnAtualizar.setOnAction(e -> {
            atualizarCombosTarefas();
            atualizarCombosFuncionarios();
            atualizarCombosMateriais();
            carregarExecucoesRecentes();
        });

        root.getChildren().addAll(
                new Label("Registrar execução com consumo de material"),
                cmbTarefaExecucao,
                cmbExecutorExecucao,
                cmbMaterialExecucao,
                new Label("Quantidade (unidades):"),
                spQtdUnidadesExecucao,
                txtObs,
                txtDiv,
                new VBox(5, btnRegistrar, btnEstornar, btnAtualizar),
                new Label("Execuções recentes"),
                tbExecucoes
        );

        carregarExecucoesRecentes();
        tab.setContent(root);
        return tab;
    }

    private Tab criarTabFluxograma() {
        tabFluxograma = new Tab("Fluxograma");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        dpFluxogramaReferencia = new DatePicker(LocalDate.now());

        spDiasPlanejamentoFluxograma = new Spinner<>();
        spDiasPlanejamentoFluxograma.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 60, 7));

        Button btnAtualizar = new Button("Atualizar");

        HBox filtros = new HBox(10,
                new Label("Data de referência:"),
                dpFluxogramaReferencia,
                new Label("Dias de planejamento:"),
                spDiasPlanejamentoFluxograma,
                btnAtualizar
        );

        lblResumoFluxograma = new Label();

        GridPane cabecalho = criarCabecalhoFluxograma();

        boxFluxogramaLinhas = new VBox(10);

        VBox conteudo = new VBox(10, cabecalho, boxFluxogramaLinhas);
        ScrollPane scroll = new ScrollPane(conteudo);
        scroll.setFitToWidth(true);

        dpFluxogramaReferencia.valueProperty().addListener((o, old, v) -> atualizarFluxograma());
        spDiasPlanejamentoFluxograma.valueProperty().addListener((o, old, v) -> atualizarFluxograma());
        btnAtualizar.setOnAction(e -> atualizarFluxograma());
        tabFluxograma.setOnSelectionChanged(e -> {
            if (tabFluxograma.isSelected()) {
                atualizarFluxograma();
            }
        });

        root.getChildren().addAll(
                new Label("Kanban (visão de fluxo) por servidor"),
                filtros,
                lblResumoFluxograma,
                scroll
        );

        atualizarFluxograma();
        tabFluxograma.setContent(root);
        return tabFluxograma;
    }

    private Tab criarTabRelatorios() {
        Tab tab = new Tab("Relatórios");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        dpInicioRel = new DatePicker(LocalDate.now().minusDays(30));
        dpFimRel = new DatePicker(LocalDate.now());

        cmbFiltroServidorRel = new ComboBox<>();
        cmbFiltroServidorRel.setPromptText("Servidor (opcional)");
        cmbFiltroServidorRel.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));

        cmbFiltroAmbienteRel = new ComboBox<>();
        cmbFiltroAmbienteRel.setPromptText("Ambiente (opcional)");
        cmbFiltroAmbienteRel.setItems(FXCollections.observableArrayList(ambienteDAO.listarTodos()));

        Button btnCSVConsumo = new Button("Exportar CSV - Consumo");
        Button btnCSVExec = new Button("Exportar CSV - Execuções vs Planejadas");
        Button btnAtualizar = new Button("Atualizar");

        btnCSVConsumo.setOnAction(e -> exportarConsumoCSV());
        btnCSVExec.setOnAction(e -> exportarExecucoesPlanejadasCSV());
        btnAtualizar.setOnAction(e -> {
            atualizarCombosAmbiente();
            atualizarCombosFuncionarios();
            cmbFiltroServidorRel.setItems(FXCollections.observableArrayList(funcionarioDAO.listarTodos()));
            cmbFiltroAmbienteRel.setItems(FXCollections.observableArrayList(ambienteDAO.listarTodos()));
        });

        root.getChildren().addAll(
                new Label("Filtros"),
                new Label("Início:"), dpInicioRel,
                new Label("Fim:"), dpFimRel,
                cmbFiltroServidorRel,
                cmbFiltroAmbienteRel,
                new VBox(5, btnCSVConsumo, btnCSVExec, btnAtualizar)
        );

        tab.setContent(root);
        return tab;
    }

    private void exportarConsumoCSV() {
        try {
            LocalDate inicio = dpInicioRel.getValue();
            LocalDate fim = dpFimRel.getValue();
            if (inicio == null || fim == null) {
                throw new Exception("Informe o período.");
            }
            Integer funcionarioId = cmbFiltroServidorRel.getValue() != null ? cmbFiltroServidorRel.getValue().getId() : null;
            Integer ambienteId = cmbFiltroAmbienteRel.getValue() != null ? cmbFiltroAmbienteRel.getValue().getId() : null;

            List<RelatorioConsumoLinha> linhas = consumoDAO.relatorioConsumo(inicio, fim, funcionarioId, ambienteId);
            if (linhas.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Nenhum registro encontrado para os filtros.").show();
                return;
            }

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Salvar CSV - Consumo de Materiais (Limpeza)");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
            fileChooser.setInitialFileName("limpeza_consumo_" + inicio + "_a_" + fim + ".csv");
            File file = fileChooser.showSaveDialog(null);
            if (file == null) {
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("data_hora;servidor;ambiente;tarefa;material_codigo;material_descricao;quantidade_unidades;valor_unitario_estimado;valor_total_estimado\n");
            for (RelatorioConsumoLinha r : linhas) {
                sb.append(s(r.getDataHora())).append(";")
                        .append(s(r.getServidor())).append(";")
                        .append(s(r.getAmbiente())).append(";")
                        .append(s(r.getTarefa())).append(";")
                        .append(s(r.getMaterialCodigo())).append(";")
                        .append(s(r.getMaterialDescricao())).append(";")
                        .append(r.getQuantidadeUnidades()).append(";")
                        .append(String.valueOf(r.getValorUnitarioEstimado()).replace('.', ',')).append(";")
                        .append(String.valueOf(r.getValorTotalEstimado()).replace('.', ','))
                        .append("\n");
            }

            Files.writeString(file.toPath(), sb.toString(), StandardCharsets.UTF_8);
            new Alert(Alert.AlertType.INFORMATION, "CSV gerado em: " + file.getAbsolutePath()).show();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
        }
    }

    private void exportarExecucoesPlanejadasCSV() {
        try {
            LocalDate inicio = dpInicioRel.getValue();
            LocalDate fim = dpFimRel.getValue();
            if (inicio == null || fim == null) {
                throw new Exception("Informe o período.");
            }
            Integer ambienteId = cmbFiltroAmbienteRel.getValue() != null ? cmbFiltroAmbienteRel.getValue().getId() : null;
            List<RelatorioExecucaoResumo> linhas = execucaoDAO.relatorioExecutadasVsPlanejadas(inicio, fim, ambienteId);
            if (linhas.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Nenhum registro encontrado para os filtros.").show();
                return;
            }

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Salvar CSV - Execuções vs Planejadas (Limpeza)");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
            fileChooser.setInitialFileName("limpeza_execucoes_planejadas_" + inicio + "_a_" + fim + ".csv");
            File file = fileChooser.showSaveDialog(null);
            if (file == null) {
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("ambiente;tarefa;planejadas;executadas\n");
            for (RelatorioExecucaoResumo r : linhas) {
                sb.append(s(r.getAmbiente())).append(";")
                        .append(s(r.getTarefa())).append(";")
                        .append(r.getPlanejadas()).append(";")
                        .append(r.getExecutadas())
                        .append("\n");
            }

            Files.writeString(file.toPath(), sb.toString(), StandardCharsets.UTF_8);
            new Alert(Alert.AlertType.INFORMATION, "CSV gerado em: " + file.getAbsolutePath()).show();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage()).show();
        }
    }

    private void carregarAmbientes() {
        if (tbAmbientes == null) {
            return;
        }
        tbAmbientes.setItems(FXCollections.observableArrayList(ambienteDAO.listarTodos()));
    }

    private void carregarTarefas() {
        if (tbTarefas == null) {
            return;
        }
        tbTarefas.setItems(FXCollections.observableArrayList(tarefaDAO.listarTodas()));
    }

    private void atualizarCombosAmbiente() {
        List<AmbienteLimpeza> lista = ambienteDAO.listarTodos();
        if (cmbAmbienteTarefa != null) {
            cmbAmbienteTarefa.setItems(FXCollections.observableArrayList(lista));
        }
        if (cmbFiltroAmbienteRel != null) {
            cmbFiltroAmbienteRel.setItems(FXCollections.observableArrayList(lista));
        }
    }

    private void atualizarCombosTarefas() {
        List<TarefaLimpeza> lista = tarefaDAO.listarTodas();
        if (cmbTarefaEscala != null) {
            cmbTarefaEscala.setItems(FXCollections.observableArrayList(lista));
        }
        if (cmbTarefaExecucao != null) {
            cmbTarefaExecucao.setItems(FXCollections.observableArrayList(lista));
        }
    }

    private void atualizarCombosFuncionarios() {
        List<Funcionario> lista = funcionarioDAO.listarTodos();
        if (cmbFuncionarioEscala != null) {
            cmbFuncionarioEscala.setItems(FXCollections.observableArrayList(lista));
        }
        if (cmbSubstitutoEscala != null) {
            cmbSubstitutoEscala.setItems(FXCollections.observableArrayList(lista));
        }
        if (cmbExecutorExecucao != null) {
            cmbExecutorExecucao.setItems(FXCollections.observableArrayList(lista));
        }
        if (cmbFiltroServidorRel != null) {
            cmbFiltroServidorRel.setItems(FXCollections.observableArrayList(lista));
        }
    }

    private void atualizarCombosMateriais() {
        List<Material> lista = materialDAO.listarTodos();
        if (cmbMaterialExecucao != null) {
            cmbMaterialExecucao.setItems(FXCollections.observableArrayList(lista));
        }
    }

    private void atualizarCombosEscala() {
        List<EscalaLimpeza> lista = escalaDAO.listarTodas();
        if (cmbEscala != null) {
            cmbEscala.setItems(FXCollections.observableArrayList(lista));
        }
    }

    private void carregarItensEscala() {
        if (tbEscalaItens == null) {
            return;
        }
        if (cmbEscala == null || cmbEscala.getValue() == null) {
            tbEscalaItens.setItems(FXCollections.observableArrayList());
            return;
        }
        tbEscalaItens.setItems(FXCollections.observableArrayList(escalaItemDAO.listarPorEscala(cmbEscala.getValue().getId())));
    }

    private void carregarExecucoesRecentes() {
        if (tbExecucoes == null) {
            return;
        }
        LocalDate hoje = LocalDate.now();
        tbExecucoes.setItems(FXCollections.observableArrayList(execucaoDAO.listarEntre(hoje.minusDays(30), hoje, null, null)));
    }

    private enum FluxoStatus {
        PLANEJADO("Planejado"),
        EM_ANDAMENTO("Em andamento"),
        CONCLUIDO("Concluído");

        private final String titulo;

        FluxoStatus(String titulo) {
            this.titulo = titulo;
        }

        public String getTitulo() {
            return titulo;
        }
    }

    private static class FluxoLinhaServidor {
        private final int funcionarioId;
        private final String funcionarioNome;
        private final List<EscalaItemLimpeza> planejado = new ArrayList<>();
        private final List<EscalaItemLimpeza> emAndamento = new ArrayList<>();
        private final List<EscalaItemLimpeza> concluido = new ArrayList<>();

        private FluxoLinhaServidor(int funcionarioId, String funcionarioNome) {
            this.funcionarioId = funcionarioId;
            this.funcionarioNome = funcionarioNome;
        }

        public List<EscalaItemLimpeza> get(FluxoStatus status) {
            if (status == FluxoStatus.PLANEJADO) {
                return planejado;
            }
            if (status == FluxoStatus.CONCLUIDO) {
                return concluido;
            }
            return emAndamento;
        }
    }

    private void atualizarFluxograma() {
        if (boxFluxogramaLinhas == null || dpFluxogramaReferencia == null || spDiasPlanejamentoFluxograma == null || lblResumoFluxograma == null) {
            return;
        }

        LocalDate referencia = dpFluxogramaReferencia.getValue() != null ? dpFluxogramaReferencia.getValue() : LocalDate.now();
        Integer diasPlanejamento = spDiasPlanejamentoFluxograma.getValue() != null ? spDiasPlanejamentoFluxograma.getValue() : 0;
        LocalDate fimPlanejamento = referencia.plusDays(diasPlanejamento);

        List<EscalaItemLimpeza> itens = escalaItemDAO.listarAtivosPorPeriodo(referencia, fimPlanejamento);
        List<ExecucaoLimpeza> execucoesDia = execucaoDAO.listarEntre(referencia, referencia, null, null);

        Map<String, ExecucaoLimpeza> execucaoPorChave = new HashMap<>();
        for (ExecucaoLimpeza ex : execucoesDia) {
            execucaoPorChave.put(chaveExecucao(ex.getTarefaId(), ex.getExecutorFuncionarioId()), ex);
        }

        Map<Integer, FluxoLinhaServidor> porServidor = new HashMap<>();
        for (EscalaItemLimpeza item : itens) {
            int servidorId = item.getFuncionarioId();
            FluxoLinhaServidor linha = porServidor.computeIfAbsent(servidorId, id -> new FluxoLinhaServidor(id, item.getFuncionarioNome()));

            FluxoStatus status = classificarStatusFluxo(item, referencia, execucaoPorChave);
            linha.get(status).add(item);
        }

        List<FluxoLinhaServidor> linhas = new ArrayList<>(porServidor.values());
        linhas.sort(Comparator.comparing(l -> l.funcionarioNome != null ? l.funcionarioNome : ""));

        int total = 0;
        int totalPlanejado = 0;
        int totalEmAndamento = 0;
        int totalConcluido = 0;

        boxFluxogramaLinhas.getChildren().clear();
        if (linhas.isEmpty()) {
            lblResumoFluxograma.setText("Nenhuma tarefa encontrada para a referência e horizonte informados.");
            return;
        }

        for (FluxoLinhaServidor linha : linhas) {
            ordenarItensFluxo(linha.planejado);
            ordenarItensFluxo(linha.emAndamento);
            ordenarItensFluxo(linha.concluido);

            totalPlanejado += linha.planejado.size();
            totalEmAndamento += linha.emAndamento.size();
            totalConcluido += linha.concluido.size();
            total += linha.planejado.size() + linha.emAndamento.size() + linha.concluido.size();

            boxFluxogramaLinhas.getChildren().add(criarLinhaFluxogramaServidor(linha, execucaoPorChave));
        }

        lblResumoFluxograma.setText(
                "Referência: " + formatarData(referencia) +
                        " | Planejamento até: " + formatarData(fimPlanejamento) +
                        " | Total: " + total +
                        " (Planejado: " + totalPlanejado +
                        ", Em andamento: " + totalEmAndamento +
                        ", Concluído: " + totalConcluido + ")"
        );
    }

    private void ordenarItensFluxo(List<EscalaItemLimpeza> itens) {
        itens.sort(Comparator
                .comparing((EscalaItemLimpeza i) -> i.getAmbienteCodigo() != null ? i.getAmbienteCodigo() : "")
                .thenComparing(i -> i.getTarefaTipo() != null ? i.getTarefaTipo() : "")
        );
    }

    private FluxoStatus classificarStatusFluxo(EscalaItemLimpeza item, LocalDate referencia, Map<String, ExecucaoLimpeza> execucaoPorChave) {
        if (item.getDataInicio() != null && item.getDataInicio().isAfter(referencia)) {
            return FluxoStatus.PLANEJADO;
        }

        String chaveResponsavel = chaveExecucao(item.getTarefaId(), item.getFuncionarioId());
        if (execucaoPorChave.containsKey(chaveResponsavel)) {
            return FluxoStatus.CONCLUIDO;
        }

        if (item.getSubstitutoFuncionarioId() != null) {
            String chaveSubstituto = chaveExecucao(item.getTarefaId(), item.getSubstitutoFuncionarioId());
            if (execucaoPorChave.containsKey(chaveSubstituto)) {
                return FluxoStatus.CONCLUIDO;
            }
        }

        return FluxoStatus.EM_ANDAMENTO;
    }

    private GridPane criarCabecalhoFluxograma() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        aplicarColunasFluxograma(grid);

        Label lServidor = new Label("Servidor");
        Label lPlanejado = new Label(FluxoStatus.PLANEJADO.getTitulo());
        Label lAndamento = new Label(FluxoStatus.EM_ANDAMENTO.getTitulo());
        Label lConcluido = new Label(FluxoStatus.CONCLUIDO.getTitulo());

        grid.add(lServidor, 0, 0);
        grid.add(lPlanejado, 1, 0);
        grid.add(lAndamento, 2, 0);
        grid.add(lConcluido, 3, 0);
        return grid;
    }

    private Node criarLinhaFluxogramaServidor(FluxoLinhaServidor linha, Map<String, ExecucaoLimpeza> execucaoPorChave) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        aplicarColunasFluxograma(grid);

        Label lblServidor = new Label(linha.funcionarioNome != null ? linha.funcionarioNome : ("Servidor " + linha.funcionarioId));

        VBox colPlanejado = criarColunaFluxograma(linha, FluxoStatus.PLANEJADO, execucaoPorChave);
        VBox colAndamento = criarColunaFluxograma(linha, FluxoStatus.EM_ANDAMENTO, execucaoPorChave);
        VBox colConcluido = criarColunaFluxograma(linha, FluxoStatus.CONCLUIDO, execucaoPorChave);

        grid.add(lblServidor, 0, 0);
        grid.add(colPlanejado, 1, 0);
        grid.add(colAndamento, 2, 0);
        grid.add(colConcluido, 3, 0);

        return grid;
    }

    private VBox criarColunaFluxograma(FluxoLinhaServidor linha, FluxoStatus status, Map<String, ExecucaoLimpeza> execucaoPorChave) {
        VBox box = new VBox(6);
        box.setStyle("-fx-border-color: #d0d0d0; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 8;");

        List<EscalaItemLimpeza> itens = linha.get(status);
        if (itens.isEmpty()) {
            Label vazio = new Label("-");
            vazio.setStyle("-fx-text-fill: #777777;");
            box.getChildren().add(vazio);
            return box;
        }

        for (EscalaItemLimpeza item : itens) {
            ExecucaoLimpeza exec = localizarExecucaoDoItem(item, linha.funcionarioId, execucaoPorChave);
            box.getChildren().add(criarCardFluxograma(item, status, exec));
        }
        return box;
    }

    private Node criarCardFluxograma(EscalaItemLimpeza item, FluxoStatus status, ExecucaoLimpeza execucao) {
        VBox card = new VBox(2);
        card.setStyle("-fx-background-color: #f6f6f6; -fx-border-color: #cfcfcf; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 6;");

        String titulo = (item.getAmbienteCodigo() != null ? item.getAmbienteCodigo() : "") +
                " — " +
                (item.getTarefaTipo() != null ? item.getTarefaTipo() : "");
        Label lblTitulo = new Label(titulo.trim());

        List<Label> detalhes = new ArrayList<>();
        if (item.getSubstitutoFuncionarioNome() != null && !item.getSubstitutoFuncionarioNome().trim().isEmpty()) {
            detalhes.add(new Label("Substituto: " + item.getSubstitutoFuncionarioNome().trim()));
        }
        if (item.getDataInicio() != null) {
            String periodo = item.getDataInicio().toString();
            if (item.getDataFim() != null) {
                periodo = periodo + " a " + item.getDataFim();
            }
            detalhes.add(new Label("Vigência: " + periodo));
        }
        if (item.getObservacao() != null && !item.getObservacao().trim().isEmpty()) {
            detalhes.add(new Label(item.getObservacao().trim()));
        }
        if (status == FluxoStatus.CONCLUIDO && execucao != null && execucao.getExecutorNome() != null && !execucao.getExecutorNome().trim().isEmpty()) {
            detalhes.add(new Label("Executado por: " + execucao.getExecutorNome().trim()));
        }

        card.getChildren().add(lblTitulo);
        for (Label d : detalhes) {
            d.setStyle("-fx-text-fill: #555555;");
            card.getChildren().add(d);
        }
        return card;
    }

    private void aplicarColunasFluxograma(GridPane grid) {
        ColumnConstraints colServidor = new ColumnConstraints();
        colServidor.setMinWidth(160);
        colServidor.setPrefWidth(220);
        colServidor.setHgrow(Priority.NEVER);

        ColumnConstraints colKanban1 = new ColumnConstraints();
        colKanban1.setHgrow(Priority.ALWAYS);
        colKanban1.setMinWidth(220);

        ColumnConstraints colKanban2 = new ColumnConstraints();
        colKanban2.setHgrow(Priority.ALWAYS);
        colKanban2.setMinWidth(220);

        ColumnConstraints colKanban3 = new ColumnConstraints();
        colKanban3.setHgrow(Priority.ALWAYS);
        colKanban3.setMinWidth(220);

        grid.getColumnConstraints().setAll(colServidor, colKanban1, colKanban2, colKanban3);
    }

    private String chaveExecucao(int tarefaId, int funcionarioId) {
        return tarefaId + ":" + funcionarioId;
    }

    private ExecucaoLimpeza localizarExecucaoDoItem(EscalaItemLimpeza item, int funcionarioId, Map<String, ExecucaoLimpeza> execucaoPorChave) {
        ExecucaoLimpeza exec = execucaoPorChave.get(chaveExecucao(item.getTarefaId(), funcionarioId));
        if (exec != null) {
            return exec;
        }
        if (item.getSubstitutoFuncionarioId() != null) {
            return execucaoPorChave.get(chaveExecucao(item.getTarefaId(), item.getSubstitutoFuncionarioId()));
        }
        return null;
    }

    private String formatarData(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private void limparCampos(TextField... campos) {
        for (TextField t : campos) {
            if (t != null) {
                t.clear();
            }
        }
    }

    private String s(String v) {
        if (v == null) {
            return "";
        }
        return v.replace("\n", " ").replace("\r", " ").replace(";", ",");
    }
}
