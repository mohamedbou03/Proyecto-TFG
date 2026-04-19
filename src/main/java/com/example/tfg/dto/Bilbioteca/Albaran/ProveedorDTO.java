package com.example.tfg.dto.Bilbioteca.Albaran;


import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Bilbioteca.Atributos.albaran.Proveedor;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Categoria;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class ProveedorDTO implements Serializable {

    // Valor original de la entidad (lo que viene de la base de datos o del OCR)
    private String valorBruto;

    // Valor que se puede editar en la UI (normalizado o modificado)
    private String valorNormalizado;

    // Indica si el valor no existe en la BBDD → para resaltar amarillo
    private EstadoNormalizacion estado;

    // Lista de sugerencias que coinciden parcialmente (para desplegable)
    private List<String> sugerencias;

}
