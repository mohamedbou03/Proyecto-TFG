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

@Service
public class AlbaranService {

    private final AlbaranRepository albaranRepository;
    private final NormalizacionService normalizacionService;

    public AlbaranService(AlbaranRepository albaranRepository,
                          OCRService ocrService,
                          NormalizacionService normalizacionService,
                          StockService stockService) {
        this.albaranRepository = albaranRepository;
        this.normalizacionService = normalizacionService;
    }

    @Transactional
    public Albaran guardarAlbaran(Albaran albaran) {
        return albaranRepository.save(albaran);
    }

    @Transactional
    public NormalizacionResultado normalizarAlbaranConDTOs(Albaran albaran) {
        List<LineaNormalizadaDTO> normalizaciones = new ArrayList<>();

        for (AlbaranLinea linea : albaran.getLineas()) {
            LineaNormalizadaDTO lineaDTO = new LineaNormalizadaDTO();

            ColorDTO colorDTO = normalizacionService.normalizarColor(linea.getColorBruto());
            linea.setColor(colorDTO.getValorNormalizado());
            lineaDTO.setColor(colorDTO);

            CategoriaDTO categoriaDTO = normalizacionService.normalizarCategoria(linea.getCategoriaBruto());
            linea.setCategoria(categoriaDTO.getValorNormalizado());
            lineaDTO.setCategoria(categoriaDTO);


            SubcategoriaDTO subcategoriaDTO = normalizacionService.normalizarSubcategoria(linea.getSubcategoriaBruto());
            linea.setSubcategoria(subcategoriaDTO.getValorNormalizado());
            lineaDTO.setSubcategoria(subcategoriaDTO);


            GeneroDTO generoDTO = normalizacionService.normalizarGenero(linea.getGeneroBruto());
            linea.setGenero(generoDTO.getValorNormalizado());
            lineaDTO.setGenero(generoDTO);


            TallaDTO tallaDTO = normalizacionService.normalizarTalla(linea.getTallaBruto());
            linea.setTalla(tallaDTO.getValorNormalizado());
            lineaDTO.setTalla(tallaDTO);


            ModeloDTO modeloDTO = normalizacionService.normalizarModelo(linea.getModeloBruto());
            linea.setModelo(modeloDTO.getValorNormalizado());
            lineaDTO.setModelo(modeloDTO);

            linea.setCantidad(normalizacionService.normalizarCantidad(linea.getCantidadBruto()));


            linea.setReferencia(normalizacionService.normalizarTexto(linea.getReferenciaBruto()));


            normalizaciones.add(lineaDTO);

        }

        ProveedorDTO proveedorDTO = normalizacionService.normalizarProveedor(albaran.getProveedorBruto());
        albaran.setProveedor(proveedorDTO.getValorNormalizado());

        Albaran guardado = guardarAlbaran(albaran);

// NUEVO: incluir proveedorDTO en el resultado
        return new NormalizacionResultado(guardado, normalizaciones, proveedorDTO);
    }

    // Clase helper para devolver resultado con DTOs
    public static class NormalizacionResultado {
        private final Albaran albaran;
        private final List<LineaNormalizadaDTO> normalizaciones;
        private final ProveedorDTO proveedorDTO; // <-- NUEVO CAMPO

        public NormalizacionResultado(Albaran albaran, List<LineaNormalizadaDTO> normalizaciones, ProveedorDTO proveedorDTO) {
            this.albaran = albaran;
            this.normalizaciones = normalizaciones;
            this.proveedorDTO = proveedorDTO;
        }

        // Getters...
        public Albaran getAlbaran() { return albaran; }
        public List<LineaNormalizadaDTO> getNormalizaciones() { return normalizaciones; }
        public ProveedorDTO getProveedorDTO() { return proveedorDTO; } // <-- NUEVO GETTER
    }

    public List<Albaran> pendientesDeProcesar(LocalDate fechaDesde, LocalDate fechaHasta) {
        Instant desde = (fechaDesde != null) ? fechaDesde.atStartOfDay(ZoneId.systemDefault()).toInstant() : null;
        Instant hasta = (fechaHasta != null) ? fechaHasta.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant() : null;
        return albaranRepository.findPendientesConFechas(desde, hasta);
    }

    public List<Albaran> pendientesDeProcesar() {
        return pendientesDeProcesar(null, null); // llama al nuevo con fechas nulas
    }

    public Albaran getAlbaranBruto(Integer id) {
        return albaranRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Albarán no encontrado"));
    }

    @Transactional(readOnly = true)
    public boolean existeAlbaranDuplicado(String proveedor, String numero) {
        // Si falta alguno de los datos, no podemos asegurar que sea duplicado
        if (proveedor == null || proveedor.isBlank() || numero == null || numero.isBlank()) {
            return false;
        }

        return albaranRepository.findBynAlbaranAndProveedor(numero, proveedor).isPresent();

    }

    // En AlbaranService.java
    @Transactional
    public String procesarNormalizado(Albaran albaranForm) {
        // 1. Obtenemos el Albaran de BD
        Albaran albaranBD = getAlbaranBruto(albaranForm.getId());
        albaranBD.setProveedor(
                albaranForm.getProveedor() != null ? albaranForm.getProveedor() : albaranForm.getProveedorBruto()
        );
        // 2. CONSTRUIMOS UN MAPA DE LAS LÍNEAS DE BD INDEXADO POR ID (Clave para la estabilidad)
        Map<Integer, AlbaranLinea> mapaLineasBD = albaranBD.getLineas().stream()
                .collect(Collectors.toMap(AlbaranLinea::getId, Function.identity()));

        // 3. Iteramos sobre las líneas del FORMULARIO (que es nuestra fuente de verdad actualizada)
        for (AlbaranLinea lineaForm : albaranForm.getLineas()) {
            // Buscamos la línea correspondiente en BD POR SU ID, no por su posición en la lista
            AlbaranLinea lineaBD = mapaLineasBD.get(lineaForm.getId());

            // Medida de seguridad: Si por algún bug el ID no coincide, ignoramos la línea en vez de cruzar datos.
            if (lineaBD == null) {
                // Log de advertencia para detectar anomalías en el futuro
                System.err.println("ADVERTENCIA: Línea con ID " + lineaForm.getId() + " no encontrada en BD. Se omite.");
                continue;
            }

            // Copia exacta de los valores (esto es lo mismo que tenías, pero ahora seguro)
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

            // Validación de errores
            StringBuilder err = buildErrorMessage(lineaBD);
            if (!err.isEmpty()) {
                lineaBD.setErrorNormalizacion(true);
                lineaBD.setMensajeError(err.toString().trim());
            }
        }

        guardarAlbaran(albaranBD);
        return albaranBD.getLineas().stream().anyMatch(AlbaranLinea::isErrorNormalizacion)
                ? "errores" : "ok";
    }

    @Transactional
    public void eliminarAlbaran(Long id) {
        albaranRepository.deleteById(Math.toIntExact(id));
    }

    private StringBuilder buildErrorMessage(AlbaranLinea l) {
        StringBuilder sb = new StringBuilder();
        if (l.getCantidad() == null || l.getCantidad() < 0)        sb.append("Cantidad inválida. ");
        if (l.getModelo()   == null || l.getModelo().isBlank())     sb.append("Falta modelo. ");
        if (l.getCategoria()== null || l.getCategoria().isBlank())  sb.append("Falta categoría. ");
        if (l.getColor()    == null || l.getColor().isBlank())      sb.append("Falta color. ");
        if (l.getTalla()    == null || l.getTalla().isBlank())      sb.append("Falta talla. ");
        if (l.getGenero()   == null || l.getGenero().isBlank())     sb.append("Falta género. ");
        return sb;
    }

}
