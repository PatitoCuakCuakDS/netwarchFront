package com.example.demo.services;

import com.example.demo.models.Usuario;
import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;

public class AuthService {

    private static final String BASE_URL = "http://localhost:8080/api";
    private final HttpClient httpClient;
    private final Gson gson;

    public AuthService() {
        this.httpClient = new HttpClient();
        this.gson = new Gson();
    }

    public boolean login(String email, String password) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("contrasena", password);

        String response = httpClient.post(BASE_URL + "/auth/login", body.toString());

        if (response == null) return false;

        JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);

        if (jsonResponse.has("token")) {
            String token = jsonResponse.get("token").getAsString();
            SessionManager.getInstance().setToken(token);

            if (jsonResponse.has("usuario")) {
                JsonObject usuarioJson = jsonResponse.getAsJsonObject("usuario");
                Usuario usuario = new Usuario();
                usuario.setId(usuarioJson.get("id").getAsInt());
                usuario.setNombre(usuarioJson.get("nombre").getAsString());
                usuario.setEmail(usuarioJson.get("email").getAsString());
                usuario.setRol(usuarioJson.get("rol").getAsString());
                usuario.setPuntos(usuarioJson.get("puntos").getAsInt());
                usuario.setNivel(usuarioJson.get("nivel").getAsInt());
                SessionManager.getInstance().setUsuario(usuario);
            }
            return true;
        }

        return false;
    }

    public boolean register(String nombre, String email, String password) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("nombre", nombre);
        body.addProperty("email", email);
        body.addProperty("contrasena", password);

        String response = httpClient.post(BASE_URL + "/auth/register", body.toString());

        if (response == null) return false;

        JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);
        return jsonResponse.has("usuario");
    }

    public void logout() {
        SessionManager.getInstance().cerrarSesion();
    }
}