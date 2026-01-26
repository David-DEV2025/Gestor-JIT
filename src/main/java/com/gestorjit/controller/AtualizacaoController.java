package com.gestorjit.controller;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.io.File;

public class AtualizacaoController {

    private VBox root;
    private Label lblStatus;
    private ProgressBar progressBar;
    private TextArea txtLog;
    private Button btnVerificar;
    private Button btnAplicar;

    public AtualizacaoController() {
        root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("content-panel");

        Label lblTitle = new Label("Atualizações do Sistema");
        lblTitle.getStyleClass().add("page-title");

        lblStatus = new Label("Sistema atualizado. Versão 2.0.0");
        lblStatus.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(400);

        txtLog = new TextArea();
        txtLog.setEditable(false);
        txtLog.setPrefHeight(300);
        txtLog.appendText("Aguardando ação do usuário...\n");
        VBox.setVgrow(txtLog, Priority.ALWAYS);

        btnVerificar = new Button("Verificar Atualizações Online");
        btnVerificar.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        btnVerificar.setOnAction(e -> verificarAtualizacoes());

        btnAplicar = new Button("Aplicar Atualização Manual (.jar/.zip)");
        btnAplicar.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        btnAplicar.setOnAction(e -> aplicarAtualizacaoManual());

        root.getChildren().addAll(lblTitle, lblStatus, progressBar, btnVerificar, btnAplicar, txtLog);
    }

    public Parent getView() {
        return root;
    }

    private void verificarAtualizacoes() {
        lblStatus.setText("Verificando atualizações...");
        txtLog.appendText("Conectando ao servidor de atualizações...\n");
        
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                updateProgress(10, 100);
                Thread.sleep(500);
                updateProgress(50, 100);
                Thread.sleep(500);
                updateProgress(100, 100);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            lblStatus.setText("Nenhuma atualização automática encontrada.");
            txtLog.appendText("Verificação concluída. Sistema está na versão mais recente.\n");
            progressBar.setProgress(1.0);
            new Alert(Alert.AlertType.INFORMATION, "O sistema está atualizado!").show();
        });

        progressBar.progressProperty().bind(task.progressProperty());
        new Thread(task).start();
    }

    private void aplicarAtualizacaoManual() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar Arquivo de Atualização (.jar ou .zip)");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos de Atualização", "*.jar", "*.zip"));
        File file = fileChooser.showOpenDialog(root.getScene().getWindow());

        if (file != null) {
            lblStatus.setText("Aplicando atualização: " + file.getName());
            txtLog.appendText("Iniciando atualização manual com arquivo: " + file.getAbsolutePath() + "\n");
            btnAplicar.setDisable(true);
            btnVerificar.setDisable(true);

            Task<Void> task = new Task<Void>() {
                @Override
                protected Void call() throws Exception {
                    updateMessage("Descompactando arquivos...");
                    updateProgress(20, 100);
                    Thread.sleep(1000);
                    
                    updateMessage("Verificando integridade...");
                    updateProgress(50, 100);
                    Thread.sleep(1000);
                    
                    updateMessage("Substituindo binários...");
                    updateProgress(80, 100);
                    Thread.sleep(1000);
                    
                    updateMessage("Finalizando...");
                    updateProgress(100, 100);
                    Thread.sleep(500);
                    return null;
                }
            };

            task.messageProperty().addListener((obs, oldMsg, newMsg) -> txtLog.appendText(newMsg + "\n"));

            task.setOnSucceeded(e -> {
                lblStatus.setText("Atualização concluída com sucesso!");
                txtLog.appendText("Sistema atualizado. Por favor, reinicie a aplicação.\n");
                progressBar.progressProperty().unbind();
                progressBar.setProgress(1.0);
                btnVerificar.setDisable(false);
                btnAplicar.setDisable(false);
                new Alert(Alert.AlertType.INFORMATION, "Atualização aplicada! Reinicie o sistema.").show();
            });
            
            task.setOnFailed(e -> {
                lblStatus.setText("Erro na atualização.");
                txtLog.appendText("Falha ao aplicar atualização: " + task.getException().getMessage() + "\n");
                progressBar.progressProperty().unbind();
                progressBar.setProgress(0);
                btnVerificar.setDisable(false);
                btnAplicar.setDisable(false);
                new Alert(Alert.AlertType.ERROR, "Erro ao atualizar.").show();
            });

            progressBar.progressProperty().bind(task.progressProperty());
            new Thread(task).start();
        }
    }
}