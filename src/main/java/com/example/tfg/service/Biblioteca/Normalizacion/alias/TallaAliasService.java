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
        String aliasLimpio = alias.trim();

        if (!aliasLimpio.equalsIgnoreCase(talla.getNombreTalla()) &&
                !tallaAliasRepository.existsByValorBruto(aliasLimpio)) {

            TallaAlias tallaAlias = new TallaAlias();
            tallaAlias.setTalla(talla);
            tallaAlias.setValorBruto(aliasLimpio);
            tallaAliasRepository.save(tallaAlias);
        }
    }
}