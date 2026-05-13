package com.example.tfg.controller;

import com.example.tfg.dto.ProductoVarianteDTO;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.model.Producto.ProductoVariante;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.ColorRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.GeneroRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.TallaRepository;
import com.example.tfg.repository.Producto.ProductoVarianteRepository;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.ColorService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.GeneroService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.TallaService;
import com.example.tfg.service.Producto.ProductoService;
import com.example.tfg.service.Producto.ProductoVarianteService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/productos/{idProducto}/variantes")
public class ProductoVarianteController {

    private final ProductoService productoService;
    private final ProductoVarianteService productoVarianteService;
    private final ProductoVarianteRepository productoVarianteRepository;
    private final ColorService colorService;
    private final TallaService tallaService;
    private final ColorRepository colorRepository;
    private final TallaRepository tallaRepository;
    private final GeneroRepository generoRepository;

    public ProductoVarianteController(
            ProductoService productoService,
            ProductoVarianteService productoVarianteService, ProductoVarianteRepository productoVarianteRepository,
            ColorService colorService,
            TallaService tallaService,
            GeneroService generoService,
            ColorRepository colorRepository,
            TallaRepository tallaRepository,
            GeneroRepository generoRepository) {
        this.productoService = productoService;
        this.productoVarianteService = productoVarianteService;
        this.productoVarianteRepository = productoVarianteRepository;
        this.colorService = colorService;
        this.tallaService = tallaService;
        this.colorRepository = colorRepository;
        this.tallaRepository = tallaRepository;
        this.generoRepository = generoRepository;
    }

    // =====================================================================
    // LISTADO
    // =====================================================================

    @GetMapping("/ver")
    public String listarVariantes(@PathVariable Integer idProducto, Model model) {

        Producto producto = productoService.findByIdConModelo(idProducto);
        String modeloNombre = producto.getModelo() != null
                ? producto.getModelo().getNombreModelo()
                : "Sin modelo";

        List<ProductoVarianteDTO> variantes =
                productoVarianteService.getVariantesDtoByProductoId(idProducto);

        Map<String, List<ProductoVarianteDTO>> variantesPorColor =
                variantes.stream()
                        .collect(Collectors.groupingBy(
                                v -> v.getColor() != null ? v.getColor() : "Sin color"
                        ));

        // ── Valores únicos para los filtros client-side ──────────────────────
        // Se extraen de las variantes del producto, por lo que siempre reflejan
        // exactamente los valores presentes en esta vista.

        List<String> colores = variantes.stream()
                .map(ProductoVarianteDTO::getColor)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        List<String> tallas = variantes.stream()
                .map(ProductoVarianteDTO::getTalla)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // NOTA: si ProductoVarianteDto no expone getGenero() directamente,
        // ajusta el getter al nombre correcto (p. ej. getNombreGenero()).
        List<String> generos = variantes.stream()
                .map(ProductoVarianteDTO::getGenero)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        model.addAttribute("productoId",       producto.getId());
        model.addAttribute("productoModelo",   modeloNombre);
        model.addAttribute("variantesPorColor",variantesPorColor);

        // Para el JS de filtros (FILTROS_VARIANTES en la vista)
        model.addAttribute("colores",  colores);
        model.addAttribute("tallas",   tallas);
        model.addAttribute("generos",  generos);

        return "Admin/AdminProductoVariante/ver_productovariante";
    }

    // =====================================================================
    // CRUD
    // =====================================================================

    @GetMapping("/nuevo")
    public String nuevaVariante(@PathVariable Integer idProducto, Model model) {
        Producto producto = productoService.findByIdConDetalles(idProducto);
        ProductoVariante variante = new ProductoVariante();
        variante.setProducto(producto);

        model.addAttribute("tallas",   tallaService.obtenerTodas());
        model.addAttribute("producto", producto);
        model.addAttribute("variante", variante);
        model.addAttribute("colores",  colorService.obtenerTodos());

        return "Admin/AdminProductoVariante/crear_productovariante";
    }

    @PostMapping("/guardar")
    public String guardarVariante(
            @PathVariable Integer idProducto,
            @RequestParam("colorNombre") String colorNombre,
            @RequestParam("tallaNombre") String tallaNombre,
            @RequestParam("precio")      Double precio,
            @RequestParam("genero")      String genero,
            RedirectAttributes redirectAttributes
    ) {
        try {
            // Llamamos al nuevo método del servicio
            productoVarianteService.agregarVarianteManual(idProducto, colorNombre, tallaNombre, precio, genero);

            // Si todo va bien, mostramos mensaje de éxito y volveamos al catálogo
            redirectAttributes.addFlashAttribute("success", "Variante creada correctamente.");
            return "redirect:/admin/productos/{idProducto}/variantes/ver";

        } catch (IllegalStateException e) {
            // Si el servicio detecta duplicado, lanza la excepción.
            // La capturamos, enviamos el error al HTML y redirigimos de vuelta al formulario.
            redirectAttributes.addFlashAttribute("errorDuplicado", e.getMessage());

            // ATENCIÓN: Asegúrate de que la ruta "/nuevo" es exactamente la que mapea tu @GetMapping de crear
            return "redirect:/admin/productos/{idProducto}/variantes/nuevo";
        }
    }

    @GetMapping("/editar/{idVariante}")
    public String formEditarVariante(@PathVariable Integer idProducto,
                                     @PathVariable Integer idVariante,
                                     Model model) {
        ProductoVariante variante = productoVarianteService.obtenerPorIdConRelaciones(idVariante);

        model.addAttribute("variante",     variante);
        model.addAttribute("colorActual",  variante.getColor());
        model.addAttribute("generoActual", variante.getGenero().getNombreGenero());
        model.addAttribute("producto",     variante.getProducto());
        model.addAttribute("colores",      colorRepository.findAll());
        model.addAttribute("tallas",       tallaRepository.findAll());

        return "Admin/AdminProductoVariante/editar_productovariante";
    }

    @PostMapping("/editar/{idVariante}")
    public String editarVariante(@PathVariable Integer idProducto,
                                 @PathVariable Integer idVariante,
                                 @RequestParam("colorNombre") String colorNombre,
                                 @RequestParam("tallaNombre") String tallaNombre,
                                 @RequestParam("precio")      Double precio,
                                 Model model) {
        try {
            productoVarianteService.actualizarVariante(idVariante, colorNombre, tallaNombre, precio);
            return "redirect:/admin/productos/{idProducto}/variantes/ver";

        } catch (IllegalStateException e) {
            ProductoVariante varianteActual =
                    productoVarianteService.obtenerPorIdConRelaciones(idVariante);

            model.addAttribute("errorMensaje", e.getMessage());
            model.addAttribute("producto",     varianteActual.getProducto());
            model.addAttribute("variante",     varianteActual);
            model.addAttribute("colores",      colorService.findAll());
            model.addAttribute("tallas",       tallaService.findAll());

            return "Admin/AdminProductoVariante/editar_productovariante";
        }
    }

    @PostMapping("/eliminar/{idVariante}")
    public String eliminarVariante(@PathVariable Integer idProducto,
                                   @PathVariable Integer idVariante) {
        productoVarianteService.deleteVariante(idVariante);
        return "redirect:/admin/productos/{idProducto}/variantes/ver";
    }
    @PostMapping("/{idVariante}/toggle-activo")
    public String toggleActivoVariante(
            @PathVariable Integer idProducto,
            @PathVariable Integer idVariante,
            org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {

        try {
            productoVarianteService.toggleActivo(idVariante);
            flash.addFlashAttribute("success", "Estado actualizado correctamente.");
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("errorMensaje", e.getMessage());
        } catch (Exception e) {
            flash.addFlashAttribute("errorMensaje", "Error inesperado al cambiar el estado.");
        }

        return "redirect:/admin/productos/{idProducto}/variantes/ver";
    }

    // =====================================================================
    // ENDPOINTS DE AUTOCOMPLETE
    // =====================================================================

    @GetMapping("/buscar/colores")
    @ResponseBody
    public List<Map<String, String>> buscarColores(
            @RequestParam(defaultValue = "") String q) {

        List<String> nombres = q.isBlank()
                ? colorRepository.findAllNombres()
                : colorRepository.findNombresByContaining(q);

        return nombres.stream()
                .map(n -> Map.of("nombreColor", n))
                .toList();
    }

    @GetMapping("/buscar/tallas")
    @ResponseBody
    public List<Map<String, String>> buscarTallas(
            @RequestParam(defaultValue = "") String q) {

        List<String> nombres = q.isBlank()
                ? tallaRepository.findAllNombres()
                : tallaRepository.findNombresByContaining(q);

        return nombres.stream()
                .map(n -> Map.of("nombreTalla", n))
                .toList();
    }
    @PostMapping("/{idVariante}/toggle-activo-async")
    @ResponseBody
    public ResponseEntity<?> toggleActivoAsync(@PathVariable Integer idProducto,
                                               @PathVariable Integer idVariante) {
        try {
            productoVarianteService.toggleActivo(idVariante);
            ProductoVariante variante = productoVarianteService.obtenerPorId(idVariante);
            if (variante == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Variante no encontrada"));
            }
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "activo", variante.isActivo()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", e.getMessage()));
        }
    }
}