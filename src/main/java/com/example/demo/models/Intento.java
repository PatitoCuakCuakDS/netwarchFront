package com.example.demo.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Intento {

    private int id;
    private int usuarioId;
    private int retoId;
    private String solucionUsuario;
    private boolean valido;
    private String fecha;
}