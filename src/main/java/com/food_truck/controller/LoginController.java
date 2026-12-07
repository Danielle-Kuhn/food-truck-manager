package com.food_truck.controller;

import com.food_truck.service.AutenticacaoService;
import com.food_truck.util.Alertas;
import com.food_truck.util.Navegador;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtSenha;

    private final AutenticacaoService autenticacao = new AutenticacaoService();

    @FXML
    private void entrar() {
        try {
            autenticacao.autenticar(txtUsuario.getText(), txtSenha.getText());
            Navegador.abrirMenu(txtUsuario);

        } catch (Exception e) {
            Alertas.mostrar(Alert.AlertType.ERROR, "Falha no login", e.getMessage());
            txtSenha.clear();
        }
    }
}
