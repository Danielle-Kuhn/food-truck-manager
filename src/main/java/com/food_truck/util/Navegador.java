package com.food_truck.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;

/** Troca a tela exibida na janela principal. */
public final class Navegador {

    private static final String MENU = "/view/principal.fxml";

    private Navegador() {
    }

    public static void abrir(Node origem, String caminho) {
        try {
            Parent tela = FXMLLoader.load(Navegador.class.getResource(caminho));
            origem.getScene().setRoot(tela);

        } catch (Exception e) {
            e.printStackTrace();
            Alertas.mostrar(
                    Alert.AlertType.ERROR,
                    "Erro",
                    "Não foi possível abrir a tela solicitada."
            );
        }
    }

    public static void abrirMenu(Node origem) {
        abrir(origem, MENU);
    }
}
