package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.models.Explicacion;
import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.shape.Circle;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ExplicacionController {

    @FXML private Button btnSalir;
    @FXML private Button btnDashboard;
    @FXML private Button btnRetos;
    @FXML private Label labelUsuario;
    @FXML private Circle avatarCircle;
    @FXML private TextField inputBusqueda;
    @FXML private ListView<String> listTerminos;
    @FXML private Label labelTituloTermino;
    @FXML private Label labelDefinicion;
    @FXML private Label labelComoFunciona;
    @FXML private Label labelPrevención;

    private List<Explicacion> explicaciones = new ArrayList<>();
    private List<Explicacion> explicacionesFiltradas = new ArrayList<>();

    private final HttpClient httpClient = new HttpClient();
    private final Gson gson = new Gson();
    private static final String BASE_URL = "http://localhost:8080/api";

    @FXML
    public void initialize() {
        btnSalir.setOnAction(e -> handleSalir());
        btnDashboard.setOnAction(e -> handleDashboard());
        btnRetos.setOnAction(e -> handleRetos());

        if (SessionManager.getInstance().getUsuario() != null) {
            labelUsuario.setText(SessionManager.getInstance().getUsuario().getNombre());
        }

        cargarExplicaciones();

        listTerminos.getSelectionModel().selectedIndexProperty().addListener(
                (obs, oldVal, newVal) -> mostrarExplicacion(newVal.intValue())
        );

        inputBusqueda.textProperty().addListener(
                (obs, oldVal, newVal) -> filtrarExplicaciones(newVal)
        );
    }

    private void cargarExplicaciones() {
        new Thread(() -> {
            try {
                String token = SessionManager.getInstance().getToken();
                String response = httpClient.get(BASE_URL + "/explicaciones", token);
                Type listType = new TypeToken<List<Explicacion>>(){}.getType();
                explicaciones = gson.fromJson(response, listType);

                Platform.runLater(() -> {
                    explicacionesFiltradas = new ArrayList<>(explicaciones);
                    listTerminos.getItems().clear();
                    for (Explicacion e : explicaciones) {
                        listTerminos.getItems().add(e.getTitulo());
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void mostrarExplicacion(int index) {
        if (index < 0 || index >= explicacionesFiltradas.size()) return;
        Explicacion explicacion = explicacionesFiltradas.get(index);
        labelTituloTermino.setText(explicacion.getTitulo());
        labelDefinicion.setText(explicacion.getDefinicion());
        labelComoFunciona.setText(explicacion.getComoFunciona());
        labelPrevención.setText(explicacion.getComoPrevenirlo());
    }

    private void filtrarExplicaciones(String busqueda) {
        explicacionesFiltradas.clear();
        listTerminos.getItems().clear();
        for (Explicacion e : explicaciones) {
            if (e.getTitulo().toLowerCase().contains(busqueda.toLowerCase())) {
                explicacionesFiltradas.add(e);
                listTerminos.getItems().add(e.getTitulo());
            }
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

    private void handleRetos() {
        try {
            MainApp.cargarVista("fxml/reto-list.fxml", 950, 650);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}