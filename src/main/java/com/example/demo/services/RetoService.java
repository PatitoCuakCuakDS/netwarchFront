package com.example.demo.services;

import com.example.demo.models.Reto;
import com.example.demo.utils.HttpClient;
import com.example.demo.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class RetoService {

    private static final String BASE_URL = "http://localhost:8080/api";
    private final HttpClient httpClient;
    private final Gson gson;

    public RetoService() {
        this.httpClient = new HttpClient();
        this.gson = new Gson();
    }

    public List<Reto> obtenerRetos() throws IOException {
        String token = SessionManager.getInstance().getToken();
        String response = httpClient.get(BASE_URL + "/retos", token);
        Type listType = new TypeToken<List<Reto>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public List<Reto> obtenerRetosCompletados(int usuarioId) throws IOException {
        String token = SessionManager.getInstance().getToken();
        String response = httpClient.get(BASE_URL + "/progreso/usuario/" + usuarioId, token);
        Type listType = new TypeToken<List<Reto>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public boolean validarPayload(int retoId, String payload) throws IOException {
        String token = SessionManager.getInstance().getToken();
        JsonObject body = new JsonObject();
        body.addProperty("payload", payload);
        if (SessionManager.getInstance().getUsuario() != null) {
            body.addProperty("usuarioId", SessionManager.getInstance().getUsuario().getId());
        }

        String response = httpClient.post(BASE_URL + "/retos/" + retoId + "/validar", body.toString(), token);
        JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);
        return jsonResponse.has("valido") && jsonResponse.get("valido").getAsBoolean();
    }

    public JsonObject completarReto(int usuarioId, int retoId) throws IOException {
        String token = SessionManager.getInstance().getToken();
        JsonObject body = new JsonObject();
        body.addProperty("usuarioId", usuarioId);
        body.addProperty("retoId", retoId);
        String response = httpClient.post(BASE_URL + "/progreso/completar", body.toString(), token);
        return gson.fromJson(response, JsonObject.class);
    }
}