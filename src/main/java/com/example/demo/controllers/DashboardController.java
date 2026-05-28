package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.models.Usuario;
import com.example.demo.services.RetoService;
import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.io.IOException;

public class DashboardController {

    @FXML private Button btnSalir;
    @FXML private Button btnRetos;
    @FXML private Button btnExplicaciones;
    @FXML private Button btnAdmin;
    @FXML private Label labelUsuario;
    @FXML private Label labelUsuarioBienvenida;
    @FXML private Label labelPuntos;
    @FXML private Label labelNivel;
    @FXML private Label labelRetosCompletados;
    @FXML private Label labelRetosTotales;
    @FXML private Circle avatarCircle;
    @FXML private VBox listaRetosCompletados;

    private final RetoService retoService = new RetoService();
    private final HttpClient httpClient = new HttpClient();
    private final Gson gson = new Gson();

    @FXML
    public void initialize() {
        btnSalir.setOnAction(e -> handleSalir());
        btnRetos.setOnAction(e -> handleRetos());
        btnExplicaciones.setOnAction(e -> handleExplicaciones());
        btnAdmin.setOnAction(e -> handleAdmin());

        if (SessionManager.getInstance().isAdmin()) {
            btnAdmin.setVisible(true);
        }

        cargarDatosUsuario();
        cargarRetosCompletados();
    }

    private void cargarDatosUsuario() {
        Usuario usuario = SessionManager.getInstance().getUsuario();
        if (usuario != null) {
            labelUsuario.setText(usuario.getNombre());
            labelUsuarioBienvenida.setText(usuario.getNombre());
            labelPuntos.setText(String.valueOf(usuario.getPuntos()));
            labelNivel.setText(String.valueOf(usuario.getNivel()));
        }
    }

    private void cargarRetosCompletados() {
        new Thread(() -> {
            try {
                int totalRetos = retoService.obtenerRetos().size();
                Usuario usuario = SessionManager.getInstance().getUsuario();

                if (usuario == null) return;

                String token = SessionManager.getInstance().getToken();
                String response = httpClient.get(
                        "http://localhost:8080/api/progreso/usuario/" + usuario.getId(), token
                );

                JsonArray array = gson.fromJson(response, JsonArray.class);
                int retosCompletados = array.size();

                Platform.runLater(() -> {
                    labelRetosTotales.setText(String.valueOf(totalRetos));
                    labelRetosCompletados.setText(String.valueOf(retosCompletados));
                    listaRetosCompletados.getChildren().clear();

                    for (JsonElement el : array) {
                        JsonObject progreso = el.getAsJsonObject();
                        if (progreso.has("reto")) {
                            JsonObject reto = progreso.getAsJsonObject("reto");
                            String titulo = reto.has("titulo") ? reto.get("titulo").getAsString() : "Reto";
                            String tipo = reto.has("tipo") ? reto.get("tipo").getAsString() : "";
                            String fecha = progreso.has("fechaCompletado") && !progreso.get("fechaCompletado").isJsonNull()
                                    ? progreso.get("fechaCompletado").getAsString() : "";
                            listaRetosCompletados.getChildren().add(crearTarjetaCompletado(titulo, tipo, fecha));
                        }
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private HBox crearTarjetaCompletado(String titulo, String tipo, String fecha) {
        HBox tarjeta = new HBox();
        tarjeta.setSpacing(15);
        tarjeta.setPadding(new Insets(12, 15, 12, 15));
        tarjeta.setStyle("-fx-background-color: #2D3748; -fx-background-radius: 8px; -fx-border-color: #00FF7F; -fx-border-radius: 8px; -fx-border-width: 0 0 0 4;");
        tarjeta.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(4);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label labelTitulo = new Label(titulo);
        labelTitulo.setStyle("-fx-text-fill: #00FF7F; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label labelTipo = new Label(tipo);
        labelTipo.setStyle("-fx-text-fill: #22D3EE; -fx-font-size: 11px;");

        info.getChildren().addAll(labelTitulo, labelTipo);

        Label labelFecha = new Label(fecha.isEmpty() ? "" :  fecha);
        labelFecha.setStyle("-fx-text-fill: #065F46; -fx-font-size: 11px;");

        tarjeta.getChildren().addAll(info, labelFecha);
        return tarjeta;
    }

    private void handleAdmin() {
        try {
            MainApp.cargarVista("fxml/admin.fxml", 950, 650);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleSalir() {
        SessionManager.getInstance().cerrarSesion();
        try {
            MainApp.cargarVista("fxml/login.fxml", 600, 400);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleRetos() {
        try {
            MainApp.cargarVista("fxml/reto-list.fxml", 950, 650);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleExplicaciones() {
        try {
            MainApp.cargarVista("fxml/explicacion.fxml", 950, 650);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}