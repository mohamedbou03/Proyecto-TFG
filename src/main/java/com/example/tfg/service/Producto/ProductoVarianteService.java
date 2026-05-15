package com.example.tfg.service.Producto;

import com.example.tfg.dto.ProductoDTO;
import com.example.tfg.dto.ProductoVarianteDTO;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.example.tfg.model.Albaran.Stock;
import com.example.tfg.model.Biblioteca.Atributos.producto.*;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.model.Producto.ProductoVariante;
import com.example.tfg.repository.Albaran.StockRepository;
import com.example.tfg.repository.Producto.ProductoRepository;
import com.example.tfg.repository.Producto.ProductoVarianteRepository;
import com.example.tfg.service.Albaran.StockService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.CategoriaService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.ColorService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.GeneroService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.TallaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductoVarianteService {

    private final ProductoVarianteRepository productoVarianteRepository;
    private final ProductoRepository productoRepository;

    private final ColorService colorService;
    private final TallaService tallaService;
    private final GeneroService generoService;
    private final ProductoService productoService;
    private final StockService stockService;
    private final StockRepository stockRepository;
    public ProductoVarianteService(
            ProductoVarianteRepository productoVarianteRepository,
            ProductoRepository productoRepository,


            ProductoService productoService, CategoriaService categoriaService, ColorService colorService, TallaService tallaService, GeneroService generoService, StockService stockService, StockRepository stockRepository) {
        this.productoVarianteRepository = productoVarianteRepository;
        this.productoRepository = productoRepository;
        this.colorService = colorService;
        this.tallaService = tallaService;
        this.generoService = generoService;
        this.productoService = productoService;
        this.stockService = stockService;
        this.stockRepository = stockRepository;
    }

    public Optional<ProductoVariante> findById(Integer id) {
        return productoVarianteRepository.findById(id);
    }

    public ProductoVariante obtenerPorId(Integer id) {
        return productoVarianteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Variante no encontrada con ID: " + id));
    }

    public List<ProductoVariante> getVariantesByProductoId(Integer idProducto) {
        return productoVarianteRepository.findByProductoId(idProducto);
    }

    public void saveProductoVariante(ProductoVariante variante) {
        productoVarianteRepository.save(variante);
    }

    public void deleteVariante(Integer id) {
        if (!productoVarianteRepository.existsById(id))
            throw new IllegalArgumentException("Variante no encontrada con ID: " + id);
        productoVarianteRepository.deleteById(id);
    }

    /**
     * Método central: obtiene o crea variante desde atributos normalizados
     */
    @Transactional

    public ProductoVariante obtenerOCrearDesdeLinea(AlbaranLinea linea) {

        Producto producto = productoService.buscarOcrear(linea.getCategoria(), linea.getModelo(), linea.getSubcategoria(), linea.getGenero());
        ProductoVariante productoVariante = this.obtenerOcrear(producto, linea.getColor(), linea.getTalla(),  linea.getGenero(),linea.getCategoria());

        Stock stock = stockService.buscarOcrear(productoVariante, linea.getCantidad());
        productoVariante.setStock(stock);
        stockRepository.save(stock);
        productoRepository.save(producto);
        return productoVarianteRepository.save(productoVariante);
    }


    public ProductoVariante obtenerOcrear(Producto producto, String nombreColor,String nombreTalla,String nombreGenero,String nombreCategoria) {

        Color color = colorService.buscarOCrear(nombreColor);
        Talla talla = tallaService.buscarOCrear(nombreTalla,nombreCategoria);
        Genero genero = generoService.buscarOCrear(nombreGenero);

                    ProductoVariante variante = productoVarianteRepository.findByProductoAndColorAndTallaAndGenero(producto,color,talla,genero);
                    if(variante==null){
                        variante = new ProductoVariante();
                        variante.setProducto(producto);
                        variante.setColor( color);
                        variante.setTalla(talla);
                        variante.setGenero(genero);
                        variante.setActivo(false);
                    }

                    variante = productoVarianteRepository.save(variante);


        //se crea asignación Stock
                    Stock nuevo = stockService.buscarOcrear(variante,   0);
                    stockRepository.save(nuevo);
              return productoVarianteRepository.save(variante);
    }

    public void crearVariante(ProductoVariante variante) {
        productoVarianteRepository.save(variante);
    }

    public ProductoVariante findProductoVarianteById(Integer idVariante) {
        return productoVarianteRepository.findProductoVarianteById(idVariante);
    }

    public ProductoDTO obtenerProductoDtoPorId(Integer id) {
        // Trae el producto completo
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setCategoria(producto.getCategoria().getNombreCategoria());
        dto.setSubcategoria(producto.getSubcategoria() != null ? producto.getSubcategoria().getNombreSubcategoria() : null);
        dto.setModelo(producto.getModelo() != null ? producto.getModelo().getNombreModelo() : null);
        dto.setGenero(producto.getGenero() != null ? producto.getGenero().getNombreGenero() : null);
        dto.setFichaTecnica(producto.getFichaTecnica());
        dto.setDescripcion(producto.getDescripcion());

        // Aquí evitamos lazy: contamos variantes con query
        dto.setNumeroVariantes(productoRepository.countVariantesByProductoId(producto.getId()));

        return dto;
    }
    public Producto findByIdConModelo(Integer id) {
        return productoRepository.findByIdConModelo(id);
    }

    public List<ProductoVarianteDTO> getVariantesDtoByProductoId(Integer idProducto) {
        return productoVarianteRepository.findVariantesDtoByProductoId(idProducto);
    }

    @Transactional(readOnly = true)
    public ProductoVariante obtenerPorIdConRelaciones(Integer idVariante) {
        return productoVarianteRepository.findByIdConRelaciones(idVariante)
                .orElseThrow(() -> new RuntimeException("Variante no encontrada"));
    }


    public boolean existeOtraVarianteMismaTallaColorGenero(Integer id, Integer idVariante, Color colorObj, Integer id1, Integer id2) {
        return productoVarianteRepository.existeOtraVarianteMismaTallaColorGenero(id, idVariante, colorObj, id1, id2);
    }

    /**
     * Actualiza los datos de una variante existente.
     * Lanza RuntimeException si la combinación de atributos ya existe en otra variante.
     */
    public ProductoVariante actualizarVariante(Integer idVariante, String colorNombre, String tallaNombre, Double precio) {
        // 1. Obtener la variante actual con sus relaciones
        ProductoVariante variante = obtenerPorIdConRelaciones(idVariante);
        Producto producto = variante.getProducto();

        // 2. Normalizar/Buscar Atributos usando tus servicios existentes
        Color colorObj = colorService.buscarOCrear(colorNombre.trim().toLowerCase());
        Talla tallaObj = tallaService.buscarOCrear(tallaNombre.trim().toUpperCase(), producto.getCategoria().getNombreCategoria());
        // El género se mantiene del producto original según tu lógica actual
        Genero generoObj = producto.getGenero();

        // 3. Validar si ya existe OTRA variante con estos mismos datos
        boolean existe = productoVarianteRepository.existeOtraVarianteMismaTallaColorGenero(
                producto.getId(), idVariante, colorObj, generoObj.getId(), tallaObj.getId()
        );

        if (existe) {
            throw new IllegalStateException("Ya existe una variante con la combinación: " +
                    colorNombre + " / " + tallaNombre);
        }

        // 4. Actualizar campos
        variante.setColor(colorObj);
        variante.setTalla(tallaObj);
        variante.setPrecio(java.math.BigDecimal.valueOf(precio));

        return productoVarianteRepository.save(variante);
    }

    public void toggleActivo(Integer id) {
        ProductoVariante p = productoVarianteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Variante no encontrada"));

        // Lógica de validación:
        // Si la variante está DESACTIVADA y se intenta ACTIVAR...
        if (!p.isActivo()) {
            // ...comprobamos si el producto padre está activo
            if (!p.getProducto().isActivo()) {
                throw new IllegalStateException("El producto padre no esta activo");
            }
        }

        p.setActivo(!p.isActivo());
        productoVarianteRepository.save(p);
    }

    // Para las estadísticas de la cabecera
    public long contarActivos() {
        return productoVarianteRepository.countByActivoTrue();
    }

    @Transactional
    public ProductoVariante agregarVarianteManual(Integer idProducto, String colorNombre, String tallaNombre, Double precio, String generoNombre) {

        // 1. Obtener el producto
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + idProducto));

        // 2. Normalizar o crear los atributos (reutilizamos tu lógica existente)
        Color colorObj = colorService.buscarOCrear(colorNombre.trim());
        Talla tallaObj = tallaService.buscarOCrear(tallaNombre.trim(), producto.getCategoria().getNombreCategoria());
        Genero generoObj = generoService.buscarOCrear(generoNombre.trim());

        // 3. Validar duplicado exacto
        ProductoVariante existe = productoVarianteRepository.findByProductoAndColorAndTallaAndGenero(producto, colorObj, tallaObj, generoObj);

        if (existe != null) {
            // Esta excepción será capturada por el controlador para mostrar el Modal
            throw new IllegalStateException("La variante '" + colorNombre.trim() + " - " + tallaNombre.trim() + "' ya existe para este producto.");
        }

        // 4. Crear la nueva variante
        ProductoVariante nuevaVariante = new ProductoVariante();
        nuevaVariante.setProducto(producto);
        nuevaVariante.setColor(colorObj);
        nuevaVariante.setTalla(tallaObj);
        nuevaVariante.setGenero(generoObj);
        nuevaVariante.setPrecio(java.math.BigDecimal.valueOf(precio));
        nuevaVariante.setActivo(false); // Oculta por defecto hasta que le metan stock/fotos

        nuevaVariante = productoVarianteRepository.save(nuevaVariante);

        // 5. Generar la entrada en la tabla Stock (cantidad = 0)
        Stock nuevoStock = stockService.buscarOcrear(nuevaVariante, 0);
        stockRepository.save(nuevoStock);

        return nuevaVariante;
    }

    public ProductoVariante buscarVarianteExistente(Producto producto, String nombreColor, String nombreTalla, String nombreGenero) {
        Color color = colorService.buscarOCrear(nombreColor);
        Talla talla = tallaService.buscarOCrear(nombreTalla, producto.getCategoria().getNombreCategoria());
        Genero genero = generoService.buscarOCrear(nombreGenero);
        return productoVarianteRepository.findByProductoAndColorAndTallaAndGenero(producto, color, talla, genero);
    }
}
