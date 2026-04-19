package com.example.tfg.repository.Biblioteca.Atributos.Albaran;


import com.example.tfg.model.Biblioteca.Atributos.albaran.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor,Integer> {

    Proveedor findByNombreProveedorIgnoreCase(String valorOCR);
}
