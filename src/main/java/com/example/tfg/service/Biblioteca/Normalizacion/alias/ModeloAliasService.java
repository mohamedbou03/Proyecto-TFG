package com.example.tfg.service.Biblioteca.Normalizacion.alias;

import com.example.tfg.model.Biblioteca.Alias.Atributos.ModeloAlias;
import com.example.tfg.model.Biblioteca.Atributos.producto.Modelo;
import com.example.tfg.repository.Biblioteca.Alias.Producto.ModeloAliasRepository;
import org.springframework.stereotype.Service;

@Service
public class ModeloAliasService {

    private final ModeloAliasRepository modeloAliasRepository;

    public ModeloAliasService(ModeloAliasRepository modeloAliasRepository) {
        this.modeloAliasRepository = modeloAliasRepository;
    }

    public void enlazarAliasExacto(Modelo modelo, String alias) {
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim().toUpperCase();

        // Si el alias es igual al nombre normalizado, no se guarda
        if (aliasLimpio.equalsIgnoreCase(modelo.getNombreModelo())) return;

        // Buscar alias existente con el mismo texto
        ModeloAlias existente = modeloAliasRepository.findByValorBrutoIgnoreCase(aliasLimpio);
        if (existente != null) {
            // Actualizar el modelo al que apunta este alias
            existente.setModelo(modelo);
            modeloAliasRepository.save(existente);
        } else {
            // No existe, crear nuevo alias
            ModeloAlias nuevo = new ModeloAlias();
            nuevo.setModelo(modelo);
            nuevo.setValorBruto(aliasLimpio);
            modeloAliasRepository.save(nuevo);
        }
    }
}