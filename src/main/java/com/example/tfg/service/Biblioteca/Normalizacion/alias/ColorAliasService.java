package com.example.tfg.service.Biblioteca.Normalizacion.alias;

import com.example.tfg.model.Biblioteca.Alias.Atributos.ColorAlias;
import com.example.tfg.model.Biblioteca.Atributos.producto.Color;
import com.example.tfg.repository.Biblioteca.Alias.Producto.ColorAliasRepository;
import org.springframework.stereotype.Service;

@Service
public class ColorAliasService {

    private final ColorAliasRepository colorAliasRepository;

    public ColorAliasService(ColorAliasRepository colorAliasRepository) {
        this.colorAliasRepository = colorAliasRepository;
    }

    public void enlazarAliasExacto(Color color, String alias) {
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim().toUpperCase();

        // Si el alias es igual al nombre normalizado, no se guarda
        if (aliasLimpio.equalsIgnoreCase(color.getNombreColor())) return;

        // Buscar alias existente con el mismo texto
        ColorAlias existente = colorAliasRepository.findByValorBrutoIgnoreCase(aliasLimpio);
        if (existente != null) {
            // Actualizar el color al que apunta este alias
            existente.setColor(color);
            colorAliasRepository.save(existente);
        } else {
            // No existe, crear nuevo alias
            ColorAlias nuevo = new ColorAlias();
            nuevo.setColor(color);
            nuevo.setValorBruto(aliasLimpio);
            colorAliasRepository.save(nuevo);
        }
    }
}