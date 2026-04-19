package com.example.tfg.repository.Bilbioteca.Alias.Producto;

import com.example.tfg.model.Bilbioteca.Alias.Atributos.GeneroAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GeneroAliasRepository extends JpaRepository<GeneroAlias, Integer> {

}
