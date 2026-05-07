package com.example.tfg.service.Biblioteca.Normalizacion.alias;

import com.example.tfg.model.Biblioteca.Alias.Atributos.TallaAlias;
import com.example.tfg.model.Biblioteca.Atributos.producto.Talla;
import com.example.tfg.repository.Biblioteca.Alias.Producto.TallaAliasRepository;
import org.springframework.stereotype.Service;

@Service
public class TallaAliasService {

    private final TallaAliasRepository tallaAliasRepository;

    public TallaAliasService(TallaAliasRepository tallaAliasRepository) {
        this.tallaAliasRepository = tallaAliasRepository;
    }

    public void enlazarAliasExacto(Talla talla, String alias) {
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim().toUpperCase();

        // Si el alias es igual al nombre normalizado, no se guarda
        if (aliasLimpio.equalsIgnoreCase(talla.getNombreTalla())) return;

        // Buscar alias existente con el mismo texto
        TallaAlias existente = tallaAliasRepository.findByValorBrutoIgnoreCase(aliasLimpio);
        if (existente != null) {
            // Actualizar la talla a la que apunta este alias
            existente.setTalla(talla);
            tallaAliasRepository.save(existente);
        } else {
            // No existe, crear nuevo alias
            TallaAlias nuevo = new TallaAlias();
            nuevo.setTalla(talla);
            nuevo.setValorBruto(aliasLimpio);
            tallaAliasRepository.save(nuevo);
        }
    }
}