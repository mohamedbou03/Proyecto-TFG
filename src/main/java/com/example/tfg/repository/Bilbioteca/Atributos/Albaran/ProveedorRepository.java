package com.example.tfg.repository.Bilbioteca.Atributos.Albaran;


import com.example.tfg.dto.Bilbioteca.Albaran.ProveedorDTO;
import com.example.tfg.model.Bilbioteca.Atributos.albaran.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor,Integer> {

    Proveedor findByNombreProveedorIgnoreCase(String valorOCR);
}
