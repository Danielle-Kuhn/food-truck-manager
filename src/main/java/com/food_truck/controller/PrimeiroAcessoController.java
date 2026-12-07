package com.food_truck.controller;

import com.food_truck.service.AutenticacaoService;
import com.food_truck.util.Alertas;
import com.food_truck.util.Navegador;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PrimeiroAcessoController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtSenha;
    @FXML private PasswordField txtConfirmacao;

    private final AutenticacaoService autenticacao = new AutenticacaoService();

    @FXML
    private void cadastrar() {
        try {
            autenticacao.cadastrarAdministrador(
                    txtUsuario.getText(),
                    txtSenha.getText(),
                    txtConfirmacao.getText()
            );

            Alertas.mostrar(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Administrador cadastrado. Entre com o usuário e a senha escolhidos."
            );
            Navegador.abrir(txtUsuario, "/view/login.fxml");

        } catch (Exception e) {
            Alertas.mostrar(Alert.AlertType.ERROR, "Primeiro acesso", e.getMessage());
        }
    }
}
