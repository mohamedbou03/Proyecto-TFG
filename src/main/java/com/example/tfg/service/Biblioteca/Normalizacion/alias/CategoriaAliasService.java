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
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim().toUpperCase();

        // Si el alias es igual al nombre normalizado, no se guarda
        if (aliasLimpio.equalsIgnoreCase(categoria.getNombreCategoria())) return;

        // Buscar alias existente con el mismo texto
        CategoriaAlias existente = categoriaAliasRepository.findByValorBrutoIgnoreCase(aliasLimpio);
        if (existente != null) {
            // Actualizar la categoría a la que apunta este alias
            existente.setCategoria(categoria);
            categoriaAliasRepository.save(existente);
        } else {
            // No existe, crear nuevo alias
            CategoriaAlias nuevo = new CategoriaAlias();
            nuevo.setCategoria(categoria);
            nuevo.setValorBruto(aliasLimpio);
            categoriaAliasRepository.save(nuevo);
        }
    }
}