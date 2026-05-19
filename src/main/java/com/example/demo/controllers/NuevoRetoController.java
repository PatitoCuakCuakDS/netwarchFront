package com.example.demo.controllers;

import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.JsonObject;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class NuevoRetoController {

    @FXML private TextField inputTitulo;
    @FXML private TextArea inputDescripcion;
    @FXML private ComboBox<String> comboTipo;
    @FXML private TextField inputSolucion;
    @FXML private Label labelError;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private final HttpClient httpClient = new HttpClient();
    private static final String BASE_URL = "http://localhost:8080/api";

    @FXML
    public void initialize() {
        comboTipo.getItems().addAll("SQLI", "XSS", "CSRF", "SESION");
        comboTipo.setValue("SQLI");

        btnCancelar.setOnAction(e -> cerrarVentana());
        btnGuardar.setOnAction(e -> handleGuardar());
    }

    private void handleGuardar() {
        String titulo = inputTitulo.getText().trim();
        String descripcion = inputDescripcion.getText().trim();
        String tipo = comboTipo.getValue();
        String solucion = inputSolucion.getText().trim();

        if (titulo.isEmpty() || descripcion.isEmpty() || solucion.isEmpty()) {
            labelError.setText("Por favor rellena todos los campos.");
            return;
        }

        new Thread(() -> {
            try {
                String token = SessionManager.getInstance().getToken();

                JsonObject body = new JsonObject();
                body.addProperty("titulo", titulo);
                body.addProperty("descripcion", descripcion);
                body.addProperty("tipo", tipo);
                body.addProperty("solucion", solucion);
                body.addProperty("activo", true);

                httpClient.post(BASE_URL + "/retos", body.toString(), token);

                javafx.application.Platform.runLater(this::cerrarVentana);

            } catch (IOException e) {
                javafx.application.Platform.runLater(() ->
                        labelError.setText("Error al conectar con el servidor."));
            }
        }).start();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}