package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.services.AuthService;
import com.example.demo.utils.SessionManager;
import com.example.demo.models.Usuario;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML private TextField inputEmail;
    @FXML private PasswordField inputPassword;
    @FXML private Button btnLogin;
    @FXML private Button btnRegistro;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        btnLogin.setOnAction(e -> handleLogin());
        btnRegistro.setOnAction(e -> handleRegistro());
    }

    private void handleLogin() {
        String email = inputEmail.getText().trim();
        String password = inputPassword.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            mostrarError("Por favor rellena todos los campos.");
            return;
        }

        //llamada en hili para no pillar la pantalla
        new Thread(() -> {
            try {
                boolean exito = authService.login(email, password);

                Platform.runLater(() -> {
                    if (exito) {
                        try {
                            Usuario usuario = SessionManager.getInstance().getUsuario();
                            if (usuario != null && "admin".equals(usuario.getRol())) {
                                MainApp.cargarVista("fxml/admin.fxml", 950, 650);
                            } else {
                                MainApp.cargarVista("fxml/dashboard.fxml", 950, 650);
                            }
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    } else {
                        mostrarError("Email o contraseña incorrectos.");
                    }
                });

            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al conectar con el servidor."));
            }
        }).start();
    }

    private void handleRegistro() {
        try {
            MainApp.cargarVista("fxml/register.fxml", 600, 400);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {
        System.out.println("Error: " + mensaje);
        // TODO: mostrar alerta visual en la pantalla
    }
}