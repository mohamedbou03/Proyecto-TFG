package com.example.tfg.controller;

import com.example.tfg.model.Albaran.Stock;
import com.example.tfg.service.Albaran.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/stock")
    public String verStock(
            @RequestParam(required = false) String termino,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String subcategoria,
            @RequestParam(required = false) String modelo,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String talla,
            @RequestParam(required = false) String genero,   // ← NUEVO
            Model model) {

        // 1. Obtener datos filtrados desde el servicio
        //    NOTA: añade el parámetro genero a StockService.obtenerStockFiltrado(...)
        List<Stock> stock = stockService.obtenerStockFiltrado(
                termino, categoria, subcategoria, modelo, color, talla, genero);

        // 2. Inyectar datos calculados
        model.addAttribute("lineas",        stock);
        model.addAttribute("totalUnidades", stockService.calcularTotalUnidades(stock));
        model.addAttribute("stockCritico",  stockService.calcularStockCriticoContador(stock));

        // 3. Inyectar listas desplegables para los filtros de atributo
        //    NOTA: añade "generos" al Map que devuelve obtenerOpcionesDeFiltro()
        //    en StockService. Si prefieres no tocar el servicio, descomenta el bloque
        //    de abajo y comenta la línea de addAllAttributes.
        model.addAllAttributes(stockService.obtenerOpcionesDeFiltro());

        /* ── Alternativa si el servicio aún no devuelve "generos" ──────────────
         *  Extrae géneros únicos del catálogo completo (sin filtro de género)
         *  para que el dropdown siempre muestre todas las opciones disponibles.
         *
         *  List<Stock> stockCompleto = stockService.obtenerStockFiltrado(
         *          null, null, null, null, null, null, null);
         *  List<String> generos = stockCompleto.stream()
         *          .map(s -> s.getProductoVariante().getGenero().getNombreGenero())
         *          .filter(Objects::nonNull)
         *          .distinct().sorted().collect(Collectors.toList());
         *  model.addAttribute("generos", generos);
         * ─────────────────────────────────────────────────────────────────────── */

        // 4. Mantener valores de búsqueda en la vista
        model.addAttribute("filtroTermino",     termino);
        model.addAttribute("filtroCategoria",   categoria);
        model.addAttribute("filtroSubcategoria",subcategoria);
        model.addAttribute("filtroModelo",      modelo);
        model.addAttribute("filtroColor",       color);
        model.addAttribute("filtroTalla",       talla);
        model.addAttribute("filtroGenero",      genero);   // ← NUEVO

        return "Admin/Stock/stock";
    }

    @PostMapping("/stock/actualizar-critico")
    @ResponseBody
    public ResponseEntity<String> actualizarStockCritico(
            @RequestParam Integer id,
            @RequestParam Integer valor) {
        try {
            stockService.actualizarStockCritico(id, valor);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error");
        }
    }

    @PostMapping("/stock/ajustar")
    @ResponseBody
    public ResponseEntity<String> ajustarCantidad(
            @RequestParam Integer id,
            @RequestParam int delta) {
        try {
            stockService.ajustarCantidad(id, delta);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error");
        }
    }

    @PostMapping("/stock/eliminar/{id}")
    @ResponseBody
    public ResponseEntity<String> eliminarStock(@PathVariable Integer id) {
        stockService.eliminarStock(id);
        return ResponseEntity.ok("OK");
    }

    @GetMapping("/stock/nuevo")
    public String nuevoStockForm(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) Integer varianteId,
            Model model) {

        model.addAttribute("variantesJson", stockService.obtenerVariantesFormateadasParaJson());
        return "Admin/Stock/nuevo_stock";
    }

    @PostMapping("/stock/crear")
    public String crearStock(
            @RequestParam Integer varianteId,
            @RequestParam Integer cantidad,
            @RequestParam(defaultValue = "0") Integer stockCritico) {
        try {
            stockService.crearNuevoStockManual(varianteId, cantidad, stockCritico);
            return "redirect:/admin/stock";
        } catch (IllegalStateException e) {
            return "redirect:/admin/stock/nuevo?error=duplicado&varianteId=" + varianteId;
        }
    }
}