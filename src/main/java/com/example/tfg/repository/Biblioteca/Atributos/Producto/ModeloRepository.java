package com.example.tfg.repository.Biblioteca.Atributos.Producto;

import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Biblioteca.Atributos.producto.Color;
import com.example.tfg.model.Biblioteca.Atributos.producto.Modelo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ModeloRepository extends JpaRepository<Modelo, Long> {

    // ── Métodos existentes (sin tocar) ────────────────────────────────────────

    @Query("SELECT m FROM Modelo m WHERE m.nombreModelo = :nombre")
    Modelo findByNombreModelo(String nombre);

    Modelo findById(Integer id);

    Modelo findByNombreModeloIgnoreCase(String valor);

    List<Modelo> findTop5ByNombreModeloContainingIgnoreCaseOrderByNombreModeloAsc(String nombreModelo);

    List<Modelo> findByNombreModeloContainingIgnoreCase(String termino);

    // ── Nuevos métodos seguros para autocomplete (devuelven String, sin entidades) ──

    /**
     * Devuelve solo los nombres de todos los modelos ordenados.
     */
    @Query("SELECT m.nombreModelo FROM Modelo m ORDER BY m.nombreModelo")
    List<String> findAllNombres();

    /**
     * Devuelve solo los nombres que contienen el término de búsqueda (case-insensitive).
     */
    @Query("SELECT m.nombreModelo FROM Modelo m " +
           "WHERE LOWER(m.nombreModelo) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY m.nombreModelo")
    List<String> findNombresByContaining(@Param("q") String q);

    List<Modelo> findByCategoria(Categoria exactoBruto);
}
