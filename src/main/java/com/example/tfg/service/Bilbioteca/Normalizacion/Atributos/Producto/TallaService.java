package com.example.tfg.service.Bilbioteca.Normalizacion.Atributos.Producto;

import com.example.tfg.dto.Bilbioteca.Producto.TallaDTO;
import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Bilbioteca.Alias.Atributos.TallaAlias;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Talla;
import com.example.tfg.repository.Bilbioteca.Alias.Producto.TallaAliasRepository;
import com.example.tfg.repository.Bilbioteca.Atributos.Producto.CategoriaRepository;
import com.example.tfg.repository.Bilbioteca.Atributos.Producto.TallaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TallaService {

    private final TallaRepository tallaRepository;
    private final CategoriaRepository categoriaRepository;
    private final TallaAliasRepository tallaAliasRepository;

    public TallaService(TallaRepository tallaRepository,
                        TallaAliasRepository tallaAliasRepository,
                        CategoriaRepository categoriaRepository) {
        this.tallaRepository = tallaRepository;
        this.categoriaRepository = categoriaRepository;
        this.tallaAliasRepository = tallaAliasRepository;
    }


    /**
     * Crear o guardar talla vinculada a una categoría
     */
    public Talla crearTalla(String categoriaProducto, String nombreTalla) {
        if (nombreTalla == null || nombreTalla.isBlank()) return null;

        Categoria categoria = categoriaRepository.findByNombreCategoria(categoriaProducto);

        Talla talla = new Talla(nombreTalla);
        if (categoria != null) {
            talla.setCategoria(categoria);
        }
        talla.setNombreTalla(limpiarTalla(nombreTalla));
        return tallaRepository.save(talla);
    }

    /**
     * Eliminar talla por id
     */
    public void eliminarTalla(Long idTalla) {
        tallaRepository.deleteById(idTalla);
    }

    /**
     * Obtener todas las tallas existentes
     */
    public List<Talla> obtenerTodas() {
        return tallaRepository.findAll();
    }

    /**
     * Limpiar y normalizar el nombre de la talla
     */
    private String limpiarTalla(String nombreTalla) {
        if (nombreTalla == null) return null;

        return nombreTalla
                .trim()
                .toUpperCase()
                // Eliminar prefijos T/, T-, T\
                .replaceAll("^T[/\\-\\\\]", "")
                // Normalizar guiones internos y barras si hace falta
                .replaceAll("\\s+", "");
    }

    /**
     * Normalizar talla para pipeline OCR / entrada manual
     */
    public TallaDTO normalizarTalla(String nombreTalla) {
        TallaDTO dto = new TallaDTO();

        if (nombreTalla == null || nombreTalla.isBlank()) {
            dto.setValorBruto("");
            dto.setValorNormalizado("UNICO");
            dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
            dto.setSugerencias(List.of());
            return dto;
        }

        // 1️⃣ Limpiar y estandarizar
        String valorLimpio = limpiarTalla(nombreTalla);
        dto.setValorBruto(valorLimpio);

        // 2️⃣ Verificar si existe exacto
        Talla talla = tallaRepository.findByNombreTallaIgnoreCase(valorLimpio);
        if (talla != null) {
            dto.setValorNormalizado(talla.getNombreTalla());
            dto.setEstado(EstadoNormalizacion.EXACTO);
            return dto;
        }

        // 3️⃣ Verificar alias
        TallaAlias alias = tallaAliasRepository.findByValorBrutoIgnoreCase(valorLimpio);
        if (alias != null) {
            dto.setValorNormalizado(alias.getTalla().getNombreTalla());
            dto.setEstado(EstadoNormalizacion.ALIAS);
            return dto;
        }

        // 4️⃣ Valor nuevo: sugerir posibles coincidencias
        dto.setValorNormalizado(valorLimpio);
        dto.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
        dto.setSugerencias(tallaRepository.findAll()
                .stream()
                .map(Talla::getNombreTalla)
                .collect(Collectors.toList()));

        return dto;
    }

  /*  @Transactional
    public Talla persistir(TallaDTO dto) {
        if (dto == null || dto.getValorNormalizado() == null) return null;

        Talla existente = tallaRepository.findByNombreTallaIgnoreCase(dto.getValorNormalizado());
        if (existente != null) return existente;

        Talla talla = new Talla(dto.getValorNormalizado());
        return tallaRepository.save(talla);
    }*/

    public Talla buscarOCrear(String nombreTalla,String nombreCategoria) {
        if (nombreTalla == null || nombreTalla.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la talla no puede estar vacío");
        }

        // Normalizamos el nombre (trim + mayúsculas o minúsculas según tu convención)
        String tallaNormalizada = nombreTalla.trim().toUpperCase();

        // Buscar en la base de datos

        if (tallaRepository.findByNombreTalla(tallaNormalizada) == null) {
            // No existe → creamos una nueva talla
            Talla nuevaTalla = new Talla();
            nuevaTalla.setNombreTalla(tallaNormalizada);
            nuevaTalla.setCategoria(categoriaRepository.findByNombreCategoria(nombreCategoria));
            return tallaRepository.save(nuevaTalla);
        } else {
            return tallaRepository.findByNombreTalla(tallaNormalizada);
        }


    }

    public List<Talla> findAll() {
        return  tallaRepository.findAll();
    }
}

