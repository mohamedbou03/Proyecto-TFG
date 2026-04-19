package com.example.tfg.repository.Biblioteca.Atributos.Producto;

import com.example.tfg.model.Biblioteca.Atributos.producto.Genero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GeneroRepository extends JpaRepository<Genero, Integer> {

    // ── Métodos existentes (sin tocar) ────────────────────────────────────────

    @Query("SELECT g FROM Genero g WHERE g.nombreGenero = :nombre")
    Optional<Genero> findByNombreGenero(String nombre);

    Genero findByNombreGeneroIgnoreCase(String nombre);

    List<Genero> findByNombreGeneroContainingIgnoreCase(String valor);

    @Query("SELECT g FROM Genero g ORDER BY g.nombreGenero")
    List<Genero> findAllOrdenado();

    List<Genero> findTop5ByNombreGeneroContainingIgnoreCaseOrderByNombreGeneroAsc(String nombreGenero);

    // ── Nuevos métodos seguros para autocomplete (devuelven String, sin entidades) ──

    /**
     * Devuelve solo los nombres de todos los géneros ordenados.
     */
    @Query("SELECT g.nombreGenero FROM Genero g ORDER BY g.nombreGenero")
    List<String> findAllNombres();

    /**
     * Devuelve solo los nombres que contienen el término de búsqueda (case-insensitive).
     */
    @Query("SELECT g.nombreGenero FROM Genero g " +
           "WHERE LOWER(g.nombreGenero) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY g.nombreGenero")
    List<String> findNombresByContaining(@Param("q") String q);
}
