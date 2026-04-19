package com.example.tfg.service.Bilbioteca.Normalizacion.alias;

import com.example.tfg.model.Bilbioteca.Alias.Atributos.ModeloAlias;
import com.example.tfg.model.Bilbioteca.Atributos.producto.Modelo;
import com.example.tfg.repository.Bilbioteca.Alias.Producto.ModeloAliasRepository;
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