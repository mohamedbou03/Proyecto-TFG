package com.example.tfg.service.Producto;

import com.example.tfg.dto.ProductoDto;
import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Biblioteca.Atributos.producto.Genero;
import com.example.tfg.model.Biblioteca.Atributos.producto.Modelo;
import com.example.tfg.model.Biblioteca.Atributos.producto.Subcategoria;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.repository.Producto.ProductoRepository;
import com.example.tfg.repository.Producto.ProductoVarianteRepository;
import com.example.tfg.service.Albaran.StockService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.CategoriaService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.GeneroService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.ModeloService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.SubcategoriaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoVarianteRepository productoVarianteRepository;
    private final CategoriaService categoriaService;
    private final ModeloService modeloService;
    private final SubcategoriaService subcategoriaService;
    private final GeneroService generoService;

    public ProductoService(
            StockService stockService,
            ProductoRepository productoRepository,
            ProductoVarianteRepository productoVarianteRepository,
            CategoriaService categoriaService,
            ModeloService modeloService,
            SubcategoriaService subcategoriaService,
            GeneroService generoService) {
        this.productoRepository = productoRepository;
        this.productoVarianteRepository = productoVarianteRepository;
        this.categoriaService = categoriaService;
        this.modeloService = modeloService;
        this.subcategoriaService = subcategoriaService;
        this.generoService = generoService;
    }

    // ===================== CRUD =====================
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    public void deleteById(Integer id) {
        productoRepository.deleteById(id);
    }

    /**
     * Guarda un producto procesando su DTO.
     */
    public void guardarProductoDesdeDto(ProductoDto dto) {
        Producto producto;

        // Si tiene ID, es edición
        if (dto.getId() != null) {
            producto = findById(dto.getId());
        } else {
            // Buscar por combinación única para evitar duplicados
            producto = productoRepository.findByModeloYCategoriaYSubcategoriaYGenero(
                    dto.getModelo(), dto.getCategoria(), dto.getSubcategoria(), dto.getGenero());
            if (producto == null) {
                producto = new Producto();
            }
        }

        // Normalización (igual que antes)
        Categoria categoria = categoriaService.buscaroCrearCategoria(dto.getCategoria().trim());
        Modelo modelo = modeloService.buscarOCrear(dto.getModelo().trim(), dto.getCategoria().trim());
        Genero genero = generoService.buscarOCrear(dto.getGenero().trim());

        producto.setCategoria(categoria);
        producto.setModelo(modelo);
        producto.setGenero(genero);

        String subcategoriaRaw = dto.getSubcategoria() != null ? dto.getSubcategoria().trim() : "";
        Subcategoria subcategoriaFinal = !subcategoriaRaw.isBlank()
                ? subcategoriaService.buscarOCrear(subcategoriaRaw, categoria.getNombreCategoria())
                : subcategoriaService.buscarOCrear("GENERAL", categoria.getNombreCategoria());
        producto.setSubcategoria(subcategoriaFinal);

        producto.setFichaTecnica(dto.getFichaTecnica());
        producto.setDescripcion(dto.getDescripcion());

        productoRepository.save(producto);
    }
    public Producto findById(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
    }

    public List<Producto> findAllConDetalles() {
        return productoRepository.findAllConDetalles();
    }

    public ProductoDto mapToDto(Producto producto) {
        ProductoDto dto = new ProductoDto();

        dto.setId(producto.getId());
        dto.setCategoria(producto.getCategoria() != null
                ? producto.getCategoria().getNombreCategoria()
                : null);

        dto.setSubcategoria(producto.getSubcategoria() != null
                ? producto.getSubcategoria().getNombreSubcategoria()
                : null);

        dto.setModelo(producto.getModelo() != null
                ? producto.getModelo().getNombreModelo()
                : null);

        dto.setGenero(producto.getGenero() != null
                ? producto.getGenero().getNombreGenero()
                : null);

        dto.setFichaTecnica(producto.getFichaTecnica());
        dto.setDescripcion(producto.getDescripcion());
        dto.setActivo(producto.isActivo());

        return dto;
    }

    public Producto findByIdConModelo(Integer id) {
        return productoRepository.findByIdConModelo(id);
    }

    public Producto findByIdConDetalles(Integer id) {
        return productoRepository.findByIdConDetalles(id);
    }

    public Producto buscarOcrear(String nCategoria, String nModelo, String nSubcategoria, String nGenero) {
        Producto producto = productoRepository.findByModeloYCategoriaYSubcategoriaYGenero(nModelo, nCategoria, nSubcategoria, nGenero);
        if (producto == null) {
            producto = new Producto();
            Categoria categoria = categoriaService.buscaroCrearCategoria(nCategoria);
            Modelo modelo = modeloService.buscarOCrear(nModelo, nCategoria);
            Subcategoria subcategoria = subcategoriaService.buscarOCrear(nSubcategoria, nCategoria);
            Genero genero = generoService.buscarOCrear(nGenero);

            producto.setCategoria(categoria);
            producto.setModelo(modelo);
            producto.setSubcategoria(subcategoria);
            producto.setGenero(genero);
            producto.setActivo(false);
        }
        return productoRepository.save(producto);
    }

    public List<Producto> buscarFiltrado(String categoria, String subcategoria, String modelo, String genero, String termino) {
        String cat = (categoria != null && !categoria.trim().isEmpty()) ? categoria.trim() : null;
        String sub = (subcategoria != null && !subcategoria.trim().isEmpty()) ? subcategoria.trim() : null;
        String mod = (modelo != null && !modelo.trim().isEmpty()) ? modelo.trim() : null;
        String gen = (genero != null && !genero.trim().isEmpty()) ? genero.trim() : null;
        String term = (termino != null && !termino.trim().isEmpty()) ? termino.trim() : null;

        // 1. Obtener productos con filtros exactos (sin término libre)
        List<Producto> productos = productoRepository.buscarPorFiltrosExactos(cat, sub, mod, gen);

        // 2. Aplicar filtro de búsqueda libre (tokens) en memoria, como en stock
        if (term != null && !term.isEmpty()) {
            String[] palabras = term.toLowerCase().split("\\s+");
            productos = productos.stream().filter(p -> {
                // Construir cadena buscable con todos los campos relevantes
                String searchable = (p.getModelo() != null ? p.getModelo().getNombreModelo() : "") + " " +
                        (p.getCategoria() != null ? p.getCategoria().getNombreCategoria() : "") + " " +
                        (p.getSubcategoria() != null ? p.getSubcategoria().getNombreSubcategoria() : "") + " " +
                        (p.getGenero() != null ? p.getGenero().getNombreGenero() : "") + " " +
                        (p.getDescripcion() != null ? p.getDescripcion() : "");
                searchable = searchable.toLowerCase();
                for (String palabra : palabras) {
                    if (!searchable.contains(palabra)) return false;
                }
                return true;
            }).collect(Collectors.toList());
        }
        return productos;
    }
    @Transactional
    public void toggleActivo(Integer id) {
        Producto producto = productoRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Producto no encontrado con ID: " + id)
        );

        boolean nuevoEstado = !producto.isActivo();
        producto.setActivo(nuevoEstado);
        productoRepository.save(producto);

        if (!nuevoEstado) {
            productoVarianteRepository.findByProductoId(id)
                    .forEach(variante -> {
                        variante.setActivo(false);
                        productoVarianteRepository.save(variante);
                    });
        }
    }

    public long contarActivos() {
        return productoRepository.countByActivoTrue();
    }
}