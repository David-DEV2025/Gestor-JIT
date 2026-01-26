package com.gestorjit.controller;

import com.gestorjit.dao.AnotacaoDAO;
import com.gestorjit.model.Anotacao;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.control.SplitPane;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BlocoNotasController {

    private final AnotacaoDAO anotacaoDAO;
    private TextArea txtAnotacoes;
    private DatePicker datePicker;
    private TextField txtDataHoraLembrete;
    private CheckBox chkLembreteAtivo;
    private Anotacao anotacaoAtual;

    public BlocoNotasController() {
        this.anotacaoDAO = new AnotacaoDAO();
    }

    public Node getView() {
        // Layout Principal: SplitPane (Lista à esquerda, Editor à direita)
        SplitPane splitPane = new SplitPane();

        // --- Lado Esquerdo: Lista de Lembretes Ativos ---
        VBox leftPane = new VBox(10);
        leftPane.setPadding(new Insets(10));
        leftPane.setMinWidth(250);
        leftPane.setMaxWidth(300);

        Label lblLista = new Label("⏰ Lembretes Ativos");
        lblLista.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        ListView<Anotacao> listView = new ListView<>();
        VBox.setVgrow(listView, Priority.ALWAYS);
        listView.setCellFactory(param -> new ListCell<Anotacao>() {
            @Override
            protected void updateItem(Anotacao item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    String dataLemb = "Sem Data";
                    try {
                        if (item.getDataLembrete() != null) {
                            LocalDateTime ldt = LocalDateTime.parse(item.getDataLembrete());
                            dataLemb = ldt.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
                        }
                    } catch (Exception e) {}
                    
                    VBox box = new VBox(2);
                    Label lData = new Label("📅 " + dataLemb);
                    lData.setStyle("-fx-font-weight: bold; -fx-text-fill: #004488;");
                    Label lTexto = new Label(item.getTexto().length() > 30 ? item.getTexto().substring(0, 30) + "..." : item.getTexto());
                    lTexto.setStyle("-fx-text-fill: #555;");
                    box.getChildren().addAll(lData, lTexto);
                    setGraphic(box);
                }
            }
        });

        // Carregar lista inicial
        atualizarListaLembretes(listView);

        // Ao clicar, carregar
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                try {
                    datePicker.setValue(LocalDate.parse(newVal.getData()));
                } catch (Exception e) {}
            }
        });

        Button btnAtualizarLista = new Button("🔄 Atualizar Lista");
        btnAtualizarLista.setMaxWidth(Double.MAX_VALUE);
        btnAtualizarLista.setOnAction(e -> atualizarListaLembretes(listView));

        leftPane.getChildren().addAll(lblLista, listView, btnAtualizarLista);

        // --- Lado Direito: Editor ---
        VBox rightPane = new VBox(20);
        rightPane.setPadding(new Insets(20));

        Label lblTitulo = new Label("Bloco de Notas / Agenda");
        lblTitulo.getStyleClass().add("page-title");

        // Seleção de Data
        HBox dateBox = new HBox(10);
        dateBox.setAlignment(Pos.CENTER_LEFT);
        datePicker = new DatePicker(LocalDate.now());
        dateBox.getChildren().addAll(new Label("📅 Selecione a Data:"), datePicker);

        // Área de Texto
        txtAnotacoes = new TextArea();
        txtAnotacoes.setPromptText("Escreva suas anotações aqui...");
        txtAnotacoes.setWrapText(true);
        VBox.setVgrow(txtAnotacoes, Priority.ALWAYS);

        // Configuração de Lembrete
        HBox alarmBox = new HBox(15);
        alarmBox.setAlignment(Pos.CENTER_LEFT);
        alarmBox.setStyle("-fx-background-color: #f0f8ff; -fx-padding: 10; -fx-background-radius: 5; -fx-border-color: #b0c4de; -fx-border-radius: 5;");

        Label lblSino = new Label("🔔 Avise-me em:");
        lblSino.setStyle("-fx-font-weight: bold;");

        txtDataHoraLembrete = new TextField();
        txtDataHoraLembrete.setPromptText("dd/MM/yyyy HH:mm");
        txtDataHoraLembrete.setPrefWidth(150);

        chkLembreteAtivo = new CheckBox("Ativar Alarme");

        CheckBox chkConcluido = new CheckBox("Marcar como Concluído");
        chkConcluido.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal && anotacaoAtual != null) {
                // Se marcar como concluído, desativa o lembrete
                anotacaoAtual.setLembreteAtivo(false);
                chkLembreteAtivo.setSelected(false);
                if (anotacaoAtual.getId() > 0) {
                    anotacaoDAO.atualizar(anotacaoAtual);
                }
            }
        });

        alarmBox.getChildren().addAll(lblSino, txtDataHoraLembrete, chkLembreteAtivo, chkConcluido);

        // Botões
        Button btnSalvar = new Button("Salvar Anotação");
        btnSalvar.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSalvar.setOnAction(e -> {
            salvarAnotacao();
            atualizarListaLembretes(listView);
        });

        HBox buttonBox = new HBox(btnSalvar);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        rightPane.getChildren().addAll(lblTitulo, dateBox, txtAnotacoes, alarmBox, buttonBox);

        // Listeners
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> carregarAnotacao(newVal));

        // Carregar dados iniciais
        carregarAnotacao(LocalDate.now());

        splitPane.getItems().addAll(leftPane, rightPane);
        splitPane.setDividerPositions(0.25);

        return splitPane;
    }

    private void atualizarListaLembretes(ListView<Anotacao> listView) {
        listView.getItems().setAll(anotacaoDAO.listarLembretesAtivos());
    }

    private void carregarAnotacao(LocalDate data) {
        if (data == null) return;
        anotacaoAtual = anotacaoDAO.buscarPorData(data.toString());

        if (anotacaoAtual != null) {
            txtAnotacoes.setText(anotacaoAtual.getTexto());
            if (anotacaoAtual.getDataLembrete() != null && !anotacaoAtual.getDataLembrete().isEmpty()) {
                try {
                    LocalDateTime ldt = LocalDateTime.parse(anotacaoAtual.getDataLembrete());
                    txtDataHoraLembrete.setText(ldt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                } catch (Exception e) {
                    txtDataHoraLembrete.setText("");
                }
            } else {
                txtDataHoraLembrete.setText("");
            }
            chkLembreteAtivo.setSelected(anotacaoAtual.isLembreteAtivo());
        } else {
            // Nova anotação para esta data
            anotacaoAtual = new Anotacao();
            anotacaoAtual.setData(data.toString());
            txtAnotacoes.clear();
            txtDataHoraLembrete.clear();
            chkLembreteAtivo.setSelected(false);
        }
    }

    private void salvarAnotacao() {
        if (datePicker.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione uma data!").show();
            return;
        }

        anotacaoAtual.setData(datePicker.getValue().toString());
        anotacaoAtual.setTexto(txtAnotacoes.getText());

        // Processar data do lembrete
        String dataHoraStr = txtDataHoraLembrete.getText();
        if (dataHoraStr != null && !dataHoraStr.trim().isEmpty()) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(dataHoraStr, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                anotacaoAtual.setDataLembrete(ldt.toString()); // Salva ISO-8601
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Formato de data/hora inválido! Use dd/MM/yyyy HH:mm").show();
                return;
            }
        } else {
            anotacaoAtual.setDataLembrete(null);
        }

        anotacaoAtual.setLembreteAtivo(chkLembreteAtivo.isSelected());

        if (anotacaoAtual.getId() > 0) {
            anotacaoDAO.atualizar(anotacaoAtual);
        } else {
            anotacaoDAO.salvar(anotacaoAtual);
            // Recarregar para pegar o ID gerado (simplificado: busca de novo)
            carregarAnotacao(datePicker.getValue());
        }

        new Alert(Alert.AlertType.INFORMATION, "Anotação salva com sucesso!").show();
    }
}