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
        String aliasLimpio = alias.trim().toUpperCase();

        // Si el alias es igual al nombre normalizado, no se guarda
        if (aliasLimpio.equalsIgnoreCase(subcategoria.getNombreSubcategoria())) return;

        // Buscar alias existente con el mismo texto
        SubcategoriaAlias existente = subcategoriaAliasRepository.findByValorBrutoIgnoreCase(aliasLimpio);
        if (existente != null) {
            // Actualizar la subcategoría a la que apunta este alias
            existente.setSubcategoria(subcategoria);
            subcategoriaAliasRepository.save(existente);
        } else {
            // No existe, crear nuevo alias
            SubcategoriaAlias nuevo = new SubcategoriaAlias();
            nuevo.setSubcategoria(subcategoria);
            nuevo.setValorBruto(aliasLimpio);
            subcategoriaAliasRepository.save(nuevo);
        }
    }
}