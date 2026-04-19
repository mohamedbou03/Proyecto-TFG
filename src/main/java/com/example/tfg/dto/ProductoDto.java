package com.example.tfg.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class ProductoDto {

    private Integer id;

    // NOMBRES, NO ENTIDADES
    private String categoria;
    private String subcategoria;
    private String modelo;
    private String genero;

    private String fichaTecnica;
    private String descripcion;

    //revision de activo
    private boolean activo;

    // Imagen principal del producto (ruta o URL)
    private String imagen;

    // Opcionales para la vista
    private Integer albumId;       // Para poder enlazar al álbum si se necesita
    private Integer numeroVariantes;// Número de variantes del producto
    private Map<String, List<ProductoVarianteDto>> variantesPorColor;

    public ProductoDto(Integer id, String categoria, String subcategoria, String modelo, String genero, boolean activo) {
        this.id = id;
        this.categoria = categoria;
        this.subcategoria = subcategoria;
        this.modelo = modelo;
        this.genero = genero;
        this.activo = activo;
    }
}
