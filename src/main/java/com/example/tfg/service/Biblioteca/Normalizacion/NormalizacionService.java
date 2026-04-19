package com.example.tfg.service.Biblioteca.Normalizacion;

import com.example.tfg.dto.Bilbioteca.Albaran.ProveedorDTO;
import com.example.tfg.dto.Bilbioteca.Producto.*;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Albaran.ProveedorService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.*;
import com.example.tfg.service.Bilbioteca.Normalizacion.Atributos.Producto.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Service
@Getter
@Setter
public class NormalizacionService {


    private final ColorService colorService;
    private final CategoriaService categoriaService;
    private final SubcategoriaService subcategoriaService;
    private final GeneroService generoService;
    private final TallaService tallaService;
    private final ModeloService modeloService;
    private final ProveedorService proveedorService;

    public NormalizacionService(
            ColorService colorService,
            CategoriaService categoriaService,
            SubcategoriaService subcategoriaService,
            GeneroService generoService,
            TallaService tallaService,
            ModeloService modeloService,
            ProveedorService proveedorService
    ) {
        this.colorService = colorService;
        this.categoriaService = categoriaService;
        this.subcategoriaService = subcategoriaService;
        this.generoService = generoService;
        this.tallaService = tallaService;
        this.modeloService = modeloService;
        this.proveedorService = proveedorService;
    }


    /* =======================
       NORMALIZACIÓN SIMPLE
       ======================= */

    public String normalizarTexto(String texto) {
        if (texto == null || texto.isBlank()) return null;

        return texto.toUpperCase().replaceAll("[^A-ZÁÉÍÓÚÑ0-9 ]", "") // conserva tildes y Ñ
                .replaceAll("\\s+", " ").trim();
    }

    /* =======================
       NORMALIZACIÓN CON BBDD
       ======================= */


    public ColorDTO normalizarColor(String textoOCR) {
        return colorService.normalizarColor(textoOCR);
    }

    public CategoriaDTO normalizarCategoria(String textoOCR) {
        return categoriaService.normalizarCategoria(textoOCR);
    }

    public SubcategoriaDTO normalizarSubcategoria(String textoOCR) {
        return subcategoriaService.normalizarSubcategoria(textoOCR);

    }

    public GeneroDTO normalizarGenero(String textoOCR) {
        return generoService.normalizarGenero(textoOCR);
    }

    public TallaDTO normalizarTalla(String textoOCR) {
        return tallaService.normalizarTalla(textoOCR);
    }

    public ModeloDTO normalizarModelo(String textoOCR) {
        return modeloService.normalizarModelo(textoOCR);
    }

    public ProveedorDTO normalizarProveedor(String textoOCR) {
        return proveedorService.normalizarProveedor(textoOCR);
    }


    /* =======================
       CANTIDAD
       ======================= */
    public Integer normalizarCantidad(Object cantidadBruto) {
        if (cantidadBruto == null) return 0;

        try {
            if (cantidadBruto instanceof Number) return ((Number) cantidadBruto).intValue();
            String soloNumeros = cantidadBruto.toString().replaceAll("[^0-9]", "");
            return soloNumeros.isEmpty() ? 0 : Integer.parseInt(soloNumeros);
        } catch (NumberFormatException e) {
            return 0;
        }
    }



}
