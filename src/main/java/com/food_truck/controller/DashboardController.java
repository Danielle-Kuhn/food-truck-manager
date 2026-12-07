package com.food_truck.controller;

import com.food_truck.model.Pedido;
import com.food_truck.model.Produto;
import com.food_truck.model.StatusPedido;
import com.food_truck.service.PedidoService;
import com.food_truck.service.ProdutoService;
import com.food_truck.util.Alertas;
import com.food_truck.util.Formatador;
import com.food_truck.util.Navegador;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class DashboardController {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");

    private static final double LARGURA_MAXIMA_BARRA = 70;
    private static final double ESPACO_MINIMO = 10;

    @FXML private Label lblPedidos;
    @FXML private Label lblFaturamento;
    @FXML private Label lblClientes;
    @FXML private Label lblEstoqueBaixo;
    @FXML private BarChart<String, Number> graficoVendas;
    @FXML private CategoryAxis eixoDias;

    private final PedidoService pedidoService = new PedidoService();
    private final ProdutoService produtoService = new ProdutoService();

    @FXML
    public void initialize() {
        limitarLarguraDasBarras();
        atualizar();
    }

    // Sem o limite, poucos dias de venda geram barras que ocupam a tela inteira.
    private void limitarLarguraDasBarras() {
        graficoVendas.categoryGapProperty().bind(
                Bindings.createDoubleBinding(
                        () -> Math.max(
                                ESPACO_MINIMO,
                                eixoDias.getCategorySpacing() - LARGURA_MAXIMA_BARRA
                        ),
                        eixoDias.categorySpacingProperty()
                )
        );
    }

    @FXML
    private void atualizar() {
        try {
            List<Pedido> pedidos = pedidoService.listarTodos();

            List<Pedido> finalizados = pedidos.stream()
                    .filter(p -> p.getStatus() == StatusPedido.FINALIZADO)
                    .toList();

            mostrarIndicadores(pedidos, finalizados);
            mostrarGrafico(finalizados);

        } catch (Exception e) {
            e.printStackTrace();
            Alertas.mostrar(
                    Alert.AlertType.ERROR,
                    "Erro",
                    "Não foi possível carregar os indicadores."
            );
        }
    }

    private void mostrarIndicadores(List<Pedido> pedidos, List<Pedido> finalizados) {
        List<Pedido> validos = pedidos.stream()
                .filter(p -> p.getStatus() != StatusPedido.CANCELADO)
                .toList();

        BigDecimal faturamento = finalizados.stream()
                .map(Pedido::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long clientes = validos.stream()
                .map(p -> p.getCliente().getId())
                .distinct()
                .count();

        long estoqueBaixo = produtoService.listarTodos().stream()
                .filter(Produto::isEstoqueBaixo)
                .count();

        lblPedidos.setText(String.valueOf(validos.size()));
        lblFaturamento.setText(Formatador.moeda(faturamento));
        lblClientes.setText(String.valueOf(clientes));
        lblEstoqueBaixo.setText(String.valueOf(estoqueBaixo));
    }

    private void mostrarGrafico(List<Pedido> finalizados) {
        Map<LocalDate, BigDecimal> totalPorDia = finalizados.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getDataHora().toLocalDate(),
                        TreeMap::new,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Pedido::getValorTotal,
                                BigDecimal::add
                        )
                ));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Faturamento (R$)");

        totalPorDia.forEach((dia, total) ->
                serie.getData().add(new XYChart.Data<>(dia.format(DIA), total))
        );

        graficoVendas.setData(FXCollections.observableArrayList(List.of(serie)));
    }

    @FXML
    private void voltarAoMenu() {
        Navegador.abrirMenu(graficoVendas);
    }

    @FXML
    private void abrirRelatorios() {
        Navegador.abrir(graficoVendas, "/view/relatorios.fxml");
    }
}
