package com.example.tfg.repository.Biblioteca.Alias.Producto;

import com.example.tfg.model.Biblioteca.Alias.Atributos.GeneroAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GeneroAliasRepository extends JpaRepository<GeneroAlias, Integer> {

}
