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
        stage.setResizable(true);
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        cargarVista("fxml/login.fxml", 700, 500);
        stage.show();
    }

    public static void cargarVista(String ruta, int ancho, int alto) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/example/demo/" + ruta)
        );

        double anchoActual = stageActual.getWidth();
        double altoActual = stageActual.getHeight();

        Scene scene = new Scene(loader.load());
        stageActual.setScene(scene);

        if (ruta.contains("login") || ruta.contains("register")) {
            stageActual.setMinWidth(700);
            stageActual.setMinHeight(500);
        } else {
            stageActual.setMinWidth(1000);
            stageActual.setMinHeight(700);
        }

        if (anchoActual > 0 && altoActual > 0) {
            stageActual.setWidth(anchoActual);
            stageActual.setHeight(altoActual);
        } else {
            stageActual.setWidth(ancho);
            stageActual.setHeight(alto);
        }
    }

    public static Stage getStage() {
        return stageActual;
    }
}