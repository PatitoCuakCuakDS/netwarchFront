package com.example.demo.utils;

import com.example.demo.models.Reto;
import com.example.demo.models.Usuario;

public class SessionManager {

    private static SessionManager instance;
    private String token;
    private Usuario usuario;
    private Reto retoActual;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Reto getRetoActual() {
        return retoActual;
    }

    public void setRetoActual(Reto retoActual) {
        this.retoActual = retoActual;
    }

    public boolean isLoggedIn() {
        return token != null && !token.isEmpty();
    }

    public boolean isAdmin() {
        return usuario != null && "admin".equals(usuario.getRol());
    }

    public void cerrarSesion() {
        token = null;
        usuario = null;
        retoActual = null;
    }
}