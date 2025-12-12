package com.gestorjit;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Inicializar Banco de Dados
        com.gestorjit.util.DatabaseUtil.inicializarBanco();

        // Iniciar Tela de Login
        new com.gestorjit.controller.LoginController(stage).mostrarLogin();
    }

    public static void main(String[] args) {
        launch();
    }
}
