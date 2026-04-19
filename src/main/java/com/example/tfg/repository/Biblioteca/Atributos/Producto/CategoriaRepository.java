package com.example.tfg.repository.Biblioteca.Atributos.Producto;

import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    // ── Métodos existentes (sin tocar) ────────────────────────────────────────

    List<Categoria> findByNombreCategoriaContainingIgnoreCase(String valor);

    @Query("SELECT c FROM Categoria c ORDER BY c.nombreCategoria")
    List<Categoria> obtenerTodasCategorias();

    Categoria findByNombreCategoria(String nombre);

    List<Categoria> findTop5ByNombreCategoriaContainingIgnoreCaseOrderByNombreCategoriaAsc(String nombreCategoria);

    Categoria findByNombreCategoriaIgnoreCase(String valorNormalizado);

    // ── Nuevos métodos seguros para autocomplete (devuelven String, sin entidades) ──

    /**
     * Devuelve solo los nombres de todas las categorías ordenados.
     * Sin entidades → sin proxies Hibernate → sin LazyInitializationException.
     */
    @Query("SELECT c.nombreCategoria FROM Categoria c ORDER BY c.nombreCategoria")
    List<String> findAllNombres();

    /**
     * Devuelve solo los nombres que contienen el término de búsqueda (case-insensitive).
     */
    @Query("SELECT c.nombreCategoria FROM Categoria c " +
           "WHERE LOWER(c.nombreCategoria) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY c.nombreCategoria")
    List<String> findNombresByContaining(@Param("q") String q);
}
