package com.example.tfg.controller;

import com.example.tfg.dto.LineaStockResumenDTO;
import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.example.tfg.service.Albaran.AlbaranService;
import com.example.tfg.service.Albaran.CatalogoService;
import com.example.tfg.service.Albaran.OCRService;
import com.example.tfg.service.Albaran.StockService;
import com.example.tfg.service.Albaran.StorageService; // Importante
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/albaranes")
public class AlbaranController {

    private final OCRService ocrService;
    private final AlbaranService albaranService;
    private final StockService stockService;
    private final CatalogoService catalogoService;
    private final StorageService storageService; // Inyectamos el nuevo servicio

    public AlbaranController(OCRService ocrService,
                             AlbaranService albaranService,
                             StockService stockService,
                             CatalogoService catalogoService,
                             StorageService storageService) {
        this.ocrService = ocrService;
        this.albaranService = albaranService;
        this.stockService = stockService;
        this.catalogoService = catalogoService;
        this.storageService = storageService;
    }

    @GetMapping("/subir")
    public String formSubida() {
        return "Admin/AdminAlbaranes/subir";
    }

    @PostMapping("/subir")
    public String subirAlbaran(
            @RequestParam("archivo") MultipartFile archivo,
            Model model) {
        try {
            // 1. OCR extrae los datos del PDF
            Albaran albaran = ocrService.procesarYConstruirAlbaran(archivo);

            if (albaranService.existeAlbaranDuplicado(albaran.getProveedorBruto(), albaran.getNAlbaranBruto())) {
                model.addAttribute("esDuplicado", true);
                model.addAttribute("albaranPendiente", albaran);
                model.addAttribute("errorMensaje", "Error: Este albarán ya consta en el sistema.");
                return "Admin/AdminAlbaranes/subir";
            }

            // 2. GUARDADO FÍSICO: Guardamos el PDF en C:\Users\mohag\Documents\TFG\Albaranes
            String nombrePdf = storageService.guardarArchivo(archivo, albaran.getNAlbaranBruto());
            albaran.setDireccionAlbaran(nombrePdf);

            // 3. Persistimos el objeto con la ruta del PDF
            albaranService.guardarAlbaran(albaran);

            return "redirect:/admin/albaranes/bruto/" + albaran.getId();

        } catch (Exception e) {
            model.addAttribute("errorMensaje", "Error crítico: " + e.getMessage());
            return "Admin/AdminAlbaranes/subir";
        }
    }

    @GetMapping("/bruto/{id}")
    public String verBruto(@PathVariable Integer id, Model model) {
        Albaran albaran = albaranService.getAlbaranBruto(id);
        model.addAttribute("albaran", albaran);
        model.addAttribute("lineas", albaran.getLineas());
        return "Admin/AdminAlbaranes/ver_bruto";
    }

    @PostMapping("/normalizar")
    public String normalizarAlbaran(@RequestParam("albaranId") Integer id, Model model) {
        Albaran albaran = albaranService.getAlbaranBruto(id);

        // Al normalizar, el resultado ya lleva el objeto Albaran con su direccionAlbaran
        AlbaranService.NormalizacionResultado resultado = albaranService.normalizarAlbaranConDTOs(albaran);

        model.addAttribute("albaran", resultado.getAlbaran());
        model.addAttribute("lineas", resultado.getAlbaran().getLineas());
        model.addAttribute("proveedorNormalizado", resultado.getProveedorDTO());
        model.addAttribute("normalizaciones", resultado.getNormalizaciones());

        return "Admin/AdminAlbaranes/confirmacion_normalizacion";
    }

    @PostMapping("/guardar_normalizado")
    public String guardarNormalizado(
            @ModelAttribute("albaran") Albaran albaranForm,
            Model model) {

        for (AlbaranLinea linea : albaranForm.getLineas()) {
            System.out.println(">>> FORM categoria: " + linea.getCategoria());
        }
        // El albaranForm ahora incluye direccionAlbaran gracias al input hidden que pusimos en el HTML
        String resultado = albaranService.procesarNormalizado(albaranForm);

        if ("errores".equals(resultado)) {
            Albaran albaranBD = albaranService.getAlbaranBruto(albaranForm.getId());
            AlbaranService.NormalizacionResultado norm = albaranService.normalizarAlbaranConDTOs(albaranBD);
            model.addAttribute("albaran", albaranBD);
            model.addAttribute("normalizaciones", norm.getNormalizaciones());
            return "Admin/AdminAlbaranes/confirmacion_normalizacion";
        }

        try {
            Albaran albaranBD = albaranService.getAlbaranBruto(albaranForm.getId());
            albaranBD.setProcesado(true);

            catalogoService.persistirAtributosConfirmados(albaranBD);
            stockService.entradaStockOCR(albaranBD);

            Albaran albaranFinal = albaranService.getAlbaranBruto(albaranBD.getId());
            List<LineaStockResumenDTO> lineasConStock = stockService.construirResumenEntrada(albaranFinal);

            // ─── CÁLCULO DE ESTADÍSTICAS ─────────────────────────────
            int lineasEntrada = albaranFinal.getLineas().size();
            int unidadesEntrada = albaranFinal.getLineas().stream()
                    .mapToInt(AlbaranLinea::getCantidad)
                    .sum();
            int totalUnidades = stockService.obtenerTotalUnidadesGlobal(); // método nuevo

            // ─── AGREGAR AL MODELO ──────────────────────────────────
            model.addAttribute("albaran", albaranFinal);
            model.addAttribute("lineasConStock", lineasConStock);
            model.addAttribute("lineasEntrada", lineasEntrada);
            model.addAttribute("unidadesEntrada", unidadesEntrada);
            model.addAttribute("totalUnidades", totalUnidades);

            return "Admin/Stock/stock_actualizado";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("errorGlobal", "Error interno al guardar.");
            return "Admin/AdminAlbaranes/confirmacion_normalizacion";
        }
    }
    // En AlbaranController.java

    @GetMapping("/pendientes")
    public String listarPendientes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            Model model) {

        List<Albaran> albaranes = albaranService.pendientesDeProcesar(fechaDesde, fechaHasta);
        model.addAttribute("albaranes", albaranes);
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        return "Admin/AdminAlbaranes/pendientes";
    }
    @PostMapping("/eliminar/{id}")
    public String eliminarAlbaran(@PathVariable Long id) {
        albaranService.eliminarAlbaran(id);
        return "redirect:/admin/albaranes/pendientes";
    }

    @GetMapping("/verificar-duplicado")
    @ResponseBody
    public boolean verificarDuplicado(@RequestParam String proveedor, @RequestParam String numero) {
        return albaranService.existeAlbaranDuplicado(proveedor, numero);
    }
}