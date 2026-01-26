package com.gestorjit.controller;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.FerramentaDAO;
import com.gestorjit.dao.FuncionarioDAO;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;

import java.util.List;

public class StatusPanelsController {

    public Node getView() {
        TabPane tabs = new TabPane();
        tabs.getTabs().add(new Tab("Empenho", painelEmpenho()));
        tabs.getTabs().add(new Tab("Ferramentas", painelFerramentas()));
        tabs.getTabs().add(new Tab("Funcionários", painelFuncionarios()));
        tabs.getTabs().add(new Tab("Estoque Físico", painelEstoque()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabs;
    }

    private Node painelEmpenho() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(15));
        Label hdr = new Label("Empenho — em estoque e liquidados por item");
        hdr.getStyleClass().add("page-title");
        // hdr.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        TableView<com.gestorjit.model.Material> table = new TableView<>();
        table.getColumns().add(col("Código", "codigo"));
        table.getColumns().add(col("Descrição", "descricao"));
        table.getColumns().add(colInt("Saldo Empenho", "saldoEmpenho"));
        table.getColumns().add(colInt("Estoque Físico", "estoqueFisicoTotal"));
        
        TableColumn<com.gestorjit.model.Material, Integer> colSaidas = new TableColumn<>("Saídas");
        colSaidas.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.SaidaDAO().contarPorMaterial(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        table.getColumns().add(colSaidas);

        TableColumn<com.gestorjit.model.Material, Integer> colBaixas = new TableColumn<>("Baixa por Desperdício");
        colBaixas.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.SaidaDesperdicioDAO().contarPorMaterial(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        table.getColumns().add(colBaixas);

        MaterialDAO dao = new MaterialDAO();
        List<com.gestorjit.model.Material> lista = dao.listarTodos();
        table.setItems(FXCollections.observableArrayList(lista));
        pane.setTop(hdr);
        pane.setCenter(table);
        pane.setStyle("-fx-background-color: linear-gradient(to bottom, #FFFFFF 50%, #ECECEC 50%);");
        return pane;
    }

    private Node painelFerramentas() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(15));
        Label hdr = new Label("Ferramentas — disponível, em uso, baixas");
        hdr.getStyleClass().add("page-title");
        // hdr.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        TableView<com.gestorjit.model.Ferramenta> table = new TableView<>();
        table.getColumns().add(col("Código", "codigo"));
        table.getColumns().add(col("Descrição", "descricao"));
        table.getColumns().add(colInt("Total", "quantidadeTotal"));
        table.getColumns().add(colInt("Disponível", "quantidadeDisponivel"));
        
        TableColumn<com.gestorjit.model.Ferramenta, Integer> colEmprestimos = new TableColumn<>("Empréstimos");
        colEmprestimos.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.RequisicaoFerramentaDAO().contarPorFerramenta(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        table.getColumns().add(colEmprestimos);

        TableColumn<com.gestorjit.model.Ferramenta, Integer> colDesperdicio = new TableColumn<>("Desperdícios");
        colDesperdicio.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.BaixaFerramentaDAO().contarPorFerramenta(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        table.getColumns().add(colDesperdicio);

        FerramentaDAO dao = new FerramentaDAO();
        table.setItems(FXCollections.observableArrayList(dao.listarTodas()));
        pane.setTop(hdr);
        pane.setCenter(table);
        pane.setStyle("-fx-background-color: linear-gradient(to bottom, #FFFFFF 50%, #ECECEC 50%);");
        return pane;
    }

    private Node painelFuncionarios() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(15));
        Label hdr = new Label("Funcionários — ativos e fora do quadro");
        hdr.getStyleClass().add("page-title");
        // hdr.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        TableView<com.gestorjit.model.Funcionario> table = new TableView<>();
        table.getColumns().add(col("Nome", "nome"));
        TableColumn<com.gestorjit.model.Funcionario, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().isAtivo() ? "Ativo" : "Inativo"));
        table.getColumns().add(colStatus);
        FuncionarioDAO dao = new FuncionarioDAO();
        table.setItems(FXCollections.observableArrayList(dao.listarTodos()));
        pane.setTop(hdr);
        pane.setCenter(table);
        pane.setStyle("-fx-background-color: linear-gradient(to bottom, #FFFFFF 50%, #ECECEC 50%);");
        return pane;
    }

    private Node painelEstoque() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(15));
        Label hdr = new Label("Estoque físico por item — entradas e saídas");
        hdr.getStyleClass().add("page-title");
        // hdr.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        TableView<com.gestorjit.model.Material> table = new TableView<>();
        table.getColumns().add(col("Código", "codigo"));
        table.getColumns().add(col("Descrição", "descricao"));
        table.getColumns().add(colInt("Estoque Físico", "estoqueFisicoTotal"));

        TableColumn<com.gestorjit.model.Material, Integer> colSaidas = new TableColumn<>("Saídas");
        colSaidas.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.SaidaDAO().contarPorMaterial(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        table.getColumns().add(colSaidas);

        TableColumn<com.gestorjit.model.Material, Integer> colBaixas = new TableColumn<>("Baixa por Desperdício");
        colBaixas.setCellValueFactory(cell -> {
            int id = cell.getValue().getId();
            int total = new com.gestorjit.dao.SaidaDesperdicioDAO().contarPorMaterial(id);
            return new javafx.beans.property.SimpleIntegerProperty(total).asObject();
        });
        table.getColumns().add(colBaixas);

        MaterialDAO dao = new MaterialDAO();
        table.setItems(FXCollections.observableArrayList(dao.listarTodos()));
        pane.setTop(hdr);
        pane.setCenter(table);
        pane.setStyle("-fx-background-color: linear-gradient(to bottom, #FFFFFF 50%, #ECECEC 50%);");
        return pane;
    }

    private <T> TableColumn<T, String> col(String titulo, String prop) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }
    private <T> TableColumn<T, Integer> colInt(String titulo, String prop) {
        TableColumn<T, Integer> c = new TableColumn<>(titulo);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }
}
