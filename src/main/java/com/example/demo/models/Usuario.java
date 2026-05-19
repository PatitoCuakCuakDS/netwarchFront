package com.example.demo.models;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    private int id;
    private String nombre;
    private String email;
    private String contrasena;
    private String rol; // "user" o "admin"
    private int puntos;
    private int nivel;
}