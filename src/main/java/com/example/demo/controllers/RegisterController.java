package com.example.demo.controllers;

import com.example.demo.MainApp;
import com.example.demo.services.AuthService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField inputNombre;
    @FXML private TextField inputEmail;
    @FXML private PasswordField inputPassword;
    @FXML private Button btnRegistrarse;
    @FXML private Hyperlink linkLogin;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        btnRegistrarse.setOnAction(e -> handleRegistro());
        linkLogin.setOnAction(e -> handleVolverLogin());
    }

    private void handleRegistro() {
        String nombre = inputNombre.getText().trim();
        String email = inputEmail.getText().trim();
        String password = inputPassword.getText().trim();

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
            mostrarError("Por favor rellena todos los campos.");
            return;
        }

        if (!email.contains("@")) {
            mostrarError("El email no es válido.");
            return;
        }

        if (password.length() < 6) {
            mostrarError("La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        new Thread(() -> {
            try {
                boolean exito = authService.register(nombre, email, password);

                Platform.runLater(() -> {
                    if (exito) {
                        try {
                            MainApp.cargarVista("fxml/login.fxml", 600, 400);
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    } else {
                        mostrarError("El email o nombre de usuario ya está en uso.");
                    }
                });

            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al conectar con el servidor."));
            }
        }).start();
    }

    private void handleVolverLogin() {
        try {
            MainApp.cargarVista("fxml/login.fxml", 600, 400);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {
        System.out.println("Error: " + mensaje);
        // TODO: mostrar alerta visual en la pantalla
    }
}