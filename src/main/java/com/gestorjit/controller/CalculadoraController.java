package com.gestorjit.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;

public class CalculadoraController {

    private TextField display;
    private TextArea historyArea;
    private double num1 = 0;
    private String operator = "";
    private boolean startNewNumber = true;
    private List<String> history = new ArrayList<>();

    public Node getView() {
        HBox root = new HBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f4f4;");

        // --- Left: Calculator ---
        VBox calcBox = new VBox(10);
        calcBox.setAlignment(Pos.CENTER);
        calcBox.setStyle("-fx-background-color: #333; -fx-padding: 20; -fx-background-radius: 20;");
        calcBox.setMaxWidth(Double.MAX_VALUE);
        calcBox.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(calcBox, Priority.ALWAYS);
        
        display = new TextField("0");
        display.setEditable(false);
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-background-color: #222; -fx-text-fill: #00ff00; -fx-padding: 10;");
        display.setPrefHeight(150);
        display.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(display, Priority.ALWAYS);

        GridPane keypad = new GridPane();
        keypad.setHgap(10);
        keypad.setVgap(10);
        keypad.setAlignment(Pos.CENTER);
        VBox.setVgrow(keypad, Priority.ALWAYS);
        keypad.setMaxHeight(Double.MAX_VALUE);
        
        Button btnC = createButton("C", "action");
        Button btnDiv = createButton("÷", "op");
        Button btnMul = createButton("×", "op");
        Button btnSub = createButton("-", "op");
        Button btnAdd = createButton("+", "op");
        Button btnEq = createButton("=", "eq");
        Button btnDot = createButton(",", "num");
        Button btnHist = createButton("H", "hist");

        // Row 0: C, Hist, /, *
        keypad.add(btnC, 0, 0);
        keypad.add(btnHist, 1, 0);
        keypad.add(btnDiv, 2, 0);
        keypad.add(btnMul, 3, 0);

        // Row 1: 7, 8, 9, -
        keypad.add(createButton("7", "num"), 0, 1);
        keypad.add(createButton("8", "num"), 1, 1);
        keypad.add(createButton("9", "num"), 2, 1);
        keypad.add(btnSub, 3, 1);

        // Row 2: 4, 5, 6, +
        keypad.add(createButton("4", "num"), 0, 2);
        keypad.add(createButton("5", "num"), 1, 2);
        keypad.add(createButton("6", "num"), 2, 2);
        keypad.add(btnAdd, 3, 2);

        // Row 3: 1, 2, 3, = (start)
        keypad.add(createButton("1", "num"), 0, 3);
        keypad.add(createButton("2", "num"), 1, 3);
        keypad.add(createButton("3", "num"), 2, 3);
        
        // Row 4: 0 (span 2), ,
        Button btn0 = createButton("0", "num");
        btn0.setPrefWidth(150); // Double width roughly
        GridPane.setColumnSpan(btn0, 2);
        keypad.add(btn0, 0, 4);
        keypad.add(btnDot, 2, 4);

        // Equal button spans 2 rows
        btnEq.setPrefHeight(150);
        GridPane.setRowSpan(btnEq, 2);
        keypad.add(btnEq, 3, 3);

        calcBox.getChildren().addAll(display, keypad);

        // --- Right: History ---
        VBox historyBox = new VBox(10);
        historyBox.setPadding(new Insets(10));
        historyBox.setStyle("-fx-background-color: white; -fx-border-color: #ccc;");
        historyBox.setPrefWidth(200);
        
        Label lblHist = new Label("Histórico");
        lblHist.setStyle("-fx-font-weight: bold;");
        historyArea = new TextArea();
        historyArea.setEditable(false);
        VBox.setVgrow(historyArea, Priority.ALWAYS);
        
        Button btnClearHist = new Button("Limpar");
        btnClearHist.setOnAction(e -> {
            history.clear();
            historyArea.clear();
        });
        
        historyBox.getChildren().addAll(lblHist, historyArea, btnClearHist);
        
        // Toggle history
        historyBox.setVisible(false);
        historyBox.setManaged(false);
        
        btnHist.setOnAction(e -> {
            boolean v = !historyBox.isVisible();
            historyBox.setVisible(v);
            historyBox.setManaged(v);
        });

        root.getChildren().addAll(calcBox, historyBox);
        HBox.setHgrow(calcBox, Priority.ALWAYS);
        
        return root;
    }

    private Button createButton(String text, String type) {
        Button btn = new Button(text);
        btn.setPrefSize(70, 70);
        btn.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        GridPane.setHgrow(btn, Priority.ALWAYS);
        GridPane.setVgrow(btn, Priority.ALWAYS);
        btn.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-background-radius: 10;");
        
        switch (type) {
            case "num":
                btn.setStyle(btn.getStyle() + "-fx-background-color: #444; -fx-text-fill: white;");
                btn.setOnAction(e -> processNumber(text));
                break;
            case "op":
                btn.setStyle(btn.getStyle() + "-fx-background-color: #ff9500; -fx-text-fill: white;");
                btn.setOnAction(e -> processOperator(text));
                break;
            case "eq":
                btn.setStyle(btn.getStyle() + "-fx-background-color: #ff9500; -fx-text-fill: white;");
                btn.setOnAction(e -> processEqual());
                break;
            case "action": // C
                btn.setStyle(btn.getStyle() + "-fx-background-color: #d4d4d2; -fx-text-fill: black;");
                btn.setOnAction(e -> {
                    display.setText("0");
                    num1 = 0;
                    operator = "";
                    startNewNumber = true;
                });
                break;
            case "hist":
                 btn.setStyle(btn.getStyle() + "-fx-background-color: #555; -fx-text-fill: white; -fx-font-size: 16px;");
                 break;
        }
        return btn;
    }

    private void processNumber(String n) {
        if (startNewNumber) {
            display.setText("");
            startNewNumber = false;
        }
        if (n.equals(",")) {
            if (!display.getText().contains(",")) display.appendText(",");
        } else {
            display.appendText(n);
        }
    }

    private void processOperator(String op) {
        try {
            num1 = Double.parseDouble(display.getText().replace(",", "."));
            operator = op;
            startNewNumber = true;
        } catch (Exception e) {}
    }

    private void processEqual() {
        if (operator.isEmpty()) return;
        try {
            double num2 = Double.parseDouble(display.getText().replace(",", "."));
            double res = 0;
            switch (operator) {
                case "+": res = num1 + num2; break;
                case "-": res = num1 - num2; break;
                case "×": res = num1 * num2; break;
                case "÷": res = num1 / num2; break;
            }
            
            // Format result
            String resStr;
            if (res == (long) res) resStr = String.format("%d", (long)res);
            else resStr = String.format("%.2f", res);
            
            display.setText(resStr);
            startNewNumber = true;
            
            // Add to history
            String log = String.format("%.2f %s %.2f = %s", num1, operator, num2, resStr);
            history.add(log);
            historyArea.appendText(log + "\n");
            
            operator = "";
        } catch (Exception e) {
            display.setText("Erro");
            startNewNumber = true;
        }
    }
}