package com.example.tfg.service.Biblioteca.Normalizacion.alias;

import com.example.tfg.model.Biblioteca.Alias.Albaran.ProveedorAlias;
import com.example.tfg.model.Biblioteca.Atributos.albaran.Proveedor;
import com.example.tfg.repository.Biblioteca.Alias.Albaran.ProveedorAliasRepository;
import org.springframework.stereotype.Service;

@Service
public class ProveedorAliasService {

    private final ProveedorAliasRepository proveedorAliasRepository;

    public ProveedorAliasService(ProveedorAliasRepository proveedorAliasRepository) {
        this.proveedorAliasRepository = proveedorAliasRepository;
    }

    /**
     * Enlaza un alias exacto a un proveedor.
     * Si ya existía un alias con ese mismo texto, se actualiza al nuevo proveedor.
     */
    public void enlazarAliasExacto(Proveedor proveedor, String alias) {
        if (alias == null || alias.isBlank()) return;
        String aliasLimpio = alias.trim().toUpperCase();

        // Si el alias ya es igual al nombre normalizado, no se guarda
        if (aliasLimpio.equalsIgnoreCase(proveedor.getNombreProveedor())) return;

        // Buscar alias existente con el mismo texto
        ProveedorAlias existente = proveedorAliasRepository.findByValorBrutoIgnoreCase(aliasLimpio);
        if (existente != null) {
            // Actualizar el proveedor al que apunta este alias
            existente.setProveedor(proveedor);
            proveedorAliasRepository.save(existente);
        } else {
            // No existe, crear nuevo alias
            ProveedorAlias nuevo = new ProveedorAlias();
            nuevo.setProveedor(proveedor);
            nuevo.setValorBruto(aliasLimpio);
            proveedorAliasRepository.save(nuevo);
        }
    }
}