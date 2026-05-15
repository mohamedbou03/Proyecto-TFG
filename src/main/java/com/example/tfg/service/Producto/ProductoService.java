package com.example.tfg.service.Producto;

import com.example.tfg.dto.ProductoDTO;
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
import java.util.Optional;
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
    /**
     * Guarda un producto procesando su DTO.
     * @return true si el producto ya existía (actualización), false si fue creado nuevo.
     */

    /**
     * Guarda un producto procesando su DTO.
     * @return Optional con mensaje de error si el producto ya existe y no se puede crear/editar.
     */
    public Optional<String> guardarProductoDesdeDto(ProductoDTO dto) {
        // 1. Normalizar valores de entrada
        String modeloNorm = dto.getModelo().trim();
        String categoriaNorm = dto.getCategoria().trim();
        String generoNorm = dto.getGenero().trim();

        String subcatRaw = dto.getSubcategoria() != null ? dto.getSubcategoria().trim() : "";
        String subcategoriaNorm = !subcatRaw.isBlank() ? subcatRaw : "GENERAL";

        // 2. Buscar productos existentes con los valores normalizados
        List<Producto> existentes = productoRepository.findByModeloYCategoriaYSubcategoriaYGenero(
                modeloNorm, categoriaNorm, subcategoriaNorm, generoNorm
        );

        // 3. Si existe al menos uno, evaluar si es conflicto
        if (!existentes.isEmpty()) {
            // Si estamos editando (tiene ID) y el ID coincide con alguno de los existentes, es válido
            if (dto.getId() != null) {
                boolean mismoId = existentes.stream().anyMatch(p -> p.getId().equals(dto.getId()));
                if (!mismoId) {
                    return Optional.of("Ya existe otro producto con el mismo modelo, categoría, subcategoría y género.");
                }
                // Si el ID coincide, continuamos con la edición
            } else {
                // Es creación y ya existe → bloquear
                return Optional.of("Ya existe un producto con esa combinación. No se puede crear un duplicado.");
            }
        }

        // 4. Obtener producto existente (si edición) o crear nuevo
        Producto producto;
        if (dto.getId() != null) {
            producto = findById(dto.getId());
        } else {
            producto = new Producto();
            producto.setActivo(true);
        }

        // 5. Obtener o crear entidades relacionadas
        Categoria categoria = categoriaService.buscaroCrearCategoria(categoriaNorm);
        Modelo modelo = modeloService.buscarOCrear(modeloNorm, categoriaNorm);
        Genero genero = generoService.buscarOCrear(generoNorm);

        producto.setCategoria(categoria);
        producto.setModelo(modelo);
        producto.setGenero(genero);

        Subcategoria subcategoriaFinal = !subcatRaw.isBlank()
                ? subcategoriaService.buscarOCrear(subcatRaw, categoria.getNombreCategoria())
                : subcategoriaService.buscarOCrear("GENERAL", categoria.getNombreCategoria());
        producto.setSubcategoria(subcategoriaFinal);

        producto.setFichaTecnica(dto.getFichaTecnica());
        producto.setDescripcion(dto.getDescripcion());

        productoRepository.save(producto);
        return Optional.empty();
    }


    public Producto findById(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
    }

    public List<Producto> findAllConDetalles() {
        return productoRepository.findAllConDetalles();
    }

    public ProductoDTO mapToDto(Producto producto) {
        ProductoDTO dto = new ProductoDTO();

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
        List<Producto> existentes = productoRepository.findByModeloYCategoriaYSubcategoriaYGenero(
                nModelo, nCategoria, nSubcategoria, nGenero
        );
        Producto producto = existentes.isEmpty() ? null : existentes.get(0);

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

        List<Producto> productos = productoRepository.buscarPorFiltrosExactos(cat, sub, mod, gen);

        if (term != null && !term.isEmpty()) {
            String[] palabras = term.toLowerCase().split("\\s+");
            productos = productos.stream().filter(p -> {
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

    public Producto buscarExistente(String nCategoria, String nModelo, String nSubcategoria, String nGenero) {
        List<Producto> existentes = productoRepository.findByModeloYCategoriaYSubcategoriaYGenero(
                nModelo, nCategoria, nSubcategoria, nGenero);
        return existentes.isEmpty() ? null : existentes.get(0);
    }
}