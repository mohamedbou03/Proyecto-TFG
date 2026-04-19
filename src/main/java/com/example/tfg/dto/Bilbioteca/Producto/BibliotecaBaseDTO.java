package com.example.tfg.dto.Bilbioteca.Producto;

import com.example.tfg.enums.EstadoNormalizacion;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class BibliotecaBaseDTO {
    private String valorBruto;
    private String valorNormalizado;
    private EstadoNormalizacion estado;
    private List<String> sugerencias;

    public String getValorFinal() {
            return valorNormalizado;

    }

    }
