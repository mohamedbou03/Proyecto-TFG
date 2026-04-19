package com.example.tfg.dto;


import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Getter
@Setter
public class ProductoVarianteDto {
    private Integer id;
    private String talla;
    private BigDecimal precio;
    private String color;
    private String genero;

    // Nuevos campos para el stock
    private Integer stockId; // Opcional, por si necesitas hacer enlaces directos al stock
    private Integer cantidadStock;
    private Integer stockCritico;
    private boolean activo;


    public ProductoVarianteDto(Integer id, String talla, BigDecimal precio, String color, Integer stockId, Integer cantidadStock, Integer stockCritico,boolean activo,String genero) {
        this.id = id;
        this.talla = talla;
        this.precio = precio;
        this.color = color;
        this.stockId = stockId;             // Corregido
        this.cantidadStock = cantidadStock; // Añadido
        this.stockCritico = stockCritico;// Añadido
        this.genero = genero;
        this.activo = activo;
    }


}
