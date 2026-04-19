package com.example.tfg.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LineaStockResumenDTO {
    private String categoria;
    private String subcategoria;
    private String modelo;
    private String color;
    private String talla;
    private String genero;
    private int cantidadEntrada;
    private int stockTotal;
    private int stockCritico;
}