package com.example.tfg.repository.Bilbioteca.Atributos.Producto;

import com.example.tfg.model.Bilbioteca.Atributos.producto.Talla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TallaRepository extends JpaRepository<Talla, Long> {

    // ── Métodos existentes (sin tocar) ────────────────────────────────────────

    List<Talla> findByNombreTallaContainingIgnoreCase(String valor);

    Talla findByNombreTallaIgnoreCase(String valor);

    List<Talla> findTop5ByNombreTallaContainingIgnoreCaseOrderByNombreTallaAsc(String nombreTalla);

    Talla findByNombreTalla(String nombreTalla);

    // ── Nuevos métodos seguros para autocomplete (devuelven String, sin entidades) ──

    /**
     * Devuelve solo los nombres de todas las tallas ordenados.
     */
    @Query("SELECT t.nombreTalla FROM Talla t ORDER BY t.nombreTalla")
    List<String> findAllNombres();

    /**
     * Devuelve solo los nombres que contienen el término de búsqueda (case-insensitive).
     */
    @Query("SELECT t.nombreTalla FROM Talla t " +
           "WHERE LOWER(t.nombreTalla) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY t.nombreTalla")
    List<String> findNombresByContaining(@Param("q") String q);
}
