package com.example.tfg.repository.Biblioteca.Atributos.Producto;

import com.example.tfg.model.Biblioteca.Atributos.producto.Color;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ColorRepository extends JpaRepository<Color, Integer> {

    // ── Métodos existentes (sin tocar) ────────────────────────────────────────

    @Query("SELECT c FROM Color c WHERE c.nombreColor = :nombre")
    Color findByNombreColor(String nombre);

    List<Color> findByNombreColorContainingIgnoreCase(String nombre_color);

    Color findByNombreColorIgnoreCase(String valor);

    List<Color> findTop5ByNombreColorContainingIgnoreCaseOrderByNombreColorAsc(String valor);

    // ── Nuevos métodos seguros para autocomplete (devuelven String, sin entidades) ──

    /**
     * Devuelve solo los nombres de todos los colores ordenados.
     */
    @Query("SELECT c.nombreColor FROM Color c ORDER BY c.nombreColor")
    List<String> findAllNombres();

    /**
     * Devuelve solo los nombres que contienen el término de búsqueda (case-insensitive).
     */
    @Query("SELECT c.nombreColor FROM Color c " +
           "WHERE LOWER(c.nombreColor) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY c.nombreColor")
    List<String> findNombresByContaining(@Param("q") String q);
}
