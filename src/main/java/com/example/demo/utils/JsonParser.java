package com.example.demo.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class JsonParser {

    private static final Gson gson = new Gson();

    public static <T> T fromJson(String json, Class<T> clase) {
        return gson.fromJson(json, clase);
    }

    public static <T> List<T> fromJsonList(String json, Class<T> clase) {
        Type listType = TypeToken.getParameterized(List.class, clase).getType();
        return gson.fromJson(json, listType);
    }

    public static String toJson(Object objeto) {
        return gson.toJson(objeto);
    }

    public static JsonObject parseObject(String json) {
        return gson.fromJson(json, JsonObject.class);
    }

    public static String getString(JsonObject json, String clave) {
        return json.has(clave) ? json.get(clave).getAsString() : null;
    }

    public static int getInt(JsonObject json, String clave) {
        return json.has(clave) ? json.get(clave).getAsInt() : 0;
    }

    public static boolean getBoolean(JsonObject json, String clave) {
        return json.has(clave) && json.get(clave).getAsBoolean();
    }
}