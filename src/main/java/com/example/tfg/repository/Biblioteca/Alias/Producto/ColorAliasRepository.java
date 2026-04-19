package com.example.tfg.repository.Biblioteca.Alias.Producto;

import com.example.tfg.model.Biblioteca.Alias.Atributos.ColorAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ColorAliasRepository extends JpaRepository<ColorAlias, Integer> {


    ColorAlias findByValorBruto(String valorBruto);

    ColorAlias findByValorBrutoIgnoreCase(String valor);

    boolean existsByValorBruto(String aliasLimpio);
}
