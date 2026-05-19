package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.models.Usuario;
import com.example.demo.services.RetoService;
import com.example.demo.utils.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
                int retosCompletados = 0;

                if (usuario != null) {
                    String token = SessionManager.getInstance().getToken();
                    String response = new com.example.demo.utils.HttpClient()
                            .get("http://localhost:8080/api/progreso/usuario/" + usuario.getId(), token);

                    com.google.gson.JsonArray array = new com.google.gson.Gson()
                            .fromJson(response, com.google.gson.JsonArray.class);

                    retosCompletados = array.size();
                }

                final int completados = retosCompletados;
                Platform.runLater(() -> {
                    labelRetosTotales.setText(String.valueOf(totalRetos));
                    labelRetosCompletados.setText(String.valueOf(completados));
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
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