package com.gestorjit.controller;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupController {

    public static boolean backupRealizadoNaSessao = false;

    private ProgressBar progressBar;
    private Label lblPercent;
    private Label lblStatus;
    private TextField txtDestino;
    private TableView<RegistroBackup> tb;

    public static boolean isBackupRealizadoNaSessao() {
        return backupRealizadoNaSessao;
    }

    public Node getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_LEFT);

        try {
            javafx.scene.image.Image logoImg = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/logo.JIT.png"));
            javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(logoImg);
            imgView.setFitHeight(120);
            imgView.setPreserveRatio(true);
            root.getChildren().add(imgView);
        } catch (Exception ignored) {}

        Label titulo = new Label("Fazer Backup");
        titulo.getStyleClass().add("page-title");
        // titulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        String docs = System.getProperty("user.home") + File.separator + "Documents";
        String defaultDir = docs + File.separator + "GestorJIT" + File.separator + "Backups";
        new File(defaultDir).mkdirs();
        txtDestino = new TextField(defaultDir);
        txtDestino.setPrefWidth(600);
        Button btnEscolher = new Button("Alterar destino...");
        btnEscolher.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Selecione a pasta de destino do backup");
            File base = new File(defaultDir);
            if (base.exists()) chooser.setInitialDirectory(base);
            File selected = chooser.showDialog(null);
            if (selected != null) txtDestino.setText(selected.getAbsolutePath());
        });
        HBox destinoBox = new HBox(10, new Label("Destino:"), txtDestino, btnEscolher);

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(600);
        lblPercent = new Label("0%");
        lblPercent.setStyle("-fx-font-weight: bold;");
        StackPane progressStack = new StackPane(progressBar, lblPercent);
        progressStack.setAlignment(Pos.CENTER);
        progressStack.setMaxWidth(600); // Alinhar à esquerda (impedindo que o StackPane ocupe toda a largura)
        
        lblStatus = new Label("");

        Button btnBackup = new Button("Iniciar Backup");
        btnBackup.setOnAction(e -> iniciarBackup());

        Separator sep = new Separator();
        Label tituloImport = new Label("Importar Backup");
        tituloImport.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        TextField txtArquivo = new TextField();
        txtArquivo.setPrefWidth(600);
        Button btnEscolherArquivo = new Button("Selecionar arquivo...");
        btnEscolherArquivo.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Selecione o backup (.db)");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Banco Gestor JIT", "*.db"));
            File f = fc.showOpenDialog(null);
            if (f != null) txtArquivo.setText(f.getAbsolutePath());
        });
        Button btnImportar = new Button("Importar");
        btnImportar.setOnAction(e -> importarBackup(txtArquivo.getText()));
        HBox importBox = new HBox(10, new Label("Arquivo:"), txtArquivo, btnEscolherArquivo, btnImportar);

        Label dica = new Label("O backup é salvo fora da pasta do aplicativo para evitar remoção na desinstalação.");
        dica.setStyle("-fx-text-fill: #555;");

        // Histórico de backups
        Label lblHist = new Label("Histórico de Backups");
        lblHist.getStyleClass().add("page-title");
        tb = new TableView<>();
        tb.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<RegistroBackup, Integer> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("id"));
        cId.setStyle("-fx-alignment: CENTER;");
        TableColumn<RegistroBackup, String> cData = new TableColumn<>("Data/Hora");
        cData.setStyle("-fx-alignment: CENTER;");
        cData.setCellValueFactory(cell -> {
            try {
                String raw = cell.getValue().getDataHora();
                LocalDateTime dt = LocalDateTime.parse(raw, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                return new javafx.beans.property.SimpleStringProperty(dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty(cell.getValue().getDataHora());
            }
        });
        TableColumn<RegistroBackup, String> cPath = new TableColumn<>("Ações");
        cPath.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("path"));
        cPath.setCellFactory(col -> new TableCell<RegistroBackup, String>() {
            private final Button btnAdd = new Button("Selecionar");
            private final Button btnDel = new Button("Excluir");
            private final HBox pane = new HBox(10, btnAdd, btnDel);
            {
                pane.setAlignment(Pos.CENTER_LEFT);
                btnAdd.setOnAction(event -> {
                    String p = getItem();
                    if (p != null) txtArquivo.setText(p);
                });
                btnDel.setStyle("-fx-background-color: #ffcccc; -fx-text-fill: red;");
                btnDel.setOnAction(event -> {
                    String p = getItem();
                    if (p != null) {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                        confirm.setTitle("Excluir Backup");
                        confirm.setHeaderText("Atenção: Ação irreversível!");
                        confirm.setContentText("Deseja realmente excluir permanentemente este backup?\n" + p);
                        confirm.showAndWait().ifPresent(resp -> {
                            if (resp == ButtonType.OK) {
                                try {
                                    Files.deleteIfExists(Paths.get(p));
                                    tb.setItems(carregarHistorico());
                                } catch (Exception ex) {
                                    new Alert(Alert.AlertType.ERROR, "Erro ao excluir: " + ex.getMessage()).show();
                                }
                            }
                        });
                    }
                });
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });
        tb.getColumns().addAll(java.util.Arrays.asList(cId, cData, cPath));
        tb.setItems(carregarHistorico());

        root.getChildren().addAll(titulo, destinoBox, progressStack, lblStatus, btnBackup, sep, tituloImport, importBox, lblHist, tb, dica);
        return root;
    }

    private void iniciarBackup() {
        try {
            String destDir = txtDestino.getText();
            File dir = new File(destDir);
            
            // Verificar limite de 7 backups
            File[] files = dir.listFiles((d, name) -> name.endsWith(".db") && name.startsWith("gestorjit_backup_"));
            if (files != null && files.length >= 7) {
                 Alert alert = new Alert(Alert.AlertType.WARNING);
                 alert.setTitle("Limite de Backups");
                 alert.setHeaderText("Espaço Insuficiente na Lista");
                 alert.setContentText("Você atingiu o limite de 7 backups.\nPor favor, exclua os backups mais antigos na lista abaixo para liberar espaço.");
                 alert.showAndWait();
                 return;
            }

            String dbPath = getDbPath();
            File dbFile = new File(dbPath);
            if (!dbFile.exists()) {
                new Alert(Alert.AlertType.ERROR, "Banco de dados não encontrado: " + dbPath).show();
                return;
            }
            
            dir.mkdirs();
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path target = Paths.get(destDir, "gestorjit_backup_" + stamp + ".db");
            copiarComProgresso(dbFile.toPath(), target);
            lblStatus.setText("Backup concluído em: " + target.toString());
            registrarBackup(target.toString());
            backupRealizadoNaSessao = true; // Marca que backup foi feito
            Platform.runLater(() -> tb.setItems(carregarHistorico()));
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erro no backup: " + ex.getMessage()).show();
        }
    }

    private void importarBackup(String arquivo) {
        try {
            if (arquivo == null || arquivo.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Selecione um arquivo de backup.").show();
                return;
            }
            Path src = Paths.get(arquivo);
            if (!Files.exists(src)) {
                new Alert(Alert.AlertType.ERROR, "Arquivo não encontrado: " + arquivo).show();
                return;
            }
            Path dest = Paths.get(getDbPath());
            Files.createDirectories(dest.getParent());
            copiarComProgresso(src, dest);
            new Alert(Alert.AlertType.INFORMATION, "Importação concluída. Reinicie o aplicativo.").show();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erro na importação: " + ex.getMessage()).show();
        }
    }

    private void copiarComProgresso(Path src, Path dest) throws Exception {
        long total = Files.size(src);
        try (FileInputStream in = new FileInputStream(src.toFile());
             FileOutputStream out = new FileOutputStream(dest.toFile())) {
            byte[] buffer = new byte[8192];
            long copied = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                copied += read;
                double progress = (double) copied / (double) total;
                Platform.runLater(() -> {
                    progressBar.setProgress(progress);
                    lblPercent.setText(String.format("%.0f%%", progress * 100));
                });
            }
        }
    }

    private String getDbPath() {
        // Caminho padrão do banco: %APPDATA%\GestorJIT\gestorjit.db
        String appData = System.getenv("APPDATA");
        if (appData == null || appData.isEmpty()) appData = System.getProperty("user.home");
        return Paths.get(appData, "GestorJIT", "gestorjit.db").toString();
    }

    private void registrarBackup(String path) {
        String sql = "INSERT INTO tb_backups (data_hora, path) VALUES (?, ?)";
        try (java.sql.Connection conn = com.gestorjit.util.DatabaseUtil.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            ps.setString(2, path);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    private File getBackupDir() {
        String docs = System.getProperty("user.home") + File.separator + "Documents";
        return new File(docs + File.separator + "GestorJIT" + File.separator + "Backups");
    }

    private javafx.collections.ObservableList<RegistroBackup> carregarHistorico() {
        javafx.collections.ObservableList<RegistroBackup> lista = javafx.collections.FXCollections.observableArrayList();
        java.util.Set<String> paths = new java.util.HashSet<>();

        // 1. Carregar do Banco de Dados (se existir)
        String sql = "SELECT id, data_hora, path FROM tb_backups ORDER BY id DESC";
        try (java.sql.Connection conn = com.gestorjit.util.DatabaseUtil.getConnection();
             java.sql.Statement st = conn.createStatement();
             java.sql.ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String p = rs.getString("path");
                // Normalizar caminho para evitar duplicatas (separadores)
                File f = new File(p);
                if (f.exists()) {
                    String abs = f.getAbsolutePath();
                    if (!paths.contains(abs)) {
                        RegistroBackup r = new RegistroBackup();
                        r.setId(rs.getInt("id"));
                        r.setDataHora(rs.getString("data_hora"));
                        r.setPath(abs);
                        lista.add(r);
                        paths.add(abs);
                    }
                }
            }
        } catch (Exception ignored) {}

        // 2. Escanear diretório padrão de backups (Recuperação para Reinstalação)
        File dir = getBackupDir();
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".db"));
            if (files != null) {
                // Ordenar por data de modificação (mais recente primeiro)
                java.util.Arrays.sort(files, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
                
                for (File f : files) {
                    String absPath = f.getAbsolutePath();
                    if (paths.contains(absPath)) continue;

                    RegistroBackup r = new RegistroBackup();
                    r.setId(lista.size() + 1);
                    r.setPath(absPath);
                    
                    // Tentar extrair data do nome do arquivo: gestorjit_backup_yyyyMMdd_HHmmss.db
                    String name = f.getName();
                    String dateStr;
                    try {
                        if (name.startsWith("gestorjit_backup_") && name.length() >= 32) {
                            String ts = name.substring(17, 32); // yyyyMMdd_HHmmss
                            LocalDateTime dt = LocalDateTime.parse(ts, DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                            dateStr = dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                        } else {
                            throw new Exception("Fallback");
                        }
                    } catch (Exception e) {
                        LocalDateTime dt = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(f.lastModified()), java.time.ZoneId.systemDefault());
                        dateStr = dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    }
                    r.setDataHora(dateStr);
                    lista.add(r);
                    paths.add(absPath);
                }
            }
        }
        
        // Reordenar lista final por data (decrescente)
        lista.sort((r1, r2) -> r2.getDataHora().compareTo(r1.getDataHora()));
        
        return lista;
    }

    public static class RegistroBackup {
        private int id;
        private String dataHora;
        private String path;
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getDataHora() { return dataHora; }
        public void setDataHora(String dataHora) { this.dataHora = dataHora; }
        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }
    }
}