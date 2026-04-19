package com.example.tfg.repository.Bilbioteca.Alias.Producto;

import com.example.tfg.model.Bilbioteca.Alias.Atributos.ColorAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ColorAliasRepository extends JpaRepository<ColorAlias, Integer> {


    ColorAlias findByValorBruto(String valorBruto);

    ColorAlias findByValorBrutoIgnoreCase(String valor);

    boolean existsByValorBruto(String aliasLimpio);
}
