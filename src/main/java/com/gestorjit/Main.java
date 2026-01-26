package com.gestorjit;

import javafx.application.Application;
import javafx.stage.Stage;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        com.gestorjit.util.DatabaseUtil.inicializarBanco();
        new com.gestorjit.controller.LoginController(stage).mostrarLogin();
    }

    public static void main(String[] args) {
        try {
            String base = System.getenv("LOCALAPPDATA");
            if (base == null || base.isEmpty()) {
                base = System.getProperty("user.home");
            }
            Path dir = Paths.get(base, "GestorJIT", "logs");
            Files.createDirectories(dir);
            Path logFile = dir.resolve("gestorjit.log");
            PrintStream ps = new PrintStream(Files.newOutputStream(logFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND), true, "UTF-8");
            System.setOut(ps);
            System.setErr(ps);
            Thread.setDefaultUncaughtExceptionHandler((t, e) -> e.printStackTrace(ps));
            System.out.println("Gestor JIT iniciado: " + LocalDateTime.now());
        } catch (Exception ignored) {}
        launch();
    }
}
