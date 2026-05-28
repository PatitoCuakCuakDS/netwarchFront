package com.example.demo.controllers;

import com.example.demo.models.Usuario;
import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class GestionarUsuariosController {

    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, String> colId;
    @FXML private TableColumn<Usuario, String> colNombre;
    @FXML private TableColumn<Usuario, String> colEmail;
    @FXML private TableColumn<Usuario, String> colRol;
    @FXML private TableColumn<Usuario, String> colAcciones;
    @FXML private Label labelMensaje;
    @FXML private Button btnCerrar;

    private final HttpClient httpClient = new HttpClient();
    private final Gson gson = new Gson();
    private static final String BASE_URL = "http://localhost:8080/api";

    @FXML
    public void initialize() {
        btnCerrar.setOnAction(e -> cerrarVentana());
        configurarTabla();
        cargarUsuarios();
        tablaUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void configurarTabla() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        colRol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRol()));

        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnCambiarRol = new Button();

            {
                btnCambiarRol.setStyle("-fx-background-color: #22D3EE; -fx-text-fill: #0A0A0A; -fx-background-radius: 10px; -fx-cursor: hand; -fx-font-size: 11px;");
                btnCambiarRol.setOnAction(e -> {
                    Usuario usuario = getTableView().getItems().get(getIndex());
                    cambiarRol(usuario);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Usuario usuario = getTableView().getItems().get(getIndex());
                    btnCambiarRol.setText("admin".equals(usuario.getRol()) ? "Quitar admin" : "Hacer admin");
                    setGraphic(btnCambiarRol);
                }
            }
        });
    }

    private void cargarUsuarios() {
        new Thread(() -> {
            try {
                String token = SessionManager.getInstance().getToken();
                String response = httpClient.get(BASE_URL + "/usuarios", token);
                Type listType = new TypeToken<List<Usuario>>(){}.getType();
                List<Usuario> usuarios = gson.fromJson(response, listType);

                Platform.runLater(() -> tablaUsuarios.setItems(FXCollections.observableArrayList(usuarios)));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void cambiarRol(Usuario usuario) {
        new Thread(() -> {
            try {
                String token = SessionManager.getInstance().getToken();
                String nuevoRol = "admin".equals(usuario.getRol()) ? "user" : "admin";

                JsonObject body = new JsonObject();
                body.addProperty("rol", nuevoRol);

                httpClient.put(BASE_URL + "/usuarios/" + usuario.getId(), body.toString(), token);

                Platform.runLater(() -> {
                    labelMensaje.setText("Rol de " + usuario.getNombre() + " cambiado a " + nuevoRol);
                    cargarUsuarios();
                });

            } catch (IOException e) {
                Platform.runLater(() -> labelMensaje.setText("Error al cambiar el rol."));
            }
        }).start();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCerrar.getScene().getWindow();
        stage.close();
    }
}