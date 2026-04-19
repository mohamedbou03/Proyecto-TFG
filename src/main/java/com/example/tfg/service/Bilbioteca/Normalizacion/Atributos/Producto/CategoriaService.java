package com.example.tfg.service.Bilbioteca.Normalizacion.Atributos.Producto;

import com.example.tfg.dto.Bilbioteca.Producto.CategoriaDTO;
import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Bilbioteca.Alias.Atributos.CategoriaAlias;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Categoria;
import com.example.tfg.repository.Bilbioteca.Alias.Producto.CategoriaAliasRepository;
import com.example.tfg.repository.Bilbioteca.Atributos.Producto.CategoriaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaAliasRepository categoriaAliasRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, CategoriaAliasRepository categoriaAliasRepository) {
        this.categoriaRepository = categoriaRepository;
        this.categoriaAliasRepository = categoriaAliasRepository;
    }

    /**
     * Devuelve todas las categorías disponibles en la base de datos.
     */
    public List<Categoria> obtenerTodasCategorias() {
        return categoriaRepository.findAll();
    }

    /**
     * Busca una categoría por su id.
     */
    public Optional<Categoria> findById(Integer id) {
        return categoriaRepository.findById(id);
    }

    /**
     * Método alternativo que lanza excepción si no encuentra
     */
    public Categoria obtenerPorId(Integer id) {
        return categoriaRepository.findById(id).orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id));
    }

    /**
     * Crea o actualiza una categoría.
     */
    public Categoria guardarCategoria(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }

    /**
     * Busca una categoría por nombre, si no existe la crea.
     */
    public Categoria buscarOCrear(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
        }

        String nombreLimpio = nombre.trim();

        // CORRECCIÓN: Usar findByNombreCategoria (sin guion bajo)
        Categoria categoriaExistente = categoriaRepository.findByNombreCategoria(nombreLimpio);

        if (categoriaExistente != null) {
            return categoriaExistente;
        }

        Categoria nuevaCategoria = new Categoria();
        nuevaCategoria.setNombreCategoria(nombreLimpio);
        return categoriaRepository.save(nuevaCategoria);
    }

    /**
     * Método adicional: buscar categorías por nombre (contiene)
     */
    public List<Categoria> buscarPorNombre(String nombre) {
        return categoriaRepository.findByNombreCategoriaContainingIgnoreCase(nombre);
    }

    public Categoria buscaroCrearCategoria(String nombreCategoria) {
        if (nombreCategoria == null || nombreCategoria.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
        }

        // Normalizamos el nombre
        String nombreNormalizado = nombreCategoria.trim().toUpperCase();

        // Buscamos si ya existe
        Categoria existente = categoriaRepository.findByNombreCategoriaIgnoreCase(nombreNormalizado);
        if (existente != null) {
            // Si ya existe, devolvemos la categoría existente
            return existente;
        }

        // Si no existe, creamos y guardamos una nueva
        Categoria nueva = new Categoria();
        nueva.setNombreCategoria(nombreNormalizado);
        return categoriaRepository.save(nueva);
    }


    public CategoriaDTO normalizarCategoria(String valorOCR) {

        //primero, buscamos en la bbdd si existe el valor exacto

        CategoriaDTO categoriaDTO = new CategoriaDTO();
        categoriaDTO.setValorBruto(valorOCR);
        Categoria cat = categoriaRepository.findByNombreCategoria(valorOCR);

        if (cat != null ) {

            categoriaDTO.setValorNormalizado(valorOCR);
            categoriaDTO.setEstado(EstadoNormalizacion.EXACTO);

        } else {

            //revisamos si existe algún alias asociado a algún registro exacto
            CategoriaAlias alias = categoriaAliasRepository.findByValorBruto(valorOCR);

            if (alias != null) {

                categoriaDTO.setValorNormalizado(alias.getCategoria().getNombreCategoria());
                categoriaDTO.setEstado(EstadoNormalizacion.ALIAS);

            } else {

                categoriaDTO.setValorNormalizado(valorOCR);
                categoriaDTO.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
                categoriaDTO.setSugerencias(categoriaRepository.findTop5ByNombreCategoriaContainingIgnoreCaseOrderByNombreCategoriaAsc(valorOCR)
                        .stream()
                        .map(Categoria::getNombreCategoria)
                        .collect(Collectors.toList()));

            }
        }

        return categoriaDTO;

    }

    @Transactional
    public Categoria persistir(CategoriaDTO dto) {
        if (dto == null || dto.getValorNormalizado() == null) return null;

        Categoria existente = categoriaRepository.findByNombreCategoriaIgnoreCase(dto.getValorNormalizado());
        if (existente != null) return existente;

        Categoria categoria = new Categoria();
        categoria.setNombreCategoria(dto.getValorNormalizado());
        return categoriaRepository.save(categoria);
    }
    public List<Categoria> buscar(String termino) {
        return categoriaRepository.findByNombreCategoriaContainingIgnoreCase(termino);
    }



}