package org.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // TESTE DEFINITIVO – verifica se o arquivo está no classpath
        URL url = getClass().getResource("/model/tela_despesas.fxml");
        System.out.println("URL encontrada = " + url);

        if (url == null) {
            throw new RuntimeException("ERRO: o arquivo /model/tela_despesas.fxml NÃO foi encontrado no classpath!");
        }

        FXMLLoader loader = new FXMLLoader(url);

        Scene scene = new Scene(loader.load());
        stage.setScene(scene);
        stage.setTitle("Gerenciador de Despesas");
        stage.show();
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
