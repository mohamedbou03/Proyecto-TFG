package com.example.tfg.service.Biblioteca.Normalizacion.alias;

import com.example.tfg.model.Biblioteca.Alias.Atributos.CategoriaAlias;
import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import com.example.tfg.repository.Biblioteca.Alias.Producto.CategoriaAliasRepository;
import org.springframework.stereotype.Service;

@Service
public class CategoriaAliasService {
    private final CategoriaAliasRepository categoriaAliasRepository;

    public CategoriaAliasService(CategoriaAliasRepository categoriaAliasRepository) {
        this.categoriaAliasRepository = categoriaAliasRepository;
    }

    public void enlazarAliasExacto(Categoria categoria, String alias) {
        // 1. Limpieza básica (quitar espacios en blanco al inicio/final)
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim();

        // 2. Solo procesamos si el alias es distinto al nombre real (tu lógica original)
        if (!aliasLimpio.equalsIgnoreCase(categoria.getNombreCategoria())) {

            // 3. Comprobamos si este alias ya está registrado para evitar duplicados
            boolean yaExiste = categoriaAliasRepository.existsByValorBruto(aliasLimpio);

            if (!yaExiste) {
                CategoriaAlias categoriaAlias = new CategoriaAlias();
                categoriaAlias.setCategoria(categoria);
                categoriaAlias.setValorBruto(aliasLimpio);
                categoriaAliasRepository.save(categoriaAlias);
            }
        }
    }

}
