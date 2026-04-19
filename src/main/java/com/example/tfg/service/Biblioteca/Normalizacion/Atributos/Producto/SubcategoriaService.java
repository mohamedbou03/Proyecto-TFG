package com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto;

import com.example.tfg.dto.Bilbioteca.Producto.SubcategoriaDTO;
import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Biblioteca.Alias.Atributos.SubcategoriaAlias;
import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Biblioteca.Atributos.producto.Subcategoria;
import com.example.tfg.repository.Biblioteca.Alias.Producto.SubcategoriaAliasRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.CategoriaRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.SubcategoriaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubcategoriaService {

    private final SubcategoriaRepository subcategoriaRepository;
    private final SubcategoriaAliasRepository subcategoriaAliasRepository;
    private final CategoriaRepository categoriaRepository;

    public SubcategoriaService(SubcategoriaRepository subcategoriaRepository,
                               SubcategoriaAliasRepository subcategoriaAliasRepository,
                               CategoriaRepository categoriaRepository) {
        this.subcategoriaRepository = subcategoriaRepository;
        this.subcategoriaAliasRepository = subcategoriaAliasRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Subcategoria> obtenerTodas() {
        return subcategoriaRepository.findAll();
    }

    public Subcategoria crearSubcategoria(String nombre, Categoria categoria) {
        if (nombre == null || nombre.trim().isEmpty() || categoria == null) {
            throw new IllegalArgumentException("Nombre y categoría son obligatorios");
        }

        String nombreNormalizado = nombre.trim().toUpperCase();
        Subcategoria existente = subcategoriaRepository.findByNombreSubcategoriaIgnoreCase(nombreNormalizado);
        if (existente != null) return existente;

        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setNombreSubcategoria(nombreNormalizado);
        subcategoria.setCategoria(categoria);
        return subcategoriaRepository.save(subcategoria);
    }

    /**
     * Busca o crea subcategoría según nombre y categoría
     */
    public Subcategoria buscarOCrear(String subcategoria, String nombreCategoria) {
        if (subcategoria == null || subcategoria.trim().isEmpty()) {
        subcategoria = "GENERAL";
        }

        String nombreNormalizado = subcategoria.trim().toUpperCase();

        Subcategoria existente = subcategoriaRepository.findByNombreSubcategoriaIgnoreCase(nombreNormalizado);
        if (existente != null) return existente;

        Categoria categoria = categoriaRepository.findByNombreCategoriaIgnoreCase(nombreCategoria);
        if (categoria == null) {
            throw new IllegalStateException("Categoría no encontrada: " + nombreCategoria);
        }

        Subcategoria nueva = new Subcategoria();
        nueva.setNombreSubcategoria(nombreNormalizado);
        nueva.setCategoria(categoria);
        return subcategoriaRepository.save(nueva);
    }

    public void eliminarSubcategoria(Integer id) {
        subcategoriaRepository.deleteById(id);
    }

    public List<Subcategoria> obtenerPorCategoria(Integer idCategoria) {
        return subcategoriaRepository.findByCategoriaId(idCategoria);
    }

    public List<Subcategoria> buscarPorNombre(String nombre) {
        return subcategoriaRepository.findByNombreSubcategoriaContainingIgnoreCase(nombre);
    }

    public Subcategoria buscarPorNombreExacto(String nombre) {
        return subcategoriaRepository.findByNombreSubcategoria(nombre);
    }

    public Subcategoria obtenerPorId(Integer id) {
        return subcategoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subcategoría no encontrada con id: " + id));
    }

    public SubcategoriaDTO normalizarSubcategoria(String nombreSubcategoria) {
        SubcategoriaDTO dto = new SubcategoriaDTO();

        // 1. Manejo de valores nulos o en blanco (Comportamiento por Defecto)
        if (nombreSubcategoria == null || nombreSubcategoria.isBlank()) {
            dto.setValorBruto(nombreSubcategoria); // También podrías forzar "" si prefieres evitar nulos en BD
            dto.setValorNormalizado("GENERAL");
            dto.setEstado(EstadoNormalizacion.DEFAULT); // <-- Tu sugerencia aplicada aquí
            dto.setSugerencias(List.of());
            return dto;
        }

        // 2. Limpieza del valor de entrada
        String valor = nombreSubcategoria.trim().toUpperCase();
        dto.setValorBruto(valor);

        // 3. Búsqueda exacta
        Subcategoria subcategoria = subcategoriaRepository.findByNombreSubcategoriaIgnoreCase(valor);
        if (subcategoria != null) {
            dto.setValorNormalizado(subcategoria.getNombreSubcategoria());
            dto.setEstado(EstadoNormalizacion.EXACTO);
            return dto; // Retorno temprano para evitar el else anidado
        }

        // 4. Búsqueda por alias
        SubcategoriaAlias alias = subcategoriaAliasRepository.findByValorBrutoIgnoreCase(valor);
        if (alias != null) {
            dto.setValorNormalizado(alias.getSubcategoria().getNombreSubcategoria());
            dto.setEstado(EstadoNormalizacion.ALIAS);
            return dto; // Retorno temprano
        }

        // 5. No encontrado (Manejo de fallos reales)
        dto.setValorNormalizado(valor);
        dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
        dto.setSugerencias(
                subcategoriaRepository.findTop5ByNombreSubcategoriaContainingIgnoreCaseOrderByNombreSubcategoriaAsc(valor)
                        .stream()
                        .map(Subcategoria::getNombreSubcategoria)
                        .collect(Collectors.toList())
        );

        return dto;
    }
    @Transactional
    public Subcategoria persistir(SubcategoriaDTO dto) {
        if (dto == null || dto.getValorNormalizado() == null) return null;

        Subcategoria existente = subcategoriaRepository.findByNombreSubcategoriaIgnoreCase(dto.getValorNormalizado());
        if (existente != null) return existente;

        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setNombreSubcategoria(dto.getValorNormalizado());
        return subcategoriaRepository.save(subcategoria);
    }

    public List<Subcategoria> buscar(String termino) {
        return subcategoriaRepository.findByNombreSubcategoriaContainingIgnoreCase(termino);
    }
}