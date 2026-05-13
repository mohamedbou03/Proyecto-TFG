package com.example.tfg.controller;

import com.example.tfg.dto.ProductoDTO;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.*;
import com.example.tfg.repository.Producto.ProductoRepository;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.*;
import com.example.tfg.service.Producto.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.Optional;

// Repositorios de color y talla — necesarios para los autocomplete de variantes
// (las vistas de variante usan URLs relativas a /admin/productos/buscar/...)


@Controller
@RequestMapping("/admin/productos")
public class ProductoController {

    private final ProductoService productoService;
    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final SubcategoriaService subcategoriaService;
    private final GeneroService generoService;
    private final TallaService tallaService;
    private final ModeloService modeloService;
    private final CategoriaRepository categoriaRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final ModeloRepository modeloRepository;
    private final GeneroRepository generoRepository;
    private final ColorRepository colorRepository;
    private final TallaRepository tallaRepository;

    public ProductoController(ProductoService productoService,
                              ProductoRepository productoRepository,
                              CategoriaService categoriaService,
                              SubcategoriaService subcategoriaService,
                              GeneroService generoService,
                              TallaService tallaService,
                              ModeloService modeloService,
                              CategoriaRepository categoriaRepository,
                              SubcategoriaRepository subcategoriaRepository,
                              ModeloRepository modeloRepository,
                              GeneroRepository generoRepository,
                              ColorRepository colorRepository,
                              TallaRepository tallaRepository) {
        this.productoService = productoService;
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
        this.subcategoriaService = subcategoriaService;
        this.generoService = generoService;
        this.tallaService = tallaService;
        this.modeloService = modeloService;
        this.categoriaRepository = categoriaRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.modeloRepository = modeloRepository;
        this.generoRepository = generoRepository;
        this.colorRepository = colorRepository;
        this.tallaRepository = tallaRepository;
    }

    // =====================================================================
    // LISTADO CON FILTROS
    // =====================================================================

    @GetMapping
    public String listProductos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String subcategoria,
            @RequestParam(required = false) String modelo,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String termino,
            Model model) {

        // 1. Usamos tu método buscarFiltrado del Service
        List<Producto> productos = productoService.buscarFiltrado(categoria, subcategoria, modelo, genero, termino);

        // 2. Usamos tu método mapToDto del Service para la lista
        model.addAttribute("productos", productos.stream().map(productoService::mapToDto).toList());

        // 3. Conteo de activos sobre la búsqueda actual
        long activos = productos.stream().filter(Producto::isActivo).count();
        model.addAttribute("productosActivos", activos);

        // 4. CARGA DE LISTAS (Usando los repositorios inyectados en el Controller)
        // Nota: findAllNombres() devuelve List<String>, que es lo que el JS necesita
        model.addAttribute("listaCategorias",    categoriaRepository.findAllNombres());
        model.addAttribute("listaSubcategorias", subcategoriaRepository.findAllNombres());
        model.addAttribute("listaModelos",       modeloRepository.findAllNombres());
        model.addAttribute("listaGeneros",       generoRepository.findAllNombres());

        // 5. Devolvemos los valores a la vista para que los inputs no se vacíen
        model.addAttribute("filtroCategoria",    categoria);
        model.addAttribute("filtroSubcategoria", subcategoria);
        model.addAttribute("filtroModelo",       modelo);
        model.addAttribute("filtroGenero",       genero);
        model.addAttribute("filtroTermino",      termino);


        return "Admin/Adminproducto/productos";
    }

    // =====================================================================
    // CRUD
    // =====================================================================

    @GetMapping("/nuevo")
    public String formProducto(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaService.obtenerTodasCategorias());
        model.addAttribute("tallas", tallaService.obtenerTodas());
        model.addAttribute("generos", generoService.obtenerTodos());
        model.addAttribute("subcategorias", subcategoriaService.obtenerTodas());
        model.addAttribute("modelos", modeloService.obtenerTodos());
        return "Admin/Adminproducto/crear_producto";
    }

    @PostMapping("/guardar")
    public String guardarProducto(@ModelAttribute ProductoDTO productoDto,
                                  @RequestParam(required = false) MultipartFile archivoImagen,
                                  RedirectAttributes redirectAttrs) {
        Optional<String> error = productoService.guardarProductoDesdeDto(productoDto);

        if (error.isPresent()) {
            redirectAttrs.addFlashAttribute("errorMensaje", error.get());
            return "redirect:/admin/productos/nuevo";
        }

        redirectAttrs.addFlashAttribute("mensajeExito", "Producto guardado correctamente.");
        return "redirect:/admin/productos";
    }


    @GetMapping("/editar/{id}")
    public String editarProducto(@PathVariable Integer id, Model model) {
        Producto producto = productoRepository.findByIdConDetalles(id);
        if (producto == null) return "redirect:/admin/productos";

        ProductoDTO dto = productoService.mapToDto(producto);
        model.addAttribute("producto", dto);
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("modelos", modeloRepository.findAll());
        model.addAttribute("generos", generoRepository.findAll());
        model.addAttribute("subcategorias", subcategoriaRepository.findAll());

        return "Admin/Adminproducto/editar_producto";
    }

    @PostMapping("/eliminar/{id}")
    public String deleteProducto(@PathVariable Integer id) {
        productoService.deleteById(id);
        return "redirect:/admin/productos";
    }

    @PostMapping("/{id}/toggle-activo")
    public String toggleActivo(@PathVariable Integer id) {
        productoService.toggleActivo(id);
        return "redirect:/admin/productos";
    }

    // =====================================================================
    // ENDPOINTS DE AUTOCOMPLETE
    // Devuelven List<String> desde la BBDD → Map<String,String> para el JS.
    // No se carga ninguna entidad completa: sin proxies Hibernate, sin
    // LazyInitializationException, sin 500 silenciosos.
    // =====================================================================

    @GetMapping("/buscar/categorias")
    @ResponseBody
    public List<Map<String, String>> buscarCategorias(
            @RequestParam(defaultValue = "") String q) {

        List<String> nombres = q.isBlank()
                ? categoriaRepository.findAllNombres()
                : categoriaRepository.findNombresByContaining(q);

        return nombres.stream()
                .map(n -> Map.of("nombreCategoria", n))
                .toList();
    }

    @GetMapping("/buscar/subcategorias")
    @ResponseBody
    public List<Map<String, String>> buscarSubcategorias(
            @RequestParam(defaultValue = "") String q) {

        List<String> nombres = q.isBlank()
                ? subcategoriaRepository.findAllNombres()
                : subcategoriaRepository.findNombresByContaining(q);

        return nombres.stream()
                .map(n -> Map.of("nombreSubcategoria", n))
                .toList();
    }

    @GetMapping("/buscar/modelos")
    @ResponseBody
    public List<Map<String, String>> buscarModelos(
            @RequestParam(defaultValue = "") String q) {

        List<String> nombres = q.isBlank()
                ? modeloRepository.findAllNombres()
                : modeloRepository.findNombresByContaining(q);

        return nombres.stream()
                .map(n -> Map.of("nombreModelo", n))
                .toList();
    }

    @GetMapping("/buscar/generos")
    @ResponseBody
    public List<Map<String, String>> buscarGeneros(
            @RequestParam(defaultValue = "") String q) {

        List<String> nombres = q.isBlank()
                ? generoRepository.findAllNombres()
                : generoRepository.findNombresByContaining(q);

        return nombres.stream()
                .map(n -> Map.of("nombreGenero", n))
                .toList();
    }

    // ── Colores y tallas — usados por crear/editar variante ──────────────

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
    @PostMapping("/{id}/toggle-activo-async")
    @ResponseBody
    public ResponseEntity<?> toggleActivoAsync(@PathVariable Integer id) {
        productoService.toggleActivo(id);
        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false));
        }
        return ResponseEntity.ok(Map.of(
                "success", true,
                "activo", producto.isActivo()
        ));
    }}