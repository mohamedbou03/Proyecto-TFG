package com.example.tfg.controller;

// --- IMPORTACIONES ---
// DTOs y modelos del dominio para la gestión de albaranes y stock
import com.example.tfg.dto.LineaStockResumenDTO;
import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;

// Servicios de la capa de negocio, inyectados por Spring
import com.example.tfg.service.Albaran.AlbaranService;
import com.example.tfg.service.Albaran.CatalogoService;
import com.example.tfg.service.Albaran.OCRService;
import com.example.tfg.service.Albaran.StockService;
import com.example.tfg.service.Albaran.StorageService;

// Anotaciones y utilidades de Spring Framework
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Utilidades de Java para manejo de fechas y colecciones
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador encargado de gestionar todas las operaciones relacionadas con albaranes
 * dentro del panel de administración de Kronos Kore.
 *
 * Este controlador maneja:
 * <ul>
 *   <li>Subida y procesamiento OCR de albaranes en PDF.</li>
 *   <li>Visualización de datos brutos extraídos.</li>
 *   <li>Normalización y confirmación de albaranes, actualizando catálogo y stock.</li>
 *   <li>Listado y eliminación de albaranes pendientes.</li>
 *   <li>Verificación de duplicados vía AJAX.</li>
 * </ul>
 *
 * @author Mohamed
 * @version 1.0
 * @since 2025-04-10
 */
@Controller
@RequestMapping("/admin/albaranes")
public class AlbaranController {

    // --- DEPENDENCIAS INYECTADAS ---

    /** Servicio para procesamiento OCR de documentos PDF. */
    private final OCRService ocrService;

    /** Servicio para operaciones CRUD y lógica de negocio sobre albaranes. */
    private final AlbaranService albaranService;

    /** Servicio para gestión de stock e inventario. */
    private final StockService stockService;

    /** Servicio para persistencia y normalización del catálogo de productos. */
    private final CatalogoService catalogoService;

    /** Servicio para almacenamiento físico de archivos PDF. */
    private final StorageService storageService;

    /**
     * Constructor con inyección de dependencias mediante Spring.
     *
     * @param ocrService     Servicio de OCR.
     * @param albaranService Servicio de albaranes.
     * @param stockService   Servicio de stock.
     * @param catalogoService Servicio de catálogo.
     * @param storageService Servicio de almacenamiento.
     */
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

    // --- MÉTODOS DE CONTROLADOR ---

    /**
     * Muestra el formulario de subida de un nuevo albarán en formato PDF.
     * Endpoint: GET /admin/albaranes/subir
     *
     * @return Nombre de la vista Thymeleaf para la subida de archivos.
     */
    @GetMapping("/subir")
    public String formSubida() {
        return "Admin/AdminAlbaranes/subir";
    }

    /**
     * Procesa la subida de un archivo PDF que contiene un albarán.
     * Realiza OCR, verifica duplicados, guarda el PDF físicamente y persiste la entidad.
     * En caso de éxito redirige a la vista de revisión de datos brutos.
     *
     * Endpoint: POST /admin/albaranes/subir
     *
     * @param archivo      Archivo PDF recibido desde el formulario.
     * @param model        Modelo para pasar atributos a la vista en caso de error.
     * @param redirectAttrs Atributos flash para mensajes tras redirección.
     * @return Nombre de la vista o redirección según resultado del procesamiento.
     */
    @PostMapping("/subir")
    public String subirAlbaran(@RequestParam("archivo") MultipartFile archivo,
                               Model model,
                               RedirectAttributes redirectAttrs) {

        // --- Validación inicial: ¿Se ha seleccionado algún archivo? ---
        if (archivo.isEmpty()) {
            model.addAttribute("errorMensaje", "No se ha seleccionado ningún archivo PDF.");
            return "Admin/AdminAlbaranes/subir";
        }

        try {
            // --- Paso 1: Procesamiento OCR y construcción del objeto Albaran ---
            Albaran albaran = ocrService.procesarYConstruirAlbaran(archivo);

            // --- Paso 2: Verificación de duplicado en base de datos ---
            if (albaranService.existeAlbaranDuplicado(albaran.getProveedorBruto(), albaran.getNAlbaranBruto())) {
                model.addAttribute("esDuplicado", true);
                model.addAttribute("albaranPendiente", albaran);
                model.addAttribute("errorMensaje", "Este albarán ya existe en Kronos Kore. Verifique el número de albarán.");
                return "Admin/AdminAlbaranes/subir";
            }

            // --- Paso 3: Guardado físico del archivo PDF en el sistema de archivos ---
            String nombrePdf = storageService.guardarArchivo(archivo, albaran.getNAlbaranBruto());
            albaran.setDireccionAlbaran(nombrePdf);

            // --- Paso 4: Persistencia del albarán en la base de datos (estado: no procesado) ---
            albaranService.guardarAlbaran(albaran);

            // --- Paso 5: Éxito → Redirección a vista de revisión con mensaje flash ---
            redirectAttrs.addFlashAttribute("mensajeExito", "Documento procesado correctamente. Revise los datos extraídos.");
            return "redirect:/admin/albaranes/bruto/" + albaran.getId();

        } catch (Exception e) {
            // --- Manejo genérico de errores durante el OCR o guardado ---
            // Se muestra un mensaje amigable al usuario en lugar de la traza técnica.
            model.addAttribute("errorMensaje", "No se ha podido procesar el PDF. Asegúrese de que es un albarán válido y que el servicio OCR está disponible.");
            return "Admin/AdminAlbaranes/subir";
        }
    }

    /**
     * Muestra los datos brutos (sin normalizar) de un albarán específico,
     * obtenidos directamente del OCR.
     *
     * Endpoint: GET /admin/albaranes/bruto/{id}
     *
     * @param id    Identificador del albarán en base de datos.
     * @param model Modelo para pasar el albarán y sus líneas a la vista.
     * @return Vista de revisión de datos brutos.
     */
    @GetMapping("/bruto/{id}")
    public String verBruto(@PathVariable Integer id, Model model) {
        Albaran albaran = albaranService.getAlbaranBruto(id);
        model.addAttribute("albaran", albaran);
        model.addAttribute("lineas", albaran.getLineas());
        // Nota: El mensaje de éxito (si existe) se recoge automáticamente de los atributos flash.
        return "Admin/AdminAlbaranes/ver_bruto";
    }

    /**
     * Inicia el proceso de normalización del albarán.
     * Compara los datos brutos con el catálogo existente y prepara
     * la vista de confirmación donde el usuario puede corregir y confirmar.
     *
     * Endpoint: POST /admin/albaranes/normalizar
     *
     * @param id    ID del albarán a normalizar.
     * @param model Modelo para pasar los resultados de la normalización.
     * @return Vista de confirmación con sugerencias de normalización.
     */
    @PostMapping("/normalizar")
    public String normalizarAlbaran(@RequestParam("albaranId") Integer id, Model model) {
        // Recuperar el albarán en estado bruto
        Albaran albaran = albaranService.getAlbaranBruto(id);

        // Ejecutar la lógica de normalización, obteniendo sugerencias y DTOs
        AlbaranService.NormalizacionResultado resultado = albaranService.normalizarAlbaranConDTOs(albaran);

        // Poblar el modelo con los datos necesarios para la vista de confirmación
        model.addAttribute("albaran", resultado.getAlbaran());
        model.addAttribute("lineas", resultado.getAlbaran().getLineas());
        model.addAttribute("proveedorNormalizado", resultado.getProveedorDTO());
        model.addAttribute("normalizaciones", resultado.getNormalizaciones());

        return "Admin/AdminAlbaranes/confirmacion_normalizacion";
    }

    /**
     * Guarda el albarán ya normalizado y confirmado por el usuario.
     * Realiza la persistencia de los atributos confirmados en el catálogo,
     * actualiza el stock y muestra un resumen del inventario resultante.
     *
     * Endpoint: POST /admin/albaranes/guardar_normalizado
     *
     * @param albaranForm   Objeto Albaran con los datos confirmados desde el formulario.
     * @param model         Modelo para pasar datos a la vista en caso de error o éxito.
     * @param redirectAttrs Atributos flash (no utilizados directamente, pero podrían usarse).
     * @return Vista de resumen de stock actualizado o vuelta a la confirmación en caso de error.
     */
    @PostMapping("/guardar_normalizado")
    public String guardarNormalizado(@ModelAttribute("albaran") Albaran albaranForm,
                                     Model model,
                                     RedirectAttributes redirectAttrs) {

        // --- Paso 1: Validación de campos obligatorios mediante el servicio ---
        String resultadoValidacion = albaranService.procesarNormalizado(albaranForm);

        if ("errores".equals(resultadoValidacion)) {
            // Si existen errores de validación (p.ej., campos vacíos), se recargan los datos brutos
            // y se muestra un mensaje de error para que el usuario corrija.
            Albaran albaranBD = albaranService.getAlbaranBruto(albaranForm.getId());
            AlbaranService.NormalizacionResultado norm = albaranService.normalizarAlbaranConDTOs(albaranBD);

            model.addAttribute("albaran", albaranBD);
            model.addAttribute("normalizaciones", norm.getNormalizaciones());
            model.addAttribute("errorGlobal", "Existen campos obligatorios sin rellenar. Revise las líneas marcadas en rojo.");
            return "Admin/AdminAlbaranes/confirmacion_normalizacion";
        }

        try {
            // --- Paso 2: Recuperar el albarán original de BD y marcarlo como procesado ---
            Albaran albaranBD = albaranService.getAlbaranBruto(albaranForm.getId());
            albaranBD.setProcesado(true);

            // --- Paso 3: Persistir los atributos confirmados en el catálogo (productos, proveedor, etc.) ---
            catalogoService.persistirAtributosConfirmados(albaranBD);

            // --- Paso 4: Registrar la entrada de mercancía en el stock ---
            stockService.entradaStockOCR(albaranBD);

            // --- Paso 5: Preparar los datos para la vista de resumen de stock actualizado ---
            Albaran albaranFinal = albaranService.getAlbaranBruto(albaranBD.getId());
            List<LineaStockResumenDTO> lineasConStock = stockService.construirResumenEntrada(albaranFinal);

            // Métricas para mostrar en el resumen
            int lineasEntrada = albaranFinal.getLineas().size();
            int unidadesEntrada = albaranFinal.getLineas().stream()
                    .mapToInt(AlbaranLinea::getCantidad)
                    .sum();
            int totalUnidades = stockService.obtenerTotalUnidadesGlobal();

            // --- Paso 6: Pasar datos al modelo y mostrar vista de éxito ---
            model.addAttribute("albaran", albaranFinal);
            model.addAttribute("lineasConStock", lineasConStock);
            model.addAttribute("lineasEntrada", lineasEntrada);
            model.addAttribute("unidadesEntrada", unidadesEntrada);
            model.addAttribute("totalUnidades", totalUnidades);
            model.addAttribute("mensajeExito", "Albarán confirmado e inventario actualizado correctamente.");

            return "Admin/Stock/stock_actualizado";

        } catch (Exception e) {
            // --- Manejo de errores inesperados durante la confirmación ---
            // Se recomienda loguear la excepción (comentado) sin mostrar detalles al usuario.
            // log.error("Error al confirmar albarán ID: {}", albaranForm.getId(), e);

            model.addAttribute("errorGlobal", "Ha ocurrido un error inesperado al actualizar el inventario. Por favor, inténtelo de nuevo o contacte con soporte.");
            return "Admin/AdminAlbaranes/confirmacion_normalizacion";
        }
    }

    /**
     * Lista los albaranes pendientes de procesar (no confirmados), con posibilidad
     * de filtrar por rango de fechas.
     *
     * Endpoint: GET /admin/albaranes/pendientes
     *
     * @param fechaDesde Fecha de inicio del filtro (opcional, formato ISO).
     * @param fechaHasta Fecha de fin del filtro (opcional, formato ISO).
     * @param model      Modelo para pasar la lista de albaranes y los filtros aplicados.
     * @return Vista con el listado de albaranes pendientes.
     */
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

    /**
     * Elimina permanentemente un albarán del sistema.
     * Se espera que el albarán esté en estado pendiente o no procesado.
     *
     * Endpoint: POST /admin/albaranes/eliminar/{id}
     *
     * @param id            Identificador del albarán a eliminar.
     * @param redirectAttrs Atributos flash para mostrar mensaje de resultado.
     * @return Redirección al listado de pendientes.
     */
    @PostMapping("/eliminar/{id}")
    public String eliminarAlbaran(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            albaranService.eliminarAlbaran(id);
            redirectAttrs.addFlashAttribute("mensajeExito", "Albarán eliminado permanentemente del sistema.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMensaje", "No se pudo eliminar el albarán. Es posible que ya no exista.");
        }
        return "redirect:/admin/albaranes/pendientes";
    }

    /**
     * Verifica de forma asíncrona (AJAX) si un albarán con un proveedor y número dados
     * ya existe en la base de datos.
     *
     * Endpoint: GET /admin/albaranes/verificar-duplicado
     *
     * @param proveedor Nombre del proveedor (extraído del OCR).
     * @param numero    Número de albarán (extraído del OCR).
     * @return {@code true} si el albarán ya existe, {@code false} en caso contrario.
     */
    @GetMapping("/verificar-duplicado")
    @ResponseBody
    public boolean verificarDuplicado(@RequestParam String proveedor, @RequestParam String numero) {
        return albaranService.existeAlbaranDuplicado(proveedor, numero);
    }
}