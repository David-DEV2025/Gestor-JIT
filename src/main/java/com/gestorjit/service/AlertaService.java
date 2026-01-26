package com.gestorjit.service;

import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.model.Material;
import javafx.scene.control.Alert;

import java.util.List;


import javafx.stage.Modality;
import javafx.stage.Stage;

public class AlertaService {

    private final MaterialDAO materialDAO;

    public AlertaService() {
        this.materialDAO = new MaterialDAO();
    }

    /**
     * Verifica e exibe alertas críticos ao iniciar o sistema ou ao carregar
     * dashboard.
     * Retorna lista de mensagens de alerta.
     */
    public void verificarAlertasCriticos() {
        List<Material> materiais = materialDAO.listarTodos();

        // 1. Verificar SQE Esgotada
        long sqeEsgotada = materiais.stream().filter(Material::isSQEEsgotada).count();

        // 2. Verificar Estoque Mínimo
        long estoqueMinimo = materiais.stream().filter(Material::isAbaixoDoMinimo).count();

        // 3. Verificar Estoque Máximo
        long estoqueMaximo = materiais.stream().filter(Material::isAcimaDoMaximo).count();

        if (sqeEsgotada > 0 || estoqueMinimo > 0 || estoqueMaximo > 0) {
            String msg = "Resumo de Alertas do Sistema:\n\n";
            if (sqeEsgotada > 0)
                msg += "⚠️ " + sqeEsgotada + " itens com Quota de Empenho ESGOTADA.\n";
            if (estoqueMinimo > 0)
                msg += "⚠️ " + estoqueMinimo + " itens com Estoque ABAIXO DO MÍNIMO.\n";
            if (estoqueMaximo > 0)
                msg += "ℹ️ " + estoqueMaximo + " itens com Estoque ACIMA DO MÁXIMO.\n";

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Alertas de Estoque");
            alert.setHeaderText("Atenção aos Níveis de Estoque");
            alert.setContentText(msg);
            alert.initOwner(null);
            alert.initModality(Modality.APPLICATION_MODAL);
            // Centralizar manualmente antes de exibir
            alert.setOnShown(ev -> {
                Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
                stage.centerOnScreen();
            });
            alert.showAndWait();
        }
    }

}
