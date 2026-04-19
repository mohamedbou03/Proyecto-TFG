package com.example.tfg.service.Bilbioteca.Normalizacion.Atributos.Producto;

import com.example.tfg.dto.Bilbioteca.Producto.ModeloDTO;
import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Bilbioteca.Alias.Atributos.ModeloAlias;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Modelo;
import com.example.tfg.repository.Bilbioteca.Alias.Producto.ModeloAliasRepository;
import com.example.tfg.repository.Bilbioteca.Atributos.Producto.CategoriaRepository;
import com.example.tfg.repository.Bilbioteca.Atributos.Producto.ModeloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ModeloService {

    private final ModeloRepository modeloRepository;
    private final ModeloAliasRepository modeloAliasRepository;
    private final CategoriaRepository categoriaRepository;

    public ModeloService(ModeloRepository modeloRepository, ModeloAliasRepository modeloAliasRepository, CategoriaRepository categoriaRepository) {
        this.modeloRepository = modeloRepository;
        this.modeloAliasRepository = modeloAliasRepository;
        this.categoriaRepository = categoriaRepository;
    }

    /* =========================
       CONSULTAS BÁSICAS
       ========================= */
    public List<Modelo> obtenerTodos() {
        return modeloRepository.findAll();
    }

    public Modelo obtenerPorId(Integer id) {
        return modeloRepository.findById(id); // devuelve null si no existe
    }


    /* =========================
       CREACIÓN / BÚSQUEDA
       ========================= */
    public Modelo buscarOCrear(String nombreModelo, String nombreCategoria) {
        if (nombreModelo == null || nombreModelo.isBlank()) {
            throw new IllegalArgumentException("El nombre del modelo no puede estar vacío");
        }

        String normalizado = normalizar(nombreModelo);

        // Buscamos si ya existe el modelo
        Modelo modeloExistente = modeloRepository.findByNombreModeloIgnoreCase(normalizado);
        if (modeloExistente != null) {
            return modeloExistente;
        }

        // Buscamos o creamos la categoría
        Categoria categoria = categoriaRepository.findByNombreCategoria(nombreCategoria);
        if (categoria == null) {
            categoria = new Categoria();
            categoria.setNombreCategoria(nombreCategoria);
            categoria = categoriaRepository.save(categoria);
        }

        // Creamos y guardamos el nuevo modelo
        Modelo nuevo = new Modelo();
        nuevo.setNombreModelo(normalizado);
        nuevo.setCategoria(categoria); // ← IMPORTANTE: asignamos la categoría

        return modeloRepository.save(nuevo);
    }



    /* =========================
       NORMALIZACIÓN OCR
       ========================= */
    public ModeloDTO normalizarModelo(String nombreModelo) {
        ModeloDTO dto = new ModeloDTO();

        // 0️⃣ Seguridad mínima
        if (nombreModelo == null || nombreModelo.isBlank()) {
            dto.setValorBruto(nombreModelo);
            dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
            return dto;
        }

        // 1️⃣ Guardamos valor bruto real
        dto.setValorBruto(nombreModelo);

        // 2️⃣ Normalización técnica
        String valor = normalizar(nombreModelo);

        // 3️⃣ Coincidencia exacta
        Modelo modelo = modeloRepository.findByNombreModeloIgnoreCase(valor);
        if (modelo != null) {
            dto.setValorNormalizado(modelo.getNombreModelo());
            dto.setEstado(EstadoNormalizacion.EXACTO);
            return dto;
        }

        // 4️⃣ Alias
        ModeloAlias alias = modeloAliasRepository.findByValorBrutoIgnoreCase(valor);
        if (alias != null) {
            dto.setValorNormalizado(alias.getModelo().getNombreModelo());
            dto.setEstado(EstadoNormalizacion.ALIAS);
            return dto;
        }

        // 5️⃣ Valor totalmente nuevo
        dto.setValorNormalizado(valor);
        dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);

        // 6️⃣ Sugerencias top 5
        dto.setSugerencias(modeloRepository
                .findTop5ByNombreModeloContainingIgnoreCaseOrderByNombreModeloAsc(nombreModelo)
                .stream()
                .map(Modelo::getNombreModelo)
                .collect(Collectors.toList())
        );

        return dto;
    }

    /* =========================
       MÉTODOS AUXILIARES
       ========================= */
    private String normalizar(String nombre) {
        return nombre.trim().toUpperCase();
    }

    @Transactional
    public Modelo persistir(ModeloDTO dto) {
        if (dto == null || dto.getValorNormalizado() == null) return null;

        Modelo existente = modeloRepository.findByNombreModeloIgnoreCase(dto.getValorNormalizado());
        if (existente != null) return existente;

        Modelo modelo = new Modelo();
        modelo.setNombreModelo(dto.getValorNormalizado());
        return modeloRepository.save(modelo);
    }

    public List<Modelo> buscar(String termino) {
        return modeloRepository.findByNombreModeloContainingIgnoreCase(termino);
    }


}
