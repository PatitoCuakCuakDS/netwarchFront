package com.example.demo.utils;

import okhttp3.*;

import java.io.IOException;

public class HttpClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final OkHttpClient client;

    public HttpClient() {
        this.client = new OkHttpClient();
    }

    public String get(String url, String token) throws IOException {
        Request.Builder builder = new Request.Builder().url(url);

        if (token != null && !token.isEmpty()) {
            builder.addHeader("Authorization", "Bearer " + token);
        }

        Request request = builder.build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Error en la petición: " + response.code());
            return response.body() != null ? response.body().string() : null;
        }
    }

    public String post(String url, String json) throws IOException {
        return post(url, json, null);
    }

    public String post(String url, String json, String token) throws IOException {
        RequestBody body = RequestBody.create(json, JSON);
        Request.Builder builder = new Request.Builder()
                .url(url)
                .post(body);

        if (token != null && !token.isEmpty()) {
            builder.addHeader("Authorization", "Bearer " + token);
        }

        Request request = builder.build();

        try (Response response = client.newCall(request).execute()) {
            if (response.code() == 400) {
                return null;
            }
            if (!response.isSuccessful()) throw new IOException("Error en la petición: " + response.code());
            return response.body() != null ? response.body().string() : null;
        }
    }

    public String put(String url, String json, String token) throws IOException {
        RequestBody body = RequestBody.create(json, JSON);
        Request.Builder builder = new Request.Builder()
                .url(url)
                .put(body);

        if (token != null && !token.isEmpty()) {
            builder.addHeader("Authorization", "Bearer " + token);
        }

        Request request = builder.build();

        try (Response response = client.newCall(request).execute()) {
            if (response.code() == 400) {
                return null;
            }
            if (!response.isSuccessful()) throw new IOException("Error en la petición: " + response.code());
            return response.body() != null ? response.body().string() : null;
        }
    }

    public String delete(String url, String token) throws IOException {
        Request.Builder builder = new Request.Builder()
                .url(url)
                .delete();

        if (token != null && !token.isEmpty()) {
            builder.addHeader("Authorization", "Bearer " + token);
        }

        Request request = builder.build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Error en la petición: " + response.code());
            return response.body() != null ? response.body().string() : null;
        }
    }
}