package com.food_truck.controller;

import com.food_truck.model.Pedido;
import com.food_truck.model.StatusPedido;
import com.food_truck.service.PedidoService;
import com.food_truck.util.Alertas;
import com.food_truck.util.Formatador;
import com.food_truck.util.Navegador;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class RelatorioController {

    private static final String TITULO = "Relatórios";
    private static final String TODOS = "Todos";

    // O marcador inicial (BOM) faz o Excel reconhecer os acentos.
    private static final String CABECALHO_CSV = "﻿Pedido;Cliente;Data;Status;Total\n";

    @FXML private DatePicker dataInicio;
    @FXML private DatePicker dataFim;
    @FXML private TextField txtCliente;
    @FXML private ComboBox<String> comboStatus;
    @FXML private TableView<Pedido> tabela;
    @FXML private TableColumn<Pedido, String> colId;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colData;
    @FXML private TableColumn<Pedido, String> colStatus;
    @FXML private TableColumn<Pedido, String> colTotal;
    @FXML private Label lblResumo;

    private final PedidoService service = new PedidoService();

    private final ObservableList<Pedido> exibidos =
            FXCollections.observableArrayList();

    private List<Pedido> todos = List.of();

    @FXML
    public void initialize() {
        comboStatus.getItems().add(TODOS);
        for (StatusPedido status : StatusPedido.values()) {
            comboStatus.getItems().add(status.toString());
        }
        comboStatus.setValue(TODOS);

        colId.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colCliente.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCliente().getNome()));
        colData.setCellValueFactory(c ->
                new SimpleStringProperty(Formatador.dataHora(c.getValue().getDataHora())));
        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus().toString()));
        colTotal.setCellValueFactory(c ->
                new SimpleStringProperty(Formatador.moeda(c.getValue().getValorTotal())));

        tabela.setItems(exibidos);

        todos = service.listarTodos();
        filtrar();
    }

    @FXML
    private void filtrar() {
        LocalDate inicio = dataInicio.getValue();
        LocalDate fim = dataFim.getValue();

        if (inicio != null && fim != null && fim.isBefore(inicio)) {
            Alertas.mostrar(
                    Alert.AlertType.WARNING,
                    TITULO,
                    "A data final não pode ser anterior à inicial."
            );
            return;
        }

        exibidos.setAll(
                todos.stream()
                        .filter(p -> estaNoPeriodo(p, inicio, fim))
                        .filter(p -> Formatador.contem(
                                p.getCliente().getNome(), txtCliente.getText()))
                        .filter(p -> possuiStatus(p, comboStatus.getValue()))
                        .toList()
        );

        atualizarResumo();
    }

    private boolean estaNoPeriodo(Pedido pedido, LocalDate inicio, LocalDate fim) {
        LocalDate data = pedido.getDataHora().toLocalDate();

        return (inicio == null || !data.isBefore(inicio))
                && (fim == null || !data.isAfter(fim));
    }

    private boolean possuiStatus(Pedido pedido, String status) {
        return TODOS.equals(status) || pedido.getStatus().toString().equals(status);
    }

    private void atualizarResumo() {
        BigDecimal total = exibidos.stream()
                .filter(p -> p.getStatus() != StatusPedido.CANCELADO)
                .map(Pedido::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblResumo.setText(
                exibidos.size() + " pedido(s) | Total dos pedidos não cancelados: "
                + Formatador.moeda(total)
        );
    }

    @FXML
    private void limparFiltros() {
        dataInicio.setValue(null);
        dataFim.setValue(null);
        txtCliente.clear();
        comboStatus.setValue(TODOS);
        filtrar();
    }

    @FXML
    private void exportarCsv() {
        if (exibidos.isEmpty()) {
            Alertas.mostrar(
                    Alert.AlertType.INFORMATION,
                    TITULO,
                    "Não há registros para exportar."
            );
            return;
        }

        FileChooser seletor = new FileChooser();
        seletor.setTitle("Exportar relatório CSV");
        seletor.setInitialFileName("relatorio_pedidos.csv");
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Arquivo CSV", "*.csv")
        );

        File arquivo = seletor.showSaveDialog(tabela.getScene().getWindow());

        if (arquivo == null) {
            return;
        }

        try {
            String linhas = exibidos.stream()
                    .map(this::linhaCsv)
                    .collect(Collectors.joining("\n", CABECALHO_CSV, "\n"));

            Files.writeString(arquivo.toPath(), linhas, StandardCharsets.UTF_8);

            Alertas.mostrar(
                    Alert.AlertType.INFORMATION,
                    TITULO,
                    "Relatório exportado com sucesso."
            );
        } catch (IOException e) {
            Alertas.mostrar(
                    Alert.AlertType.ERROR,
                    TITULO,
                    "Não foi possível gravar o arquivo. Verifique se ele não está aberto em outro programa."
            );
        }
    }

    private String linhaCsv(Pedido pedido) {
        String cliente = pedido.getCliente().getNome().replace("\"", "\"\"");
        String total = pedido.getValorTotal()
                .setScale(2, RoundingMode.HALF_UP)
                .toString()
                .replace('.', ',');

        return String.join(";",
                String.valueOf(pedido.getId()),
                "\"" + cliente + "\"",
                Formatador.dataHora(pedido.getDataHora()),
                pedido.getStatus().toString(),
                total
        );
    }

    @FXML
    private void voltarAoMenu() {
        Navegador.abrirMenu(tabela);
    }
}
