package com.example.demo.services;

import com.example.demo.models.Usuario;
import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.Gson;

import java.io.IOException;

public class UsuarioService {

    private static final String BASE_URL = "http://localhost:8080/api";
    private final HttpClient httpClient;
    private final Gson gson;

    public UsuarioService() {
        this.httpClient = new HttpClient();
        this.gson = new Gson();
    }

    public Usuario obtenerUsuario(int id) throws IOException {
        String token = SessionManager.getInstance().getToken();
        String response = httpClient.get(BASE_URL + "/usuarios/" + id, token);
        return gson.fromJson(response, Usuario.class);
    }

    public Usuario obtenerUsuarioActual() throws IOException {
        String token = SessionManager.getInstance().getToken();
        String response = httpClient.get(BASE_URL + "/usuarios/me", token);
        return gson.fromJson(response, Usuario.class);
    }

    public int obtenerTotalUsuarios() throws IOException {
        String token = SessionManager.getInstance().getToken();
        String response = httpClient.get(BASE_URL + "/usuarios/total", token);
        com.google.gson.JsonObject json = gson.fromJson(response, com.google.gson.JsonObject.class);
        return json.get("total").getAsInt();
    }
}