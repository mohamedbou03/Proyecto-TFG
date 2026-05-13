package com.example.tfg.service.Albaran;

import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.example.tfg.model.Biblioteca.Alias.Albaran.ProveedorAlias;
import com.example.tfg.model.Biblioteca.Alias.Atributos.*;
import com.example.tfg.model.Biblioteca.Atributos.albaran.Proveedor;
import com.example.tfg.model.Biblioteca.Atributos.producto.*;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.model.Producto.ProductoVariante;
import com.example.tfg.repository.Biblioteca.Alias.Albaran.ProveedorAliasRepository;
import com.example.tfg.repository.Biblioteca.Alias.Producto.*;
import com.example.tfg.repository.Biblioteca.Atributos.Albaran.ProveedorRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Producto.*;
import com.example.tfg.repository.Producto.ProductoRepository;
import com.example.tfg.repository.Producto.ProductoVarianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    private final ProductoRepository productoRepository;
    private final ProductoVarianteRepository productoVarianteRepository;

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
            SubcategoriaAliasRepository subcategoriaAliasRepository,
            ProductoRepository productoRepository,
            ProductoVarianteRepository productoVarianteRepository) {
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
        this.productoRepository = productoRepository;
        this.productoVarianteRepository = productoVarianteRepository;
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
        Color destinoBuscado = colorRepository.findByNombreColorIgnoreCase(destNorm);

        final Color destinoFinal;
        if (destinoBuscado == null) {
            Color nuevo = new Color();
            nuevo.setNombreColor(destNorm);
            destinoFinal = colorRepository.save(nuevo);
        } else {
            destinoFinal = destinoBuscado;
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destinoFinal.getId())) {
            List<ProductoVariante> variantes = productoVarianteRepository.findByColor(exactoBruto);
            variantes.forEach(v -> v.setColor(destinoFinal));
            productoVarianteRepository.saveAll(variantes);
            colorRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            ColorAlias aliasExistente = colorAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                ColorAlias nuevo = new ColorAlias();
                nuevo.setColor(destinoFinal);
                nuevo.setValorBruto(brutoNorm);
                colorAliasRepository.save(nuevo);
            } else if (!aliasExistente.getColor().getId().equals(destinoFinal.getId())) {
                aliasExistente.setColor(destinoFinal);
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
        Categoria destinoBuscado = categoriaRepository.findByNombreCategoriaIgnoreCase(destNorm);

        final Categoria destinoFinal;
        if (destinoBuscado == null) {
            Categoria nuevo = new Categoria();
            nuevo.setNombreCategoria(destNorm);
            destinoFinal = categoriaRepository.save(nuevo);
        } else {
            destinoFinal = destinoBuscado;
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destinoFinal.getId())) {
            List<Producto> productos = productoRepository.findByCategoria(exactoBruto);
            productos.forEach(p -> p.setCategoria(destinoFinal));
            productoRepository.saveAll(productos);

            List<Modelo> modelos = modeloRepository.findByCategoria(exactoBruto);
            modelos.forEach(m -> m.setCategoria(destinoFinal));
            modeloRepository.saveAll(modelos);

            List<Talla> tallas = tallaRepository.findByCategoria(exactoBruto);
            tallas.forEach(t -> t.setCategoria(destinoFinal));
            tallaRepository.saveAll(tallas);

            List<Subcategoria> subcategorias = subcategoriaRepository.findByCategoria(exactoBruto);
            subcategorias.forEach(s -> s.setCategoria(destinoFinal));
            subcategoriaRepository.saveAll(subcategorias);

            categoriaRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            CategoriaAlias aliasExistente = categoriaAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                CategoriaAlias nuevo = new CategoriaAlias();
                nuevo.setCategoria(destinoFinal);
                nuevo.setValorBruto(brutoNorm);
                categoriaAliasRepository.save(nuevo);
            } else if (!aliasExistente.getCategoria().getId().equals(destinoFinal.getId())) {
                aliasExistente.setCategoria(destinoFinal);
                categoriaAliasRepository.save(aliasExistente);
            }
        }
    }

    /* ─── MODELO ─────────────────────────────────────────────── */
    private void confirmarModelo(String bruto, String normalizado, String nombreCategoria) {
        if (bruto == null || normalizado == null) return;

        String brutoNorm = normalizar(bruto);
        String destNorm = normalizar(normalizado);

        Categoria categoria = categoriaRepository.findByNombreCategoriaIgnoreCase(normalizar(nombreCategoria));
        if (categoria == null) {
            categoria = new Categoria();
            categoria.setNombreCategoria(normalizar(nombreCategoria));
            categoria = categoriaRepository.save(categoria);
        }

        Modelo exactoBruto = modeloRepository.findByNombreModeloIgnoreCase(brutoNorm);
        Modelo destinoBuscado = modeloRepository.findByNombreModeloIgnoreCase(destNorm);

        final Modelo destinoFinal;
        if (destinoBuscado == null) {
            Modelo nuevo = new Modelo();
            nuevo.setNombreModelo(destNorm);
            nuevo.setCategoria(categoria);
            destinoFinal = modeloRepository.save(nuevo);
        } else {
            destinoFinal = destinoBuscado;
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destinoFinal.getId())) {
            List<Producto> productos = productoRepository.findByModelo(exactoBruto);
            productos.forEach(p -> p.setModelo(destinoFinal));
            productoRepository.saveAll(productos);
            modeloRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            ModeloAlias aliasExistente = modeloAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                ModeloAlias nuevo = new ModeloAlias();
                nuevo.setModelo(destinoFinal);
                nuevo.setValorBruto(brutoNorm);
                modeloAliasRepository.save(nuevo);
            } else if (!aliasExistente.getModelo().getId().equals(destinoFinal.getId())) {
                aliasExistente.setModelo(destinoFinal);
                modeloAliasRepository.save(aliasExistente);
            }
        }
    }

    /* ─── TALLA ───────────────────────────────────────────────── */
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
        Talla destinoBuscado = tallaRepository.findByNombreTallaIgnoreCase(destNorm);

        final Talla destinoFinal;
        if (destinoBuscado == null) {
            Talla nuevo = new Talla();
            nuevo.setNombreTalla(destNorm);
            nuevo.setCategoria(categoria);
            destinoFinal = tallaRepository.save(nuevo);
        } else {
            destinoFinal = destinoBuscado;
        }

        if (exactoBruto != null && !exactoBruto.getId().equals(destinoFinal.getId())) {
            List<ProductoVariante> variantes = productoVarianteRepository.findByTalla(exactoBruto);
            variantes.forEach(v -> v.setTalla(destinoFinal));
            productoVarianteRepository.saveAll(variantes);
            tallaRepository.delete(exactoBruto);
        }

        if (!brutoNorm.equalsIgnoreCase(destNorm)) {
            TallaAlias aliasExistente = tallaAliasRepository.findByValorBrutoIgnoreCase(brutoNorm);
            if (aliasExistente == null) {
                TallaAlias nuevo = new TallaAlias();
                nuevo.setTalla(destinoFinal);
                nuevo.setValorBruto(brutoNorm);
                tallaAliasRepository.save(nuevo);
            } else if (!aliasExistente.getTalla().getId().equals(destinoFinal.getId())) {
                aliasExistente.setTalla(destinoFinal);
                tallaAliasRepository.save(aliasExistente);
            }
        }
    }

    /* ─── GÉNERO ─────────────────────────────────────────────── */
    private void confirmarGenero(String bruto, String normalizado) {
        if (bruto == null || normalizado == null) return;
        String destNorm = normalizar(normalizado);
        if (generoRepository.findByNombreGeneroIgnoreCase(destNorm) == null) {
            Genero nuevo = new Genero();
            nuevo.setNombreGenero(destNorm);
            generoRepository.save(nuevo);
        }
    }

    /* ─── SUBCATEGORÍA ────────────────────────────────────────── */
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