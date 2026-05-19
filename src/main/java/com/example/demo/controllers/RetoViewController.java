package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.models.Reto;
import com.example.demo.models.Usuario;
import com.example.demo.services.RetoService;
import com.example.demo.utils.SessionManager;
import com.google.gson.JsonObject;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.io.IOException;

public class RetoViewController {

    @FXML private Button btnSalir;
    @FXML private Button btnDashboard;
    @FXML private Button btnRetos;
    @FXML private Label labelUsuario;
    @FXML private Circle avatarCircle;
    @FXML private Label labelTituloReto;
    @FXML private Label labelTipoReto;
    @FXML private Label labelDescripcion;
    @FXML private TextField inputPayload;
    @FXML private Button btnEnviar;
    @FXML private VBox panelResultado;
    @FXML private Label labelResultado;

    private final RetoService retoService = new RetoService();

    @FXML
    public void initialize() {
        btnSalir.setOnAction(e -> handleSalir());
        btnDashboard.setOnAction(e -> handleDashboard());
        btnRetos.setOnAction(e -> handleRetos());
        btnEnviar.setOnAction(e -> handleEnviarPayload());

        cargarDatosReto();
    }

    private void cargarDatosReto() {
        Reto reto = SessionManager.getInstance().getRetoActual();
        if (reto != null) {
            labelTituloReto.setText(reto.getTitulo());
            labelTipoReto.setText(reto.getTipo());
            labelDescripcion.setText(reto.getDescripcion());
        }
        if (SessionManager.getInstance().getUsuario() != null) {
            labelUsuario.setText(SessionManager.getInstance().getUsuario().getNombre());
        }
        panelResultado.setVisible(false);
    }

    private void handleEnviarPayload() {
        String payload = inputPayload.getText().trim();

        if (payload.isEmpty()) {
            mostrarResultado("Por favor introduce un payload.", false);
            return;
        }

        Reto reto = SessionManager.getInstance().getRetoActual();
        Usuario usuario = SessionManager.getInstance().getUsuario();
        if (reto == null || usuario == null) return;

        new Thread(() -> {
            try {
                boolean valido = retoService.validarPayload(reto.getId(), payload);

                if (valido) {
                    // Guardar progreso y actualizar puntos
                    JsonObject resultado = retoService.completarReto(usuario.getId(), reto.getId());

                    // Actualizar puntos y nivel en sesión
                    if (resultado.has("puntos")) {
                        usuario.setPuntos(resultado.get("puntos").getAsInt());
                    }
                    if (resultado.has("nivel")) {
                        usuario.setNivel(resultado.get("nivel").getAsInt());
                    }
                    SessionManager.getInstance().setUsuario(usuario);
                }

                Platform.runLater(() -> {
                    if (valido) {
                        mostrarResultado("¡Reto superado! Has explotado correctamente la vulnerabilidad. +100 puntos", true);
                        btnEnviar.setDisable(true);
                    } else {
                        mostrarResultado("Payload incorrecto. Sigue intentándolo.", false);
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> mostrarResultado("Error al conectar con el servidor.", false));
            }
        }).start();
    }

    private void mostrarResultado(String mensaje, boolean exito) {
        panelResultado.setVisible(true);
        labelResultado.setText(mensaje);
        if (exito) {
            panelResultado.setStyle("-fx-background-color: #2D3748; -fx-background-radius: 10px; -fx-border-color: #00FF7F; -fx-border-radius: 10px;");
            labelResultado.setStyle("-fx-text-fill: #00FF7F; -fx-font-size: 14px;");
        } else {
            panelResultado.setStyle("-fx-background-color: #2D3748; -fx-background-radius: 10px; -fx-border-color: #EF4444; -fx-border-radius: 10px;");
            labelResultado.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 14px;");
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