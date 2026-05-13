package com.example.tfg.repository.Producto;

import com.example.tfg.model.Biblioteca.Atributos.producto.Categoria;
import com.example.tfg.model.Biblioteca.Atributos.producto.Genero;
import com.example.tfg.model.Biblioteca.Atributos.producto.Modelo;
import com.example.tfg.model.Biblioteca.Atributos.producto.Subcategoria;
import com.example.tfg.model.Producto.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer>, JpaSpecificationExecutor<Producto> {

    Optional<Producto> findProductoById(Integer id);

    // Buscar por nombre exacto de categoría
    List<Producto> findByCategoria_NombreCategoria(String categoria);

    // Buscar productos que contengan en la categoría (ignore case)
    List<Producto> findByCategoria_NombreCategoriaContainingIgnoreCase(String nombre);

    // Buscar productos por nombre de modelo (ignore case y parcial)
    @Query("SELECT p FROM Producto p WHERE LOWER(p.modelo.nombreModelo) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Producto> findByModeloContainingIgnoreCase(@Param("nombre") String nombre);

    // Buscar producto por combinación única de relaciones (ahora devuelve Lista)
    @Query("SELECT p FROM Producto p WHERE LOWER(p.modelo.nombreModelo) = LOWER(:modelo) AND LOWER(p.categoria.nombreCategoria) = LOWER(:categoria) AND LOWER(p.subcategoria.nombreSubcategoria) = LOWER(:subcategoria) AND LOWER(p.genero.nombreGenero) = LOWER(:genero)")
    List<Producto> findByModeloYCategoriaYSubcategoriaYGenero(
            @Param("modelo") String modelo,
            @Param("categoria") String categoria,
            @Param("subcategoria") String subcategoria,
            @Param("genero") String genero
    );

    // Variante sin género, solo modelo + categoría + subcategoria
    @Query("SELECT p FROM Producto p WHERE p.modelo.nombreModelo = :modelo AND p.categoria.nombreCategoria = :categoria AND p.subcategoria.nombreSubcategoria = :subcategoria")
    Optional<Producto> findByModeloYCategoriaYSubcategoria(
            @Param("modelo") String modelo,
            @Param("categoria") String categoria,
            @Param("subcategoria") String subcategoria
    );

    // Buscar por objeto completo de relaciones
    Optional<Producto> findByModeloAndCategoriaAndSubcategoriaAndGenero(Modelo modelo, Categoria categoria, Subcategoria subcategoria, Genero genero);

    // Obtener todos los productos con sus relaciones de atributos (Eager loading manual)
    @Query("SELECT DISTINCT p FROM Producto p " +
            "LEFT JOIN FETCH p.modelo " +
            "LEFT JOIN FETCH p.categoria " +
            "LEFT JOIN FETCH p.genero " +
            "LEFT JOIN FETCH p.subcategoria ")
    List<Producto> findAllConDetalles();

    // Obtener un producto específico con todos sus atributos
    @Query("SELECT p FROM Producto p " +
            "LEFT JOIN FETCH p.modelo " +
            "LEFT JOIN FETCH p.categoria " +
            "LEFT JOIN FETCH p.genero " +
            "LEFT JOIN FETCH p.subcategoria " +
            "WHERE p.id = :id")
    Producto findByIdConDetalles(@Param("id") Integer id);

    @Query("SELECT p FROM Producto p " +
            "JOIN FETCH p.modelo " +
            "JOIN FETCH p.categoria " +
            "WHERE p.id = :id")
    Optional<Producto> findByIdConRelaciones(@Param("id") Integer id);

    @Query("SELECT COUNT(v) FROM ProductoVariante v WHERE v.producto.id = :productoId")
    Integer countVariantesByProductoId(@Param("productoId") Integer productoId);

    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.modelo WHERE p.id = :id")
    Producto findByIdConModelo(@Param("id") Integer id);

    // ✅ BÚSQUEDA FILTRADA AVANZADA
    @Query("SELECT DISTINCT p FROM Producto p " +
            "LEFT JOIN FETCH p.modelo m " +
            "LEFT JOIN FETCH p.categoria c " +
            "LEFT JOIN FETCH p.subcategoria s " +
            "LEFT JOIN FETCH p.genero g " +
            "WHERE (:categoria IS NULL OR LOWER(c.nombreCategoria) = LOWER(:categoria)) " +
            "AND (:subcategoria IS NULL OR LOWER(s.nombreSubcategoria) = LOWER(:subcategoria)) " +
            "AND (:modelo IS NULL OR LOWER(m.nombreModelo) = LOWER(:modelo)) " +
            "AND (:genero IS NULL OR LOWER(g.nombreGenero) = LOWER(:genero)) " +
            "AND (:termino IS NULL OR :termino = '' OR " +
            "      LOWER(m.nombreModelo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(c.nombreCategoria) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(s.nombreSubcategoria) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(g.nombreGenero) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Producto> buscarConFiltros(
            @Param("categoria") String categoria,
            @Param("subcategoria") String subcategoria,
            @Param("modelo") String modelo,
            @Param("genero") String genero,
            @Param("termino") String termino
    );

    long countByActivoTrue();

    @Query("SELECT DISTINCT p FROM Producto p " +
            "LEFT JOIN FETCH p.modelo m " +
            "LEFT JOIN FETCH p.categoria c " +
            "LEFT JOIN FETCH p.subcategoria s " +
            "LEFT JOIN FETCH p.genero g " +
            "WHERE (:categoria IS NULL OR LOWER(c.nombreCategoria) = LOWER(:categoria)) " +
            "AND (:subcategoria IS NULL OR LOWER(s.nombreSubcategoria) = LOWER(:subcategoria)) " +
            "AND (:modelo IS NULL OR LOWER(m.nombreModelo) = LOWER(:modelo)) " +
            "AND (:genero IS NULL OR LOWER(g.nombreGenero) = LOWER(:genero))")
    List<Producto> buscarPorFiltrosExactos(@Param("categoria") String categoria,
                                           @Param("subcategoria") String subcategoria,
                                           @Param("modelo") String modelo,
                                           @Param("genero") String genero);

    List<Producto> findByCategoria(Categoria exactoBruto);

    List<Producto> findByModelo(Modelo exactoBruto);
}