package com.food_truck;

import com.food_truck.persistencia.JPAUtil;
import com.food_truck.service.AutenticacaoService;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        try {
            JPAUtil.getFactory();

            String telaInicial = new AutenticacaoService().isPrimeiroAcesso()
                    ? "/view/primeiro-acesso.fxml"
                    : "/view/login.fxml";

            FXMLLoader fxmlLoader = new FXMLLoader(
                    App.class.getResource(telaInicial)
            );

            Scene scene = new Scene(fxmlLoader.load(), 900, 700);
            scene.getStylesheets().add(
                    App.class.getResource("/view/estilo.css").toExternalForm()
            );

            stage.setTitle("Food Truck Manager");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro de inicialização");
            alerta.setHeaderText("Não foi possível iniciar o sistema.");
            alerta.setContentText(
                    "Verifique se o arquivo foodtruck.db não está corrompido "
                    + "e se a pasta do projeto permite gravação."
            );
            alerta.showAndWait();

            Platform.exit();
        }
    }

    @Override
    public void stop() {
        JPAUtil.fecharConexao();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
