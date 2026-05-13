package com.example.tfg.repository.Biblioteca.Atributos.Producto;

import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Biblioteca.Atributos.producto.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubcategoriaRepository extends JpaRepository<Subcategoria, Integer> {

    // ── Métodos existentes (sin tocar) ────────────────────────────────────────

    List<Subcategoria> findByNombreSubcategoriaContainingIgnoreCase(String valor);

    @Query("SELECT s FROM Subcategoria s ORDER BY s.nombreSubcategoria")
    List<Subcategoria> obtenerTodasSubcategorias();

    List<Subcategoria> findByCategoriaId(Integer idCategoria);

    Subcategoria findByNombreSubcategoria(String nombre);

    Subcategoria findByNombreSubcategoriaIgnoreCase(String nombre);

    List<Subcategoria> findTop5ByNombreSubcategoriaContainingIgnoreCaseOrderByNombreSubcategoriaAsc(String nombreSubcategoria);

    // ── Nuevos métodos seguros para autocomplete (devuelven String, sin entidades) ──

    /**
     * Devuelve solo los nombres de todas las subcategorías ordenados.
     */
    @Query("SELECT s.nombreSubcategoria FROM Subcategoria s ORDER BY s.nombreSubcategoria")
    List<String> findAllNombres();

    /**
     * Devuelve solo los nombres que contienen el término de búsqueda (case-insensitive).
     */
    @Query("SELECT s.nombreSubcategoria FROM Subcategoria s " +
           "WHERE LOWER(s.nombreSubcategoria) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY s.nombreSubcategoria")
    List<String> findNombresByContaining(@Param("q") String q);

    List<Subcategoria> findByCategoria(Categoria exactoBruto);
}
