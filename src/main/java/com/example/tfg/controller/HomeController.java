package com.example.tfg.controller;

import com.example.tfg.model.Albaran.Stock;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.service.Albaran.AlbaranService;
import com.example.tfg.service.Albaran.StockService;
import com.example.tfg.service.Producto.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final AlbaranService albaranService;
    private final StockService        stockService;
    private final ProductoService     productoService;

    public HomeController(AlbaranService albaranService,
                          StockService        stockService,
                          ProductoService     productoService) {
        this.albaranService = albaranService;
        this.stockService        = stockService;
        this.productoService     = productoService;
    }

    @GetMapping({"/", "/admin", "/admin/home"})
    public String home(Model model) {

        // ── 1. Albaranes pendientes de procesar ───────────────────────
        int albaranesPendientes = albaranService.pendientesDeProcesar().size();

        // ── 2. Stock: referencias totales y líneas en estado crítico ──
        List<Stock> stockCompleto = stockService.obtenerStockFiltrado(
                null, null, null, null, null, null,null);

        int referencias   = stockCompleto.size();
        long stockCritico  = stockService.calcularStockCriticoContador(stockCompleto);

        // ── 3. Productos activos en catálogo ──────────────────────────
        List<Producto> productos = productoService.buscarFiltrado(
                null, null, null, null, null);

        long productosActivos = productos.stream()
                .filter(Producto::isActivo)
                .count();

        // ── Pasar al modelo ───────────────────────────────────────────
        model.addAttribute("statsAlbaranesPendientes", albaranesPendientes);
        model.addAttribute("statsReferencias",         referencias);
        model.addAttribute("statsStockCritico",        stockCritico);
        model.addAttribute("statsProductos",           productosActivos);
        model.addAttribute("activePage",               "home");

        return "Admin/home";
    }
}