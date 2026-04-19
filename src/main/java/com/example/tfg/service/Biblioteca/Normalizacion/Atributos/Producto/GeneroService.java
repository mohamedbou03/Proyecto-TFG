package com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto;

import com.example.tfg.dto.Bilbioteca.Producto.GeneroDTO;
import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Biblioteca.Atributos.producto.Genero;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.GeneroRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GeneroService {

    private final GeneroRepository generoRepository;

    public GeneroService(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    /* =========================
       CRUD BÁSICO
       ========================= */

    public List<Genero> obtenerTodos() {
        return generoRepository.findAll();
    }

    public Genero obtenerPorId(Integer id) {
        return generoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Género no encontrado con id: " + id));
    }

    public void eliminarGenero(Integer id) {
        generoRepository.deleteById(id);
    }

    public Optional<Genero> findById(Integer generoId) {
        return generoRepository.findById(generoId);
    }

    /* =========================
       CREACIÓN / BÚSQUEDA
       ========================= */


    public List<Genero> buscarPorContenido(String nombre) {
        return generoRepository.findByNombreGeneroContainingIgnoreCase(nombre);
    }

    /* =========================
       NORMALIZACIÓN OCR
       ========================= */
    /* =========================
       NORMALIZACIÓN OCR
       ========================= */
    public GeneroDTO normalizarGenero(String nombreGenero) {

        GeneroDTO dto = new GeneroDTO();
        dto.setValorBruto(nombreGenero);

        // 1️⃣ Limpieza inicial y control de Nulos/Vacíos
        // Usamos trim() para que " " (espacio) se considere vacío
        String limpio = (nombreGenero == null) ? "" : nombreGenero.trim().toUpperCase();

        // 2️⃣ Regla de negocio: vacío o null → UNISEX
        if (limpio.isEmpty()) {
            dto.setValorNormalizado("UNISEX");
            dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
            // Importante: rellenar sugerencias incluso si está vacío para que el select funcione
            dto.setSugerencias(obtenerSugerencias(""));
            return dto;
        }

        // 3️⃣ Normalización del texto (ya está en mayúsculas por el paso 1)
        String valorNormalizado = limpio;

        // 4️⃣ Coincidencia exacta en BD
        Genero generoExacto = generoRepository.findByNombreGeneroIgnoreCase(valorNormalizado);

        if (generoExacto != null) {
            dto.setValorNormalizado(generoExacto.getNombreGenero());
            dto.setEstado(EstadoNormalizacion.EXACTO);
            dto.setSugerencias(obtenerSugerencias(valorNormalizado));
            return dto;
        }

        // 5️⃣ Heurística si no hay coincidencia exacta
        String generoInferido = determinarGeneroPorHeuristica(valorNormalizado);

        dto.setValorNormalizado(generoInferido);
        dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
        dto.setEsNuevo(true);
        dto.setSugerencias(obtenerSugerencias(valorNormalizado));

        return dto;
    }

    /* =========================
       MÉTODOS AUXILIARES
       ========================= */

    private List<String> obtenerSugerencias(String nombreGenero) {
        return generoRepository.findTop5ByNombreGeneroContainingIgnoreCaseOrderByNombreGeneroAsc(nombreGenero)
                .stream()
                .map(Genero::getNombreGenero)
                .toList();
    }

    private String normalizar(String nombre) {
        return nombre.trim().toUpperCase();
    }

    private String determinarGeneroPorHeuristica(String valor) {
        if (valor == null || valor.isBlank()) return "UNISEX";

        String v = valor.toUpperCase();

        if (v.matches(".*\\b(WOMAN|WOMEN|MUJER|FEMALE|CHICA|FEM)\\b.*") || v.equals("F")) {
            return "MUJER";
        }

        if (v.matches(".*\\b(MAN|MEN|HOMBRE|MALE|VARON|BOY|MASC)\\b.*")
                || v.equals("M") || v.equals("H")) {
            return "HOMBRE";
        }

        if (v.matches(".*\\b(NIÑO|NINO|CHILD|KID|INFANT|BEBE|BABY)\\b.*")) {
            return "NIÑO";
        }

        return "UNISEX";
    }

    @Transactional
    public Genero buscarOCrear(String nombreGenero) {

        if (nombreGenero == null || nombreGenero.isBlank()) {
            throw new IllegalArgumentException("El género no puede estar vacío");
        }

        String normalizado = nombreGenero.trim();

        if (generoRepository
                .findByNombreGeneroIgnoreCase(nombreGenero) == null) {
            Genero genero = new Genero();
            genero.setNombreGenero(normalizado);
            return  generoRepository.save(genero);
        }else{
            return generoRepository.save(generoRepository.findByNombreGeneroIgnoreCase(nombreGenero));

        }


    }

    public List<Genero> buscar(String termino) {
        return generoRepository.findByNombreGeneroContainingIgnoreCase(termino);
    }

}
