package com.example.demo.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Progreso {

    private int id;
    private int usuarioId;
    private int retoId;
    private boolean completado;
    private String fechaCompletado;
}