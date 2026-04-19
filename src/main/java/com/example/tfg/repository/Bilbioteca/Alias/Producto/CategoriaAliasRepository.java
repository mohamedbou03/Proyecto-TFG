package com.example.tfg.repository.Bilbioteca.Alias.Producto;

import com.example.tfg.model.Bilbioteca.Alias.Atributos.CategoriaAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaAliasRepository extends JpaRepository<CategoriaAlias, Integer> {

    CategoriaAlias findByValorBruto(String alias);

    boolean existsByValorBruto(String aliasLimpio);
}
