package com.example.tfg.service.Albaran;

import com.example.tfg.dto.Bilbioteca.Albaran.ProveedorDTO;
import com.example.tfg.dto.Bilbioteca.Producto.*;
import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.example.tfg.repository.Albaran.AlbaranRepository;
import com.example.tfg.service.Biblioteca.Normalizacion.NormalizacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Servicio encargado de la lógica de negocio relacionada con albaranes.
 * Gestiona:
 * - Persistencia de albaranes
 * - Normalización de datos brutos
 * - Procesamiento de albaranes normalizados
 * - Búsqueda de duplicados
 *
 * @author Mohamed
 * @version 1.0
 * @since 2025-04-10
 */
@Service
public class AlbaranService {

    private final AlbaranRepository albaranRepository;
    private final NormalizacionService normalizacionService;

    /**
     * Constructor con inyección de dependencias.
     *
     * @param albaranRepository      Repositorio de albaranes.
     * @param ocrService             Servicio OCR (inyectado pero no utilizado aquí).
     * @param normalizacionService   Servicio de normalización.
     * @param stockService           Servicio de stock (inyectado pero no utilizado aquí).
     */
    public AlbaranService(AlbaranRepository albaranRepository,
                          OCRService ocrService,
                          NormalizacionService normalizacionService,
                          StockService stockService) {
        this.albaranRepository = albaranRepository;
        this.normalizacionService = normalizacionService;
    }

    /**
     * Guarda un albarán en la base de datos.
     *
     * @param albaran Objeto Albaran a persistir.
     * @return Albarán guardado con ID generado.
     */
    @Transactional
    public Albaran guardarAlbaran(Albaran albaran) {
        return albaranRepository.save(albaran);
    }

    /**
     * Normaliza todas las líneas y el proveedor de un albarán.
     * Este método se llama en el paso inicial para mostrar sugerencias al usuario.
     * NO persiste cambios en BD (Thymeleaf se encarga del binding).
     *
     * @param albaran Albarán con datos brutos.
     * @return Objeto con albarán normalizado, DTOs de líneas y proveedor.
     */
    @Transactional
    public NormalizacionResultado normalizarAlbaranConDTOs(Albaran albaran) {
        List<LineaNormalizadaDTO> normalizaciones = new ArrayList<>();

        // Normalizar cada línea
        for (AlbaranLinea linea : albaran.getLineas()) {
            LineaNormalizadaDTO lineaDTO = new LineaNormalizadaDTO();

            // Color
            ColorDTO colorDTO = normalizacionService.normalizarColor(linea.getColorBruto());
            linea.setColor(colorDTO.getValorNormalizado());
            lineaDTO.setColor(colorDTO);

            // Categoría
            CategoriaDTO categoriaDTO = normalizacionService.normalizarCategoria(linea.getCategoriaBruto());
            linea.setCategoria(categoriaDTO.getValorNormalizado());
            lineaDTO.setCategoria(categoriaDTO);

            // Subcategoría
            SubcategoriaDTO subcategoriaDTO = normalizacionService.normalizarSubcategoria(linea.getSubcategoriaBruto());
            linea.setSubcategoria(subcategoriaDTO.getValorNormalizado());
            lineaDTO.setSubcategoria(subcategoriaDTO);

            // Género
            GeneroDTO generoDTO = normalizacionService.normalizarGenero(linea.getGeneroBruto());
            linea.setGenero(generoDTO.getValorNormalizado());
            lineaDTO.setGenero(generoDTO);

            // Talla
            TallaDTO tallaDTO = normalizacionService.normalizarTalla(linea.getTallaBruto());
            linea.setTalla(tallaDTO.getValorNormalizado());
            lineaDTO.setTalla(tallaDTO);

            // Modelo
            ModeloDTO modeloDTO = normalizacionService.normalizarModelo(linea.getModeloBruto());
            linea.setModelo(modeloDTO.getValorNormalizado());
            lineaDTO.setModelo(modeloDTO);

            // Cantidad y referencia
            linea.setCantidad(normalizacionService.normalizarCantidad(linea.getCantidadBruto()));
            linea.setReferencia(normalizacionService.normalizarTexto(linea.getReferenciaBruto()));

            normalizaciones.add(lineaDTO);
        }

        // Normalizar proveedor
        ProveedorDTO proveedorDTO = normalizacionService.normalizarProveedor(albaran.getProveedorBruto());
        albaran.setProveedor(proveedorDTO.getValorNormalizado());

        // Guardar el albarán con los datos normalizados
        Albaran guardado = guardarAlbaran(albaran);

        return new NormalizacionResultado(guardado, normalizaciones, proveedorDTO);
    }

    /**
     * Clase helper para retornar los resultados de la normalización.
     */
    public static class NormalizacionResultado {
        private final Albaran albaran;
        private final List<LineaNormalizadaDTO> normalizaciones;
        private final ProveedorDTO proveedorDTO;

        public NormalizacionResultado(Albaran albaran, List<LineaNormalizadaDTO> normalizaciones, ProveedorDTO proveedorDTO) {
            this.albaran = albaran;
            this.normalizaciones = normalizaciones;
            this.proveedorDTO = proveedorDTO;
        }

        public Albaran getAlbaran() {
            return albaran;
        }

        public List<LineaNormalizadaDTO> getNormalizaciones() {
            return normalizaciones;
        }

        public ProveedorDTO getProveedorDTO() {
            return proveedorDTO;
        }
    }

    /**
     * Obtiene los albaranes pendientes de procesar dentro de un rango de fechas.
     *
     * @param fechaDesde Fecha de inicio (nula si no hay filtro).
     * @param fechaHasta Fecha de fin (nula si no hay filtro).
     * @return Lista de albaranes pendientes.
     */
    public List<Albaran> pendientesDeProcesar(LocalDate fechaDesde, LocalDate fechaHasta, String nAlbaran) {
        Instant desde = (fechaDesde != null) ? fechaDesde.atStartOfDay(ZoneId.systemDefault()).toInstant() : null;
        Instant hasta = (fechaHasta != null) ? fechaHasta.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant() : null;
        return albaranRepository.findPendientesConFechasYNumero(desde, hasta, nAlbaran);
    }

    /**
     * Obtiene todos los albaranes pendientes sin filtro de fechas.
     *
     * @return Lista de albaranes pendientes.
     */
    public List<Albaran> pendientesDeProcesar() {
        return pendientesDeProcesar(null, null,null);
    }

    /**
     * Obtiene un albarán por su ID.
     *
     * @param id Identificador del albarán.
     * @return Albarán encontrado.
     * @throws IllegalArgumentException Si el albarán no existe.
     */
    public Albaran getAlbaranBruto(Integer id) {
        return albaranRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Albarán no encontrado"));
    }

    /**
     * Verifica si existe un albarán duplicado con el mismo proveedor y número.
     *
     * @param proveedor Nombre del proveedor.
     * @param numero    Número de albarán.
     * @return true si existe duplicado, false en caso contrario.
     */
    @Transactional(readOnly = true)
    public boolean existeAlbaranDuplicado(String proveedor, String numero) {
        // Si falta alguno de los datos, no podemos asegurar que sea duplicado
        if (proveedor == null || proveedor.isBlank() || numero == null || numero.isBlank()) {
            return false;
        }

        return albaranRepository.findBynAlbaranAndProveedor(numero, proveedor).isPresent();
    }

    /**
     * Procesa un albarán ya normalizado por el usuario.
     * Valida que todos los campos obligatorios estén rellenos.
     * ⚠️ IMPORTANTE: Solo actualiza el proveedor si viene válido del formulario.
     *
     * @param albaranForm Albarán con datos del formulario confirmados.
     * @return "ok" si todo está correcto, "errores" si hay campos vacíos.
     */
    @Transactional
    public String procesarNormalizado(Albaran albaranForm) {
        // 1. Obtenemos el Albaran de BD
        Albaran albaranBD = getAlbaranBruto(albaranForm.getId());

        // 2. ⚠️ IMPORTANTE: SOLO ACTUALIZA PROVEEDOR SI VIENE VÁLIDO DEL FORMULARIO
        // Validamos que el proveedor del formulario no sea null ni vacío
        if (albaranForm.getProveedor() != null && !albaranForm.getProveedor().isBlank()) {
            albaranBD.setProveedor(albaranForm.getProveedor());
        }
        // Si el formulario no tiene proveedor válido, mantenemos el que ya existe en BD

        // 3. CONSTRUIMOS UN MAPA DE LAS LÍNEAS DE BD INDEXADO POR ID
        Map<Integer, AlbaranLinea> mapaLineasBD = albaranBD.getLineas().stream()
                .collect(Collectors.toMap(AlbaranLinea::getId, Function.identity()));

        // 4. Iteramos sobre las líneas del FORMULARIO (que es nuestra fuente de verdad actualizada)
        for (AlbaranLinea lineaForm : albaranForm.getLineas()) {
            // Buscamos la línea correspondiente en BD POR SU ID
            AlbaranLinea lineaBD = mapaLineasBD.get(lineaForm.getId());

            // Medida de seguridad: Si por algún bug el ID no coincide, ignoramos la línea
            if (lineaBD == null) {
                System.err.println("ADVERTENCIA: Línea con ID " + lineaForm.getId() + " no encontrada en BD. Se omite.");
                continue;
            }

            // Copia exacta de los valores normalizados desde el formulario a BD
            lineaBD.setCantidad(lineaForm.getCantidad());
            lineaBD.setModelo(lineaForm.getModelo());
            lineaBD.setReferencia(lineaForm.getReferencia());
            lineaBD.setCategoria(lineaForm.getCategoria());
            lineaBD.setSubcategoria(lineaForm.getSubcategoria());
            lineaBD.setColor(lineaForm.getColor());
            lineaBD.setTalla(lineaForm.getTalla());
            lineaBD.setGenero(lineaForm.getGenero());
            lineaBD.setErrorNormalizacion(false);
            lineaBD.setMensajeError(null);

            // Validación de errores en la línea
            StringBuilder err = buildErrorMessage(lineaBD);
            if (!err.isEmpty()) {
                lineaBD.setErrorNormalizacion(true);
                lineaBD.setMensajeError(err.toString().trim());
            }
        }

        // Guardamos el albarán con todas sus líneas actualizadas
        guardarAlbaran(albaranBD);

        // Retornamos "errores" si hay alguna línea con error, "ok" en caso contrario
        return albaranBD.getLineas().stream().anyMatch(AlbaranLinea::isErrorNormalizacion)
                ? "errores" : "ok";
    }

    /**
     * Elimina un albarán de la base de datos.
     *
     * @param id Identificador del albarán.
     */
    @Transactional
    public void eliminarAlbaran(Long id) {
        albaranRepository.deleteById(Math.toIntExact(id));
    }

    /**
     * Construye un mensaje de error para una línea de albarán.
     * Valida que todos los campos obligatorios estén rellenos.
     *
     * @param linea Línea a validar.
     * @return StringBuilder con los errores encontrados (vacío si no hay errores).
     */
    private StringBuilder buildErrorMessage(AlbaranLinea linea) {
        StringBuilder sb = new StringBuilder();

        if (linea.getCantidad() == null || linea.getCantidad() < 0) {
            sb.append("Cantidad inválida. ");
        }
        if (linea.getModelo() == null || linea.getModelo().isBlank()) {
            sb.append("Falta modelo. ");
        }
        if (linea.getCategoria() == null || linea.getCategoria().isBlank()) {
            sb.append("Falta categoría. ");
        }
        if (linea.getColor() == null || linea.getColor().isBlank()) {
            sb.append("Falta color. ");
        }
        if (linea.getTalla() == null || linea.getTalla().isBlank()) {
            sb.append("Falta talla. ");
        }
        if (linea.getGenero() == null || linea.getGenero().isBlank()) {
            sb.append("Falta género. ");
        }

        return sb;
    }
}