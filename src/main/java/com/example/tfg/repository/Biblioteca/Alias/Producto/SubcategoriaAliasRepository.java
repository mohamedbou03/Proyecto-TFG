package com.example.tfg.repository.Biblioteca.Alias.Producto;

import com.example.tfg.model.Biblioteca.Alias.Atributos.SubcategoriaAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubcategoriaAliasRepository extends JpaRepository<SubcategoriaAlias, Integer> {


    SubcategoriaAlias findByValorBrutoIgnoreCase(String valor);

    boolean existsByValorBruto(String aliasLimpio);
}
