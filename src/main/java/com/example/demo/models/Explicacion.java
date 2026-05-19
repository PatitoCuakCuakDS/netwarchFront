package com.example.demo.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Explicacion {

    private int id;
    private String titulo;
    private String definicion;
    private String comoFunciona;
    private String comoPrevenirlo;
}