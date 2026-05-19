package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.models.Reto;
import com.example.demo.services.RetoService;
import com.example.demo.services.UsuarioService;
import com.example.demo.utils.SessionManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class AdminController {

    @FXML private Button btnSalir;
    @FXML private Button btnDashboard;
    @FXML private Button btnRetos;
    @FXML private Button btnExplicaciones;
    @FXML private Label labelUsuario;
    @FXML private Circle avatarCircle;
    @FXML private Button btnVerRetos;
    @FXML private Button btnVerEstadisticas;
    @FXML private Button btnNuevoReto;
    @FXML private Label labelTotalUsuarios;
    @FXML private Label labelTotalRetos;
    @FXML private Label labelTotalIntentos;
    @FXML private TableView<Reto> tablaRetos;
    @FXML private TableColumn<Reto, String> colId;
    @FXML private TableColumn<Reto, String> colTitulo;
    @FXML private TableColumn<Reto, String> colTipo;
    @FXML private TableColumn<Reto, String> colActivo;
    @FXML private TableColumn<Reto, String> colAcciones;

    private final RetoService retoService = new RetoService();
    private final UsuarioService usuarioService = new UsuarioService();

    @FXML
    public void initialize() {
        btnSalir.setOnAction(e -> handleSalir());
        btnDashboard.setOnAction(e -> handleDashboard());
        btnRetos.setOnAction(e -> handleRetos());
        btnExplicaciones.setOnAction(e -> handleExplicaciones());
        btnVerRetos.setOnAction(e -> handleVerRetos());
        btnVerEstadisticas.setOnAction(e -> handleVerEstadisticas());
        btnNuevoReto.setOnAction(e -> handleNuevoReto());

        if (SessionManager.getInstance().getUsuario() != null) {
            labelUsuario.setText(SessionManager.getInstance().getUsuario().getNombre());
        }

        configurarTabla();
        cargarEstadisticas();
        cargarTablaRetos();
        tablaRetos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void configurarTabla() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colTitulo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitulo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colActivo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isActivo() ? "Sí" : "No"));
        colAcciones.setCellValueFactory(data -> new SimpleStringProperty("Editar / Eliminar"));
    }

    private void cargarEstadisticas() {
        new Thread(() -> {
            try {
                int totalRetos = retoService.obtenerRetos().size();
                int totalUsuarios = usuarioService.obtenerTotalUsuarios();

                Platform.runLater(() -> {
                    labelTotalUsuarios.setText(String.valueOf(totalUsuarios));
                    labelTotalRetos.setText(String.valueOf(totalRetos));
                    labelTotalIntentos.setText("0");
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void cargarTablaRetos() {
        new Thread(() -> {
            try {
                List<Reto> retos = retoService.obtenerRetos();
                Platform.runLater(() -> tablaRetos.setItems(FXCollections.observableArrayList(retos)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void handleNuevoReto() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/com/example/demo/fxml/nuevo-reto.fxml")
            );
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nuevo Reto");
            stage.setScene(new Scene(root, 500, 450));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            // Recargar tabla después de cerrar el formulario
            cargarTablaRetos();
            cargarEstadisticas();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleVerRetos() {
        cargarTablaRetos();
    }

    private void handleVerEstadisticas() {
        cargarEstadisticas();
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