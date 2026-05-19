package com.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    private static Stage stageActual;

    @Override
    public void start(Stage stage) throws IOException {
        stageActual = stage;
        stage.setTitle("NetWatch");
        stage.setResizable(false);
        cargarVista("fxml/login.fxml", 600, 400);
        stage.show();
    }

    public static void cargarVista(String ruta, int ancho, int alto) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/example/demo/" + ruta)
        );
        Scene scene = new Scene(loader.load(), ancho, alto);
        stageActual.setScene(scene);
    }

    public static Stage getStage() {
        return stageActual;
    }
}