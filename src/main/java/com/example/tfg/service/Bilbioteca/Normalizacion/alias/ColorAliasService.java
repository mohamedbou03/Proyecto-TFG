package com.example.tfg.service.Bilbioteca.Normalizacion.alias;

import com.example.tfg.model.Bilbioteca.Alias.Atributos.ColorAlias;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Color;
import com.example.tfg.repository.Bilbioteca.Alias.Producto.ColorAliasRepository;
import org.springframework.stereotype.Service;

@Service
public class ColorAliasService {

    private final ColorAliasRepository colorAliasRepository;

    public ColorAliasService(ColorAliasRepository colorAliasRepository) {
        this.colorAliasRepository = colorAliasRepository;
    }

    public void enlazarAliasExacto(Color color, String alias) {
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim();

        // Si es diferente al nombre normalizado y no existe ya en la BD, lo guardamos
        if (!aliasLimpio.equalsIgnoreCase(color.getNombreColor()) &&
                !colorAliasRepository.existsByValorBruto(aliasLimpio)) {

            ColorAlias colorAlias = new ColorAlias();
            colorAlias.setColor(color);
            colorAlias.setValorBruto(aliasLimpio);
            colorAliasRepository.save(colorAlias);
        }
    }
}