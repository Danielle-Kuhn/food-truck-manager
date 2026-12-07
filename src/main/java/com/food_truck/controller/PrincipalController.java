package com.food_truck.controller;

import com.food_truck.util.Navegador;

import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

public class PrincipalController {

    @FXML
    private BorderPane painelPrincipal;

    @FXML
    private void abrirCategorias() {
        abrirTela("/view/categorias.fxml");
    }

    @FXML
    private void abrirProdutos() {
        abrirTela("/view/produtos.fxml");
    }

    @FXML
    private void abrirClientes() {
        abrirTela("/view/clientes.fxml");
    }

    @FXML
    private void abrirPedidos() {
        abrirTela("/view/pedidos.fxml");
    }

    @FXML
    private void abrirDashboard() {
        abrirTela("/view/dashboard.fxml");
    }

    @FXML
    private void abrirRelatorios() {
        abrirTela("/view/relatorios.fxml");
    }

    @FXML
    private void abrirEstoque() {
        abrirTela("/view/estoque.fxml");
    }

    @FXML
    private void sair() {
        abrirTela("/view/login.fxml");
    }

    private void abrirTela(String caminho) {
        Navegador.abrir(painelPrincipal, caminho);
    }
}
