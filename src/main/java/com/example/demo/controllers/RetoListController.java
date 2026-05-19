package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.models.Reto;
import com.example.demo.services.RetoService;
import com.example.demo.utils.SessionManager;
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
import java.util.List;

public class RetoListController {

    @FXML private Button btnSalir;
    @FXML private Button btnDashboard;
    @FXML private Button btnExplicaciones;
    @FXML private Label labelUsuario;
    @FXML private Circle avatarCircle;
    @FXML private VBox listaRetos;

    private final RetoService retoService = new RetoService();

    @FXML
    public void initialize() {
        btnSalir.setOnAction(e -> handleSalir());
        btnDashboard.setOnAction(e -> handleDashboard());
        btnExplicaciones.setOnAction(e -> handleExplicaciones());

        cargarUsuario();
        cargarRetos();
    }

    private void cargarUsuario() {
        if (SessionManager.getInstance().getUsuario() != null) {
            labelUsuario.setText(SessionManager.getInstance().getUsuario().getNombre());
        }
    }

    private void cargarRetos() {
        new Thread(() -> {
            try {
                List<Reto> retos = retoService.obtenerRetos();

                Platform.runLater(() -> {
                    listaRetos.getChildren().clear();
                    for (Reto reto : retos) {
                        listaRetos.getChildren().add(crearTarjetaReto(reto));
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private HBox crearTarjetaReto(Reto reto) {
        HBox tarjeta = new HBox();
        tarjeta.setSpacing(20);
        tarjeta.setPrefHeight(160);
        tarjeta.setStyle("-fx-background-color: #2D3748; -fx-background-radius: 10px; -fx-border-color: #065F46; -fx-border-radius: 10px;");
        tarjeta.setPadding(new Insets(15));

        VBox imagen = new VBox();
        imagen.setPrefWidth(160);
        imagen.setPrefHeight(120);
        imagen.setStyle("-fx-background-color: #1F2937; -fx-background-radius: 5px;");

        VBox contenido = new VBox();
        contenido.setSpacing(10);
        HBox.setHgrow(contenido, Priority.ALWAYS);

        Label labelTitulo = new Label(reto.getTitulo());
        labelTitulo.setStyle("-fx-text-fill: #00FF7F; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label labelDesc = new Label(reto.getDescripcion());
        labelDesc.setStyle("-fx-text-fill: #065F46; -fx-font-size: 13px;");
        labelDesc.setWrapText(true);

        HBox contenedorBtn = new HBox();
        contenedorBtn.setAlignment(Pos.BOTTOM_RIGHT);
        VBox.setVgrow(contenedorBtn, Priority.ALWAYS);

        Button btnIniciar = new Button("Iniciar");
        btnIniciar.setStyle("-fx-background-color: #00FF7F; -fx-text-fill: #0A0A0A; -fx-background-radius: 20px; -fx-cursor: hand;");
        btnIniciar.setOnAction(e -> handleIniciarReto(reto));

        contenedorBtn.getChildren().add(btnIniciar);
        contenido.getChildren().addAll(labelTitulo, labelDesc, contenedorBtn);
        tarjeta.getChildren().addAll(imagen, contenido);

        return tarjeta;
    }

    private void handleIniciarReto(Reto reto) {
        SessionManager.getInstance().setRetoActual(reto);
        try {
            MainApp.cargarVista("fxml/reto-view.fxml", 950, 650);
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

    private void handleDashboard() {
        try {
            MainApp.cargarVista("fxml/dashboard.fxml", 950, 650);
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