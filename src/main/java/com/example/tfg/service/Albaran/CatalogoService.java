package com.example.tfg.service.Albaran;

import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Biblioteca.Atributos.producto.Color;
import com.example.tfg.model.Biblioteca.Atributos.producto.Modelo;
import com.example.tfg.model.Biblioteca.Atributos.producto.Talla;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Albaran.ProveedorService;
import com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Producto.*;
import com.example.tfg.service.Biblioteca.Normalizacion.alias.CategoriaAliasService;
import com.example.tfg.service.Biblioteca.Normalizacion.alias.ColorAliasService;
import com.example.tfg.service.Biblioteca.Normalizacion.alias.ModeloAliasService;
import com.example.tfg.service.Biblioteca.Normalizacion.alias.TallaAliasService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CatalogoService {

    private final CategoriaService categoriaService;
    private final ModeloService modeloService;
    private final ProveedorService proveedorService;
    private final ColorService colorService;
    private final TallaService tallaService;
    private final GeneroService generoService;
    private final CategoriaAliasService categoriaAliasService;
    private final ModeloAliasService modeloAliasService;
    private final TallaAliasService tallaAliasService;
    private final ColorAliasService colorAliasService;

    // Eliminado ProductoVarianteService que no se usaba
    public CatalogoService(
            CategoriaService categoriaService,
            ModeloService modeloService,
            ProveedorService proveedorService,
            ColorService colorService,
            TallaService tallaService,
            GeneroService generoService,
            CategoriaAliasService categoriaAliasService,
            ModeloAliasService modeloAliasService,
            TallaAliasService tallaAliasService,
            ColorAliasService colorAliasService) {
        this.categoriaService = categoriaService;
        this.modeloService = modeloService;
        this.proveedorService = proveedorService;
        this.colorService = colorService;
        this.tallaService = tallaService;
        this.generoService = generoService;
        this.categoriaAliasService = categoriaAliasService;
        this.modeloAliasService = modeloAliasService;
        this.tallaAliasService = tallaAliasService;
        this.colorAliasService = colorAliasService;
    }

    @Transactional
    public void persistirAtributosConfirmados(Albaran albaran) {
        // 1. El proveedor es de cabecera, se procesa una vez
        proveedorService.buscarOCrear(albaran.getProveedor());

        for (AlbaranLinea linea : albaran.getLineas()) {

            // 2. Procesar Categoría
            Categoria categoria = categoriaService.buscarOCrear(linea.getCategoria());
            categoriaAliasService.enlazarAliasExacto(categoria, linea.getCategoriaBruto());

            // 3. Procesar Color (Importante: Color suele ser necesario para el Modelo)
            Color color = colorService.buscarOCrear(linea.getColor());
            colorAliasService.enlazarAliasExacto(color, linea.getColorBruto());

            // 4. Procesar Modelo
            Modelo modelo = modeloService.buscarOCrear(linea.getModelo(), linea.getColor());
            modeloAliasService.enlazarAliasExacto(modelo, linea.getModeloBruto());

            // 5. Procesar Talla
            Talla talla = tallaService.buscarOCrear(linea.getTalla(), linea.getCategoria());
            tallaAliasService.enlazarAliasExacto(talla, linea.getTallaBruto());

            // 6. Procesar Género (asumo que aquí no usas alias o es un valor fijo)
            generoService.buscarOCrear(linea.getGenero());
        }
    }
}