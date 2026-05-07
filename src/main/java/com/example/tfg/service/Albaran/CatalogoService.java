package com.example.tfg.service.Albaran;

import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.example.tfg.model.Biblioteca.Alias.Albaran.ProveedorAlias;
import com.example.tfg.model.Biblioteca.Alias.Atributos.*;
import com.example.tfg.model.Biblioteca.Atributos.albaran.Proveedor;
import com.example.tfg.model.Biblioteca.Atributos.producto.*;
import com.example.tfg.repository.Biblioteca.Alias.Albaran.ProveedorAliasRepository;
import com.example.tfg.repository.Biblioteca.Alias.Producto.*;
import com.example.tfg.repository.Biblioteca.Atributos.Albaran.ProveedorRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final ModeloRepository modeloRepository;
    private final ProveedorRepository proveedorRepository;
    private final ColorRepository colorRepository;
    private final TallaRepository tallaRepository;
    private final GeneroRepository generoRepository;
    private final SubcategoriaRepository subcategoriaRepository;

    private final CategoriaAliasRepository categoriaAliasRepository;
    private final ModeloAliasRepository modeloAliasRepository;
    private final TallaAliasRepository tallaAliasRepository;
    private final ColorAliasRepository colorAliasRepository;
    private final ProveedorAliasRepository proveedorAliasRepository;
    private final SubcategoriaAliasRepository subcategoriaAliasRepository;

    public CatalogoService(
            CategoriaRepository categoriaRepository,
            ModeloRepository modeloRepository,
            ProveedorRepository proveedorRepository,
            ColorRepository colorRepository,
            TallaRepository tallaRepository,
            GeneroRepository generoRepository,
            SubcategoriaRepository subcategoriaRepository,
            CategoriaAliasRepository categoriaAliasRepository,
            ModeloAliasRepository modeloAliasRepository,
            TallaAliasRepository tallaAliasRepository,
            ColorAliasRepository colorAliasRepository,
            ProveedorAliasRepository proveedorAliasRepository,
            SubcategoriaAliasRepository subcategoriaAliasRepository) {
        this.categoriaRepository = categoriaRepository;
        this.modeloRepository = modeloRepository;
        this.proveedorRepository = proveedorRepository;
        this.colorRepository = colorRepository;
        this.tallaRepository = tallaRepository;
        this.generoRepository = generoRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.categoriaAliasRepository = categoriaAliasRepository;
        this.modeloAliasRepository = modeloAliasRepository;
        this.tallaAliasRepository = tallaAliasRepository;
        this.colorAliasRepository = colorAliasRepository;
        this.proveedorAliasRepository = proveedorAliasRepository;
        this.subcategoriaAliasRepository = subcategoriaAliasRepository;
    }

    public void persistirAtributosConfirmados(Albaran albaran) {
        confirmarProveedor(albaran.getProveedorBruto(), albaran.getProveedor());
        for (AlbaranLinea linea : albaran.getLineas()) {
            confirmarColor(linea.getColorBruto(), linea.getColor());
            confirmarCategoria(linea.getCategoriaBruto(), linea.getCategoria());
            confirmarModelo(linea.getModeloBruto(), linea.getModelo(), linea.getCategoria());
            confirmarTalla(linea.getTallaBruto(), linea.getTalla(), linea.getCategoria());
            confirmarGenero(linea.getGeneroBruto(), linea.getGenero());
            confirmarSubcategoria(linea.getSubcategoriaBruto(), linea.getSubcategoria(), linea.getCategoria());
        }
    }

    /* ─── PROVEEDOR ─────────────────────────────────────────── */
    private void confirmarProveedor(String bruto, String normalizado) {
        if (bruto == null || normalizado == null) return;
        String brutoNorm = normalizar(bruto);
        String destNorm = normalizar(normalizado);

        Proveedor exactoBruto = proveedorRepository.findByNombreProveedorIgnoreCase(brutoNorm);
        Proveedor destino = proveedorRepository.findByNombreProveedorIgnoreCase(destNorm);
        if (destino == null) {
            destino = new Proveedor();
            destino.setNombreProveedor(destNorm);
            destino = proveedorRepository.save(destino);
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destino.getId())) {
            proveedorRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            ProveedorAlias aliasExistente = proveedorAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                ProveedorAlias nuevo = new ProveedorAlias();
                nuevo.setProveedor(destino);
                nuevo.setValorBruto(brutoNorm);
                // ✅ NO ponemos nuevo.setId() - Hibernate lo genera automáticamente
                proveedorAliasRepository.save(nuevo);
            } else if (!aliasExistente.getProveedor().getId().equals(destino.getId())) {
                aliasExistente.setProveedor(destino);
                proveedorAliasRepository.save(aliasExistente);
            }
        }
    }

    /* ─── COLOR ────────────────────────────────────────────── */
    private void confirmarColor(String bruto, String normalizado) {
        if (bruto == null || normalizado == null) return;
        String brutoNorm = normalizar(bruto);
        String destNorm = normalizar(normalizado);

        Color exactoBruto = colorRepository.findByNombreColorIgnoreCase(brutoNorm);
        Color destino = colorRepository.findByNombreColorIgnoreCase(destNorm);
        if (destino == null) {
            destino = new Color();
            destino.setNombreColor(destNorm);
            destino = colorRepository.save(destino);
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destino.getId())) {
            colorRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            ColorAlias aliasExistente = colorAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                ColorAlias nuevo = new ColorAlias();
                nuevo.setColor(destino);
                nuevo.setValorBruto(brutoNorm);
                colorAliasRepository.save(nuevo);
            } else if (!aliasExistente.getColor().getId().equals(destino.getId())) {
                aliasExistente.setColor(destino);
                colorAliasRepository.save(aliasExistente);
            }
        }
    }

    /* ─── CATEGORÍA ────────────────────────────────────────── */
    private void confirmarCategoria(String bruto, String normalizado) {
        if (bruto == null || normalizado == null) return;
        String brutoNorm = normalizar(bruto);
        String destNorm = normalizar(normalizado);

        Categoria exactoBruto = categoriaRepository.findByNombreCategoriaIgnoreCase(brutoNorm);
        Categoria destino = categoriaRepository.findByNombreCategoriaIgnoreCase(destNorm);
        if (destino == null) {
            destino = new Categoria();
            destino.setNombreCategoria(destNorm);
            destino = categoriaRepository.save(destino);
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destino.getId())) {
            categoriaRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            CategoriaAlias aliasExistente = categoriaAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                CategoriaAlias nuevo = new CategoriaAlias();
                nuevo.setCategoria(destino);
                nuevo.setValorBruto(brutoNorm);
                categoriaAliasRepository.save(nuevo);
            } else if (!aliasExistente.getCategoria().getId().equals(destino.getId())) {
                aliasExistente.setCategoria(destino);
                categoriaAliasRepository.save(aliasExistente);
            }
        }
    }

    /* ─── MODELO (asociado a Categoría) ─────────────────────── */
    private void confirmarModelo(String bruto, String normalizado, String nombreCategoria) {
        if (bruto == null || normalizado == null) return;

        String brutoNorm = normalizar(bruto);
        String destNorm = normalizar(normalizado);

        // Buscamos la categoría (la necesitaremos si creamos el modelo)
        Categoria categoria = categoriaRepository.findByNombreCategoriaIgnoreCase(normalizar(nombreCategoria));
        if (categoria == null) {
            categoria = new Categoria();
            categoria.setNombreCategoria(normalizar(nombreCategoria));
            categoria = categoriaRepository.save(categoria);
        }

        // Búsqueda del modelo exacto bruto (solo por nombre)
        Modelo exactoBruto = modeloRepository.findByNombreModeloIgnoreCase(brutoNorm);

        // Búsqueda o creación del modelo destino (solo por nombre)
        Modelo destino = modeloRepository.findByNombreModeloIgnoreCase(destNorm);
        if (destino == null) {
            destino = new Modelo();
            destino.setNombreModelo(destNorm);
            destino.setCategoria(categoria);   // asignamos categoría
            destino = modeloRepository.save(destino);
        }

        // Degradar exacto antiguo si es diferente
        if (exactoBruto != null && !exactoBruto.getId().equals(destino.getId())) {
            modeloRepository.delete(exactoBruto);
        }

        // Gestionar alias
        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            ModeloAlias aliasExistente = modeloAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                ModeloAlias nuevo = new ModeloAlias();
                nuevo.setModelo(destino);
                nuevo.setValorBruto(brutoNorm);
                modeloAliasRepository.save(nuevo);
            } else if (!aliasExistente.getModelo().getId().equals(destino.getId())) {
                aliasExistente.setModelo(destino);
                modeloAliasRepository.save(aliasExistente);
            }
        }
    }
    /* ─── TALLA (asociada a Categoría) ───────────────────────── */
    private void confirmarTalla(String bruto, String normalizado, String nombreCategoria) {
        if (bruto == null || normalizado == null) return;
        String brutoNorm = normalizar(bruto);
        String destNorm = normalizar(normalizado);

        Categoria categoria = categoriaRepository.findByNombreCategoriaIgnoreCase(normalizar(nombreCategoria));
        if (categoria == null) {
            categoria = new Categoria();
            categoria.setNombreCategoria(normalizar(nombreCategoria));
            categoria = categoriaRepository.save(categoria);
        }

        Talla exactoBruto = tallaRepository.findByNombreTallaIgnoreCase(brutoNorm);
        Talla destino = tallaRepository.findByNombreTallaIgnoreCase(destNorm);
        if (destino == null) {
            destino = new Talla();
            destino.setNombreTalla(destNorm);
            destino.setCategoria(categoria);
            destino = tallaRepository.save(destino);
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destino.getId())) {
            tallaRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            TallaAlias aliasExistente = tallaAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                TallaAlias nuevo = new TallaAlias();
                nuevo.setTalla(destino);
                nuevo.setValorBruto(brutoNorm);
                tallaAliasRepository.save(nuevo);
            } else if (!aliasExistente.getTalla().getId().equals(destino.getId())) {
                aliasExistente.setTalla(destino);
                tallaAliasRepository.save(aliasExistente);
            }
        }
    }

    /* ─── GÉNERO (sin alias) ───────────────────────────────── */
    private void confirmarGenero(String bruto, String normalizado) {
        if (bruto == null || normalizado == null) return;
        String destNorm = normalizar(normalizado);
        if (generoRepository.findByNombreGeneroIgnoreCase(destNorm) == null) {
            Genero nuevo = new Genero();
            nuevo.setNombreGenero(destNorm);
            generoRepository.save(nuevo);
        }
    }

    /* ─── SUBCATEGORÍA (opcional, con alias) ────────────────── */
    private void confirmarSubcategoria(String bruto, String normalizado, String nombreCategoria) {
        if (normalizado == null || normalizado.isBlank()) return;
        String destNorm = normalizar(normalizado);
        String brutoNorm = bruto != null ? normalizar(bruto) : destNorm;

        Categoria categoria = categoriaRepository.findByNombreCategoriaIgnoreCase(normalizar(nombreCategoria));
        if (categoria == null) {
            categoria = new Categoria();
            categoria.setNombreCategoria(normalizar(nombreCategoria));
            categoria = categoriaRepository.save(categoria);
        }

        Subcategoria destino = subcategoriaRepository.findByNombreSubcategoriaIgnoreCase(destNorm);
        if (destino == null) {
            destino = new Subcategoria();
            destino.setNombreSubcategoria(destNorm);
            destino.setCategoria(categoria);
            destino = subcategoriaRepository.save(destino);
        }

        // Si había un valor bruto diferente, gestionamos alias
        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            SubcategoriaAlias aliasExistente = subcategoriaAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                SubcategoriaAlias nuevo = new SubcategoriaAlias();
                nuevo.setSubcategoria(destino);
                nuevo.setValorBruto(brutoNorm);
                subcategoriaAliasRepository.save(nuevo);
            } else if (!aliasExistente.getSubcategoria().getId().equals(destino.getId())) {
                aliasExistente.setSubcategoria(destino);
                subcategoriaAliasRepository.save(aliasExistente);
            }
        }
    }

    private String normalizar(String valor) {
        return valor == null ? null : valor.trim().toUpperCase();
    }
}