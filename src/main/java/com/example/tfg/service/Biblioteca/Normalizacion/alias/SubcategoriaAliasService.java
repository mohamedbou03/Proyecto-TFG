package com.example.tfg.service.Biblioteca.Normalizacion.alias;

import com.example.tfg.model.Biblioteca.Alias.Atributos.SubcategoriaAlias;
import com.example.tfg.model.Biblioteca.Atributos.producto.Subcategoria;
import com.example.tfg.repository.Biblioteca.Alias.Producto.SubcategoriaAliasRepository;
import org.springframework.stereotype.Service;

@Service
public class SubcategoriaAliasService {

    private final SubcategoriaAliasRepository subcategoriaAliasRepository;

    public SubcategoriaAliasService(SubcategoriaAliasRepository subcategoriaAliasRepository) {
        this.subcategoriaAliasRepository = subcategoriaAliasRepository;
    }

    public void enlazarAliasExacto(Subcategoria subcategoria, String alias) {
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim();

        if (!aliasLimpio.equalsIgnoreCase(subcategoria.getNombreSubcategoria()) &&
                !subcategoriaAliasRepository.existsByValorBruto(aliasLimpio)) {

            SubcategoriaAlias subcategoriaAlias = new SubcategoriaAlias();
            subcategoriaAlias.setSubcategoria(subcategoria);
            subcategoriaAlias.setValorBruto(aliasLimpio);
            subcategoriaAliasRepository.save(subcategoriaAlias);
        }
    }
}