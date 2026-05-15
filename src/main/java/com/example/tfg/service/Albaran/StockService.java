package com.example.tfg.service.Albaran;

import com.example.tfg.dto.LineaStockResumenDTO;
import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.example.tfg.model.Albaran.Stock;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.model.Producto.ProductoVariante;
import com.example.tfg.repository.Albaran.AlbaranLineaRepository;
import com.example.tfg.repository.Albaran.AlbaranRepository;
import com.example.tfg.repository.Albaran.StockRepository;
import com.example.tfg.repository.Producto.ProductoVarianteRepository;
import com.example.tfg.service.Producto.ProductoService;
import com.example.tfg.service.Producto.ProductoVarianteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StockService {

    private final ProductoVarianteService productoVarianteService;
    private final StockRepository stockRepository;
    private final AlbaranRepository albaranRepository;
    private final ProductoVarianteRepository productoVarianteRepository;
    private final ProductoService productoService;

    @Autowired
    public StockService(@Lazy ProductoVarianteService productoVarianteService, StockRepository stockRepository, AlbaranRepository albaranRepository, ProductoVarianteRepository productoVarianteRepository, ProductoService productoService) {
        this.productoVarianteService = productoVarianteService;
        this.stockRepository = stockRepository;
        this.albaranRepository = albaranRepository;
        this.productoVarianteRepository = productoVarianteRepository;
        this.productoService = productoService;
    }

    // ==========================================
    // MÉTODOS DE LECTURA Y FILTRADO (VISTA)
    // ==========================================

    public List<Stock> obtenerStockFiltrado(String termino, String categoria, String subcategoria, String modelo, String color, String talla,String genero) {
        // Normalización de filtros
        String fCat = (categoria != null && !categoria.isEmpty()) ? categoria : null;
        String fSub = (subcategoria != null && !subcategoria.isEmpty()) ? subcategoria : null;
        String fMod = (modelo != null && !modelo.isEmpty()) ? modelo : null;
        String fCol = (color != null && !color.isEmpty()) ? color : null;
        String fTal = (talla != null && !talla.isEmpty()) ? talla : null;
        String fGenero = (genero != null && !genero.isEmpty()) ? genero : null;

        List<Stock> stock = stockRepository.findAllFiltrado(fCat, fSub, fMod, fCol, fTal,fGenero);

        // Filtro inteligente (Tokens)
        if (termino != null && !termino.trim().isEmpty()) {
            String[] palabras = termino.toLowerCase().split("\\s+");
            stock = stock.stream().filter(s -> {
                String searchable = (s.getProductoVariante().getProducto().getModelo().getNombreModelo() + " " + s.getProductoVariante().getProducto().getCategoria().getNombreCategoria() + " " + (s.getProductoVariante().getProducto().getSubcategoria() != null ? s.getProductoVariante().getProducto().getSubcategoria().getNombreSubcategoria() : "") + " " + s.getProductoVariante().getColor().getNombreColor() + " " + s.getProductoVariante().getTalla().getNombreTalla() + " " + s.getProductoVariante().getGenero().getNombreGenero()).toLowerCase();

                for (String p : palabras) {
                    if (!searchable.contains(p)) return false;
                }
                return true;
            }).toList();
        }
        return stock;
    }

    public int calcularTotalUnidades(List<Stock> stock) {
        return stock.stream().mapToInt(Stock::getCantidad).sum();
    }

    public long calcularStockCriticoContador(List<Stock> stock) {
        return stock.stream().filter(s -> s.getCantidad() <= s.getStockCritico()).count();
    }

    public Map<String, Object> obtenerOpcionesDeFiltro() {
        Map<String, Object> opciones = new HashMap<>();
        opciones.put("categorias", stockRepository.findAllCategorias());
        opciones.put("subcategorias", stockRepository.findAllSubcategorias());
        opciones.put("modelos", stockRepository.findAllModelos());
        opciones.put("colores", stockRepository.findAllColores());
        opciones.put("tallas", stockRepository.findAllTallas());
        return opciones;
    }

    public List<Map<String, Object>> obtenerVariantesFormateadasParaJson() {
        List<ProductoVariante> variantes = productoVarianteRepository.findAllConRelaciones();
        return variantes.stream().map(v -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", v.getId());
            m.put("modelo", v.getProducto().getModelo().getNombreModelo());
            m.put("color", v.getColor().getNombreColor());
            m.put("talla", v.getTalla().getNombreTalla());
            m.put("categoria", v.getProducto().getCategoria().getNombreCategoria());
            m.put("genero", v.getGenero().getNombreGenero());
            return m;
        }).toList();
    }

    // ==========================================
    // MÉTODOS TRANSACCIONALES (MODIFICACIÓN)
    // ==========================================

    @Transactional
    public void actualizarStockCritico(Integer id, Integer valor) {
        Stock s = stockRepository.findById(id).orElseThrow(() -> new RuntimeException("No encontrado: " + id));
        s.setStockCritico(valor);
        stockRepository.saveAndFlush(s);
        System.out.println("Actualizado ID " + id + " a valor " + valor);
    }

    @Transactional
    public void ajustarCantidad(Integer id, int delta) {
        Stock s = stockRepository.findById(id).orElseThrow(() -> new RuntimeException("No encontrado"));
        s.setCantidad(Math.max(0, s.getCantidad() + delta));
        stockRepository.saveAndFlush(s);
    }

    @Transactional
    public void eliminarStock(Integer id) {
        stockRepository.deleteById(id);
    }

    @Transactional
    public void crearNuevoStockManual(Integer varianteId, Integer cantidad, Integer stockCritico) {
        ProductoVariante variante = productoVarianteRepository.findById(varianteId).orElseThrow(() -> new RuntimeException("Variante no encontrada"));

        // Validación de negocio: Evitar duplicados
        Stock stockExistente = stockRepository.findByProductoVariante(variante);
        if (stockExistente != null) {
            throw new IllegalStateException("El stock para esta variante ya existe");
        }

        Stock stock = new Stock();
        stock.setProductoVariante(variante);
        stock.setCantidad(cantidad);
        stock.setStockCritico(stockCritico);
        stockRepository.save(stock);
    }

    // ==========================================
    // MÉTODOS DE ALBARÁN (YA EXISTENTES)
    // ==========================================

    @Transactional
    public void entradaStock(Albaran albaran) {
    }

    @Transactional
    public void salidaStock(Albaran albaran, Producto producto) {
    }

    @Transactional
    public void entradaStockOCR(Albaran albaran) {
        for (AlbaranLinea linea : albaran.getLineas()) {
          productoVarianteService.obtenerOCrearDesdeLinea(linea);
        }
        albaran.setProcesado(true);
        albaran.setNAlbaran(albaran.getNAlbaranBruto());
        albaranRepository.save(albaran);
    }

    @Transactional
    public Stock buscarOcrear(ProductoVariante variante, int cantidad) {
        Stock stock = stockRepository.findByProductoVariante(variante);
        if (stock == null) {
            stock = new Stock();
            stock.setProductoVariante(variante);
            stock.setCantidad(cantidad);
        } else {
            stock.setCantidad(stock.getCantidad() + cantidad);
        }
        return stockRepository.save(stock);
    }

    @Transactional(readOnly = true) // ahora sí, solo lectura
    public List<LineaStockResumenDTO> construirResumenEntrada(Albaran albaran) {
        return albaran.getLineas().stream().map(linea -> {
            Producto producto = productoService.buscarExistente(
                    linea.getCategoria(), linea.getModelo(),
                    linea.getSubcategoria(), linea.getGenero());
            Stock s = null;
            if (producto != null) {
                ProductoVariante pv = productoVarianteService.buscarVarianteExistente(
                        producto, linea.getColor(), linea.getTalla(), linea.getGenero());
                if (pv != null) {
                    s = stockRepository.findByProductoVariante(pv);
                }
            }
            return new LineaStockResumenDTO(
                    linea.getCategoria(), linea.getSubcategoria(),
                    linea.getModelo(), linea.getColor(), linea.getTalla(),
                    linea.getGenero(), linea.getCantidad(),
                    s != null ? s.getCantidad() : 0,
                    s != null ? s.getStockCritico() : 5);
        }).toList();
    }
    public int obtenerTotalUnidadesGlobal() {
        return stockRepository.sumarTotalUnidades();
    }
}