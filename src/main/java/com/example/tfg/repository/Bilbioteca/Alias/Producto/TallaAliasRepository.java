package com.example.tfg.repository.Bilbioteca.Alias.Producto;

import com.example.tfg.model.Bilbioteca.Alias.Atributos.TallaAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TallaAliasRepository extends JpaRepository<TallaAlias,Integer> {
    TallaAlias findByValorBrutoIgnoreCase(String valor);

    boolean existsByValorBruto(String aliasLimpio);
}
