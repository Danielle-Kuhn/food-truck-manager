package com.food_truck.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

/** Centraliza as mensagens exibidas ao usuário. */
public final class Alertas {

    private Alertas() {
    }

    public static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        criar(tipo, titulo, mensagem).showAndWait();
    }

    /** Retorna true somente se o usuário escolher "Sim". */
    public static boolean confirmar(String titulo, String pergunta) {
        ButtonType sim = new ButtonType("Sim", ButtonData.YES);
        ButtonType nao = new ButtonType("Não", ButtonData.NO);

        Alert alerta = criar(Alert.AlertType.CONFIRMATION, titulo, pergunta);
        alerta.getButtonTypes().setAll(sim, nao);

        return alerta.showAndWait()
                .filter(resposta -> resposta == sim)
                .isPresent();
    }

    private static Alert criar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        // Evita que mensagens longas apareçam cortadas.
        alerta.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alerta;
    }
}
