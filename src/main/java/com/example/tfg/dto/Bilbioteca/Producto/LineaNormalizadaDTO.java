package com.example.tfg.dto.Bilbioteca.Producto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LineaNormalizadaDTO {
    private ColorDTO color;
    private CategoriaDTO categoria;
    private SubcategoriaDTO subcategoria;
    private GeneroDTO genero;
    private TallaDTO talla;
    private ModeloDTO modelo;

    // Constructor vacío
    public LineaNormalizadaDTO() {}

    // Constructor con todos los campos (opcional)
    public LineaNormalizadaDTO(ColorDTO color, CategoriaDTO categoria,
                               SubcategoriaDTO subcategoria, GeneroDTO genero,
                               TallaDTO talla, ModeloDTO modelo) {
        this.color = color;
        this.categoria = categoria;
        this.subcategoria = subcategoria;
        this.genero = genero;
        this.talla = talla;
        this.modelo = modelo;
    }
}