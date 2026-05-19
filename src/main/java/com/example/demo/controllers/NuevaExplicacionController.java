package com.example.demo.controllers;

import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.JsonObject;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class NuevaExplicacionController {

    @FXML private TextField inputTitulo;
    @FXML private TextArea inputDefinicion;
    @FXML private TextArea inputComoFunciona;
    @FXML private TextArea inputComoPrevenirlo;
    @FXML private Label labelError;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private final HttpClient httpClient = new HttpClient();
    private static final String BASE_URL = "http://localhost:8080/api";

    @FXML
    public void initialize() {
        btnCancelar.setOnAction(e -> cerrarVentana());
        btnGuardar.setOnAction(e -> handleGuardar());
    }

    private void handleGuardar() {
        String titulo = inputTitulo.getText().trim();
        String definicion = inputDefinicion.getText().trim();
        String comoFunciona = inputComoFunciona.getText().trim();
        String comoPrevenirlo = inputComoPrevenirlo.getText().trim();

        if (titulo.isEmpty() || definicion.isEmpty() || comoFunciona.isEmpty() || comoPrevenirlo.isEmpty()) {
            labelError.setText("Por favor rellena todos los campos.");
            return;
        }

        new Thread(() -> {
            try {
                String token = SessionManager.getInstance().getToken();

                JsonObject body = new JsonObject();
                body.addProperty("titulo", titulo);
                body.addProperty("definicion", definicion);
                body.addProperty("comoFunciona", comoFunciona);
                body.addProperty("comoPrevenirlo", comoPrevenirlo);

                httpClient.post(BASE_URL + "/explicaciones", body.toString(), token);

                Platform.runLater(this::cerrarVentana);

            } catch (IOException e) {
                Platform.runLater(() -> labelError.setText("Error al conectar con el servidor."));
            }
        }).start();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}