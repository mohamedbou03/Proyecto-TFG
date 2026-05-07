package com.example.tfg.repository.Biblioteca.Alias.Producto;

import com.example.tfg.model.Biblioteca.Alias.Atributos.CategoriaAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaAliasRepository extends JpaRepository<CategoriaAlias, Integer> {

    CategoriaAlias findByValorBruto(String alias);

    boolean existsByValorBruto(String aliasLimpio);

    CategoriaAlias findByValorBrutoIgnoreCase(String brutoNorm);
}
