package com.food_truck.controller;

import com.food_truck.model.Produto;
import com.food_truck.service.ProdutoService;
import com.food_truck.util.Alertas;
import com.food_truck.util.Navegador;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class EstoqueController {

    private static final String TITULO = "Controle de estoque";

    @FXML private TableView<Produto> tabela;
    @FXML private TableColumn<Produto, String> colProduto;
    @FXML private TableColumn<Produto, String> colCategoria;
    @FXML private TableColumn<Produto, String> colQuantidade;
    @FXML private TableColumn<Produto, String> colSituacao;
    @FXML private TextField txtQuantidade;
    @FXML private CheckBox chkBaixo;
    @FXML private Button btnSalvar;

    private final ProdutoService service = new ProdutoService();

    private final ObservableList<Produto> produtos =
            FXCollections.observableArrayList();

    private final FilteredList<Produto> exibidos = new FilteredList<>(produtos);

    @FXML
    public void initialize() {
        colProduto.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNome()));
        colCategoria.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCategoria().getNome()));
        colQuantidade.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getEstoque())));
        colSituacao.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().isEstoqueBaixo() ? "Estoque baixo" : "Normal"));

        // O SortedList mantém a ordenação pelo cabeçalho funcionando junto com o filtro.
        SortedList<Produto> ordenados = new SortedList<>(exibidos);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);

        tabela.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, selecionado) -> {
                    if (selecionado != null) {
                        txtQuantidade.setText(String.valueOf(selecionado.getEstoque()));
                    }
                });

        btnSalvar.disableProperty().bind(
                tabela.getSelectionModel().selectedItemProperty().isNull()
        );

        carregar();
    }

    @FXML
    private void filtrarBaixo() {
        boolean somenteBaixo = chkBaixo.isSelected();
        exibidos.setPredicate(p -> !somenteBaixo || p.isEstoqueBaixo());
    }

    @FXML
    private void salvar() {
        try {
            int quantidade = Integer.parseInt(txtQuantidade.getText().trim());

            Long id = tabela.getSelectionModel().getSelectedItem().getId();
            Produto produto = service.buscarPorId(id);

            // Produto esgotado volta a ficar disponível ao ser reposto.
            if (produto.getEstoque() == 0 && quantidade > 0) {
                produto.setDisponivel(true);
            }
            produto.setEstoque(quantidade);
            service.atualizar(produto);

            Alertas.mostrar(Alert.AlertType.INFORMATION, TITULO, "Estoque atualizado.");
            carregar();

        } catch (NumberFormatException e) {
            Alertas.mostrar(
                    Alert.AlertType.WARNING,
                    TITULO,
                    "Informe uma quantidade inteira válida."
            );
        } catch (Exception e) {
            Alertas.mostrar(Alert.AlertType.ERROR, TITULO, e.getMessage());
        }
    }

    @FXML
    private void voltarAoMenu() {
        Navegador.abrirMenu(tabela);
    }

    private void carregar() {
        produtos.setAll(service.listarTodos());
    }
}
