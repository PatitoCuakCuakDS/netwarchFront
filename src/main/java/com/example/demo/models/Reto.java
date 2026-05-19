package com.example.demo.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reto {

    private int id;
    private String titulo;
    private String descripcion;
    private String tipo; // "SQLI", "XSS", "CSRF", "SESION"
    private String solucion;
    private boolean activo;
}