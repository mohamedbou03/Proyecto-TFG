package com.example.tfg.dto.Bilbioteca.Producto;

import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Subcategoria;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class SubcategoriaDTO extends BibliotecaBaseDTO  {

    // Valor original detectado o proveniente de la base de datos
    private String valorBruto;

    // Valor editable en la UI (propuesta de normalización)
    private String valorNormalizado;

    // Indica si este valor no existía previamente en la BBDD → para marcar amarillo
    private EstadoNormalizacion estado;

    // Lista de sugerencias desde la BBDD para desplegable opcional
    private List<String> sugerencias;

}
