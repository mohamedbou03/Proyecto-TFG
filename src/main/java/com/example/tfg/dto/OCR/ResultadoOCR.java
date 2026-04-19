package com.example.tfg.dto.OCR;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class ResultadoOCR {

    // Cabecera
    private LocalDate fecha;
    private String nAlbaran;
    private String proveedor;
    private String tipoEntidadOriginal;
    // Texto completo y confianza
    private String textoCompleto;
    private Double confianzaMedia;

    // Líneas extraídas
    private List<LineaOCR> lineas;
}
