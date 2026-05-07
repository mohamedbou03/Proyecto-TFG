package com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto;

import com.example.tfg.dto.Bilbioteca.Producto.ColorDTO;
import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Biblioteca.Alias.Atributos.ColorAlias;
import com.example.tfg.model.Biblioteca.Atributos.producto.Color;
import com.example.tfg.repository.Biblioteca.Alias.Producto.ColorAliasRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.ColorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColorService {

    private final ColorRepository colorRepository;
    private final ColorAliasRepository colorAliasRepository;

    public ColorService(ColorRepository colorRepository, ColorAliasRepository colorAliasRepository) {
        this.colorRepository = colorRepository;
        this.colorAliasRepository = colorAliasRepository;
    }

    /* =========================
       CONSULTAS
       ========================= */

    public List<Color> obtenerTodos() {
        return colorRepository.findAll();
    }

    public Color buscarPorId(Integer id) {
        return colorRepository.findById(id).orElse(null);
    }

    public Color buscarPorNombre(String nombre) {
        return colorRepository.findByNombreColorIgnoreCase(normalizar(nombre));
    }

    /* =========================
       CREACIÓN Y BÚSQUEDA
       ========================= */

    public Color buscarOCrear(String nombreColor) {
        if (nombreColor == null || nombreColor.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del color no puede estar vacío");
        }

        String colorNormalizado = normalizar(nombreColor);

        Color existente = colorRepository.findByNombreColorIgnoreCase(colorNormalizado);
        if (existente != null) {
            return existente;
        }

        // No existe → creamos un nuevo color
        Color nuevoColor = new Color();
        nuevoColor.setNombreColor(colorNormalizado);
        return colorRepository.save(nuevoColor);
    }

    /* =========================
       NORMALIZACIÓN PARA DTO
       ========================= */

    public ColorDTO normalizarColor(String nombreColor) {

        ColorDTO dto = new ColorDTO();

        if (nombreColor == null || nombreColor.isBlank()) {
            dto.setValorBruto(nombreColor);
            dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
            return dto;
        }

        dto.setValorBruto(nombreColor);
        String valor = normalizar(nombreColor);

        // 1. Buscar color exacto
        Color color = colorRepository.findByNombreColorIgnoreCase(valor);
        if (color != null) {
            dto.setValorNormalizado(color.getNombreColor());
            dto.setEstado(EstadoNormalizacion.EXACTO);
            return dto;
        }

        // 2. Buscar alias
        ColorAlias alias = colorAliasRepository.findByValorBrutoIgnoreCase(valor);
        if (alias != null) {
            dto.setValorNormalizado(alias.getColor().getNombreColor());
            dto.setEstado(EstadoNormalizacion.ALIAS);
            return dto;
        }

        // 3. Valor nuevo
        dto.setValorNormalizado(valor);
        dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);

        // 4. Sugerencias de colores similares
        dto.setSugerencias(
                colorRepository.findTop5ByNombreColorContainingIgnoreCaseOrderByNombreColorAsc(nombreColor)
                        .stream()
                        .map(Color::getNombreColor)
                        .toList()
        );

        return dto;
    }

    public Color persistir(ColorDTO dto) {
        if (dto == null || dto.getValorNormalizado() == null) return null;

        Color existente = colorRepository.findByNombreColorIgnoreCase(dto.getValorNormalizado());
        if (existente != null) return existente;

        Color color = new Color();
        color.setNombreColor(dto.getValorNormalizado());
        return colorRepository.save(color);
    }

    /* =========================
       UTILIDADES
       ========================= */

    private String normalizar(String nombre) {
        return nombre.trim().toUpperCase();
    }

    public List <Color> findAll() {
        return colorRepository.findAll();
    }

    public void eliminar(Color exactoBruto) {
        colorRepository.delete(exactoBruto);
    }
}
