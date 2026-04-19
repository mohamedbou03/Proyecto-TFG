package com.example.tfg.repository.Biblioteca.Alias.Albaran;

import com.example.tfg.model.Biblioteca.Alias.Albaran.ProveedorAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProveedorAliasRepository extends JpaRepository<ProveedorAlias,Integer> {

    ProveedorAlias findByValorBrutoIgnoreCase(String valorOCR);
}
