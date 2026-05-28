package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.models.Reto;
import com.example.demo.services.RetoService;
import com.example.demo.services.UsuarioService;
import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class AdminController {

    @FXML private Button btnSalir;
    @FXML private Button btnDashboard;
    @FXML private Button btnRetos;
    @FXML private Button btnExplicaciones;
    @FXML private Label labelUsuario;
    @FXML private Circle avatarCircle;
    @FXML private Button btnGestionarUsuarios;
    @FXML private Button btnNuevoReto;
    @FXML private Button btnNuevaExplicacion;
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
    private final HttpClient httpClient = new HttpClient();

    @FXML
    public void initialize() {
        btnSalir.setOnAction(e -> handleSalir());
        btnDashboard.setOnAction(e -> handleDashboard());
        btnRetos.setOnAction(e -> handleRetos());
        btnExplicaciones.setOnAction(e -> handleExplicaciones());
        btnGestionarUsuarios.setOnAction(e -> handleGestionarUsuarios());
        btnNuevoReto.setOnAction(e -> handleNuevoReto());
        btnNuevaExplicacion.setOnAction(e -> handleNuevaExplicacion());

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

        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");
            private final HBox contenedor = new HBox(5, btnEditar, btnEliminar);

            {
                btnEditar.setStyle("-fx-background-color: #22D3EE; -fx-text-fill: #0A0A0A; -fx-background-radius: 8px; -fx-cursor: hand; -fx-font-size: 11px;");
                btnEliminar.setStyle("-fx-background-color: #EF4444; -fx-text-fill: #FFFFFF; -fx-background-radius: 8px; -fx-cursor: hand; -fx-font-size: 11px;");

                btnEditar.setOnAction(e -> {
                    Reto reto = getTableView().getItems().get(getIndex());
                    handleEditarReto(reto);
                });

                btnEliminar.setOnAction(e -> {
                    Reto reto = getTableView().getItems().get(getIndex());
                    handleEliminarReto(reto);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : contenedor);
            }
        });
    }

    private void handleEditarReto(Reto reto) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/com/example/demo/fxml/nuevo-reto.fxml")
            );
            Parent root = loader.load();

            NuevoRetoController controller = loader.getController();
            controller.setReto(reto);

            Stage stage = new Stage();
            stage.setTitle("Editar Reto");
            stage.setScene(new Scene(root, 500, 450));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            cargarTablaRetos();
            cargarEstadisticas();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleEliminarReto(Reto reto) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Eliminar el reto \"" + reto.getTitulo() + "\"?");
        alert.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            new Thread(() -> {
                try {
                    String token = SessionManager.getInstance().getToken();
                    httpClient.delete("http://localhost:8080/api/retos/" + reto.getId(), token);
                    Platform.runLater(() -> {
                        cargarTablaRetos();
                        cargarEstadisticas();
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    private void cargarEstadisticas() {
        new Thread(() -> {
            try {
                int totalRetos = retoService.obtenerRetos().size();
                int totalUsuarios = usuarioService.obtenerTotalUsuarios();

                String token = SessionManager.getInstance().getToken();
                String response = httpClient.get("http://localhost:8080/api/intentos/total", token);
                com.google.gson.JsonObject json = new com.google.gson.Gson()
                        .fromJson(response, com.google.gson.JsonObject.class);
                long totalIntentos = json.get("total").getAsLong();

                Platform.runLater(() -> {
                    labelTotalUsuarios.setText(String.valueOf(totalUsuarios));
                    labelTotalRetos.setText(String.valueOf(totalRetos));
                    labelTotalIntentos.setText(String.valueOf(totalIntentos));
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

    private void handleGestionarUsuarios() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/com/example/demo/fxml/gestionar-usuarios.fxml")
            );
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Gestionar Usuarios");
            stage.setScene(new Scene(root, 700, 450));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            cargarEstadisticas();
        } catch (IOException e) {
            e.printStackTrace();
        }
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
            cargarTablaRetos();
            cargarEstadisticas();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleNuevaExplicacion() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/com/example/demo/fxml/nueva-explicacion.fxml")
            );
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Nueva Explicación");
            stage.setScene(new Scene(root, 500, 550));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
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