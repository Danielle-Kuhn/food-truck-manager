package com.food_truck.controller;

import com.food_truck.model.Categoria;
import com.food_truck.service.CategoriaService;
import com.food_truck.util.Alertas;
import com.food_truck.util.Navegador;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class CategoriaController {

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtDescricao;

    @FXML
    private TableView<Categoria> tabelaCategorias;

    @FXML
    private TableColumn<Categoria, Long> colunaId;

    @FXML
    private TableColumn<Categoria, String> colunaNome;

    @FXML
    private TableColumn<Categoria, String> colunaDescricao;

    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnExcluir;

    @FXML
    private TextField txtPesquisa;

    private final CategoriaService service = new CategoriaService();

    private final ObservableList<Categoria> categorias =
            FXCollections.observableArrayList();

    private Categoria categoriaSelecionada;

    @FXML
    public void initialize() {

        colunaId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colunaNome.setCellValueFactory(
                new PropertyValueFactory<>("nome")
        );

        colunaDescricao.setCellValueFactory(
                new PropertyValueFactory<>("descricao")
        );

        tabelaCategorias.setItems(categorias);

        tabelaCategorias.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, selecionada) -> {

                    if (selecionada != null) {
                        categoriaSelecionada = selecionada;
                        txtNome.setText(selecionada.getNome());
                        txtDescricao.setText(selecionada.getDescricao());
                        btnSalvar.setText("Atualizar");
                    }
                });

        btnExcluir.disableProperty().bind(
                tabelaCategorias.getSelectionModel().selectedItemProperty().isNull()
        );

        txtPesquisa.textProperty().addListener(
                (observable, anterior, atual) -> pesquisar()
        );

        carregarCategorias();
    }

    @FXML
    private void voltarAoMenu() {
        Navegador.abrirMenu(tabelaCategorias);
    }

    @FXML
    private void salvar() {

        try {

            if (categoriaSelecionada == null) {

                Categoria categoria = new Categoria(
                        txtNome.getText(),
                        txtDescricao.getText()
                );

                service.cadastrar(categoria);

                Alertas.mostrar(
                        Alert.AlertType.INFORMATION,
                        "Sucesso",
                        "Categoria cadastrada com sucesso."
                );

            } else {

                // Altera uma cópia do banco: se a validação falhar, a tabela continua correta.
                Categoria categoria = service.buscarPorId(
                        categoriaSelecionada.getId()
                );
                categoria.setNome(txtNome.getText());
                categoria.setDescricao(txtDescricao.getText());

                service.atualizar(categoria);

                Alertas.mostrar(
                        Alert.AlertType.INFORMATION,
                        "Sucesso",
                        "Categoria atualizada com sucesso."
                );
            }

            limpar();
            carregarCategorias();

        } catch (Exception e) {

            Alertas.mostrar(
                    Alert.AlertType.ERROR,
                    "Erro",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void excluir() {

        Categoria selecionada = tabelaCategorias
                .getSelectionModel()
                .getSelectedItem();

        if (selecionada == null) {
            Alertas.mostrar(
                    Alert.AlertType.WARNING,
                    "Atenção",
                    "Selecione uma categoria para excluir."
            );
            return;
        }

        if (!Alertas.confirmar(
                "Excluir categoria",
                "Deseja excluir a categoria \"" + selecionada.getNome() + "\"?"
        )) {
            return;
        }

        try {

            service.excluir(selecionada.getId());

            Alertas.mostrar(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Categoria excluída com sucesso."
            );

            limpar();
            carregarCategorias();

        } catch (Exception e) {

            Alertas.mostrar(
                    Alert.AlertType.ERROR,
                    "Erro",
                    e.getMessage()
            );
        }
    }

    private void pesquisar() {

        try {
            categorias.setAll(
                    service.pesquisarPorNome(txtPesquisa.getText())
            );
        } catch (Exception e) {
            Alertas.mostrar(
                    Alert.AlertType.ERROR,
                    "Erro na pesquisa",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void limpar() {

        txtNome.clear();
        txtDescricao.clear();
        txtPesquisa.clear();

        categoriaSelecionada = null;

        tabelaCategorias.getSelectionModel().clearSelection();

        btnSalvar.setText("Cadastrar");
    }

    private void carregarCategorias() {

        categorias.setAll(service.listarTodos());
    }
}
