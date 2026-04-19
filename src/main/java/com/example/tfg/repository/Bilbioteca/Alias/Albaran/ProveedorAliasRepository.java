package com.example.tfg.repository.Bilbioteca.Alias.Albaran;

import com.example.tfg.model.Bilbioteca.Alias.Albaran.ProveedorAlias;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProveedorAliasRepository extends JpaRepository<ProveedorAlias,Integer> {

    ProveedorAlias findByValorBrutoIgnoreCase(String valorOCR);
}
