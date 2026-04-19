package com.example.tfg.repository.Biblioteca.Alias.Producto;

import com.example.tfg.model.Biblioteca.Alias.Atributos.ModeloAlias;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModeloAliasRepository extends JpaRepository<ModeloAlias, Integer> {
    ModeloAlias findByValorBrutoIgnoreCase(String valor);

    boolean existsByValorBruto(String aliasLimpio);
}
