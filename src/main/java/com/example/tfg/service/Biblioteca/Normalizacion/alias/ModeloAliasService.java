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
        String aliasLimpio = alias.trim();

        if (!aliasLimpio.equalsIgnoreCase(modelo.getNombreModelo()) &&
                !modeloAliasRepository.existsByValorBruto(aliasLimpio)) {

            ModeloAlias modeloAlias = new ModeloAlias();
            modeloAlias.setModelo(modelo);
            modeloAlias.setValorBruto(aliasLimpio);
            modeloAliasRepository.save(modeloAlias);
        }
    }
}