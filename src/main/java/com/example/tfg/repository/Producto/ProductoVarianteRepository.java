package com.example.tfg.repository.Producto;

import com.example.tfg.dto.ProductoVarianteDTO;
import com.example.tfg.model.Biblioteca.Atributos.producto.Color;
import com.example.tfg.model.Biblioteca.Atributos.producto.Genero;
import com.example.tfg.model.Biblioteca.Atributos.producto.Talla;
import com.example.tfg.model.Producto.Producto;
import com.example.tfg.model.Producto.ProductoVariante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoVarianteRepository extends JpaRepository<ProductoVariante, Integer> {

    // Buscar variante por atributos completos
    @Query("""
                SELECT pv FROM ProductoVariante pv
                JOIN pv.producto p
                JOIN p.categoria c
                JOIN p.subcategoria sc
                JOIN p.modelo m
                JOIN p.genero g
                JOIN pv.color col
                WHERE c.nombreCategoria = :categoria
                  AND sc.nombreSubcategoria = :subcategoria
                  AND m.nombreModelo = :modelo
                  AND UPPER(TRIM(pv.talla)) = UPPER(TRIM(:talla))
                  AND g.nombreGenero = :genero
                  AND col.nombreColor = :color
            """)
    List<ProductoVariante> buscarPorAtributosCompletosJPQL(
            @Param("categoria") String categoria,
            @Param("subcategoria") String subcategoria,
            @Param("modelo") String modelo,
            @Param("talla") String talla,
            @Param("genero") String genero,
            @Param("color") String color
    );

    // Variantes de un producto
    @Query("SELECT pv FROM ProductoVariante pv WHERE pv.producto.id = :idProducto ORDER BY pv.id")
    List<ProductoVariante> findByProductoId(@Param("idProducto") Integer idProducto);

    // Última variante
    @Query("SELECT pv FROM ProductoVariante pv WHERE pv.producto.id = :idProducto ORDER BY pv.id DESC")
    Optional<ProductoVariante> findTopByProductoIdOrderByIdDesc(@Param("idProducto") Integer idProducto);

    // Validación duplicados creación
    @Query("SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END " +
            "FROM ProductoVariante v " +
            "WHERE v.producto.id = :idProducto " +
            "AND v.color = :color " +
            "AND v.talla = :talla")
    boolean existeVarianteMismaTallaColor(
            @Param("idProducto") Integer idProducto,
            @Param("color") Color color,
            @Param("talla") Talla talla
    );

    // Validación duplicados edición
    @Query("SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END " +
            "FROM ProductoVariante v " +
            "WHERE v.producto.id = :idProducto " +
            "AND v.color = :color " +
            "AND v.talla = :talla " +
            "AND v.id <> :idVarianteActual")
    boolean existeOtraVarianteMismaTallaColor(
            @Param("idProducto") Integer idProducto,
            @Param("color") Color color,
            @Param("talla") Talla talla,
            @Param("idVarianteActual") Integer idVarianteActual
    );

    // Validación edición incluyendo género
    @Query("SELECT CASE WHEN COUNT(pv) > 0 THEN true ELSE false END " +
            "FROM ProductoVariante pv " +
            "WHERE pv.producto.id = :idProducto " +
            "AND pv.id <> :idVariante " +
            "AND pv.color = :color " +
            "AND pv.genero.id = :idGenero " +
            "AND pv.talla.id = :idTalla")
    boolean existeOtraVarianteMismaTallaColorGenero(
            @Param("idProducto") Integer idProducto,
            @Param("idVariante") Integer idVariante,
            @Param("color") Color color,
            @Param("idGenero") Integer idGenero,
            @Param("idTalla") Integer idTalla
    );

    // Buscar por color
    @Query("SELECT pv FROM ProductoVariante pv WHERE pv.color.id = :idColor")
    List<ProductoVariante> findByColorId(@Param("idColor") Integer idColor);

    // Buscar por ID
    ProductoVariante findProductoVarianteById(Integer idVariante);

    // Buscar con combinaciones de entidades
    ProductoVariante findByProductoAndColorAndTalla(Producto producto, Color color, Talla talla);

    ProductoVariante findByProductoAndColorAndTallaAndGenero(Producto producto, Color color, Talla talla, Genero genero);


    // DTO para listar variantes
    // DTO para listar variantes con STOCK INCLUIDO
    @Query("SELECT new com.example.tfg.dto.ProductoVarianteDTO(" +
            "v.id, t.nombreTalla, v.precio, c.nombreColor, s.id, s.cantidad, s.stockCritico,v.activo,v.genero.nombreGenero) " +
            "FROM ProductoVariante v " +
            "JOIN v.talla t " +
            "JOIN v.color c " +
            "LEFT JOIN v.stock s " + // Hacemos join con la relación de stock
            "WHERE v.producto.id = :idProducto " +
            "ORDER BY v.id")
    List<ProductoVarianteDTO> findVariantesDtoByProductoId(@Param("idProducto") Integer idProducto);

    // Traer variante con todas las relaciones para evitar LazyInitializationException
    @Query("""
                SELECT v FROM ProductoVariante v
                JOIN FETCH v.producto p
                LEFT JOIN FETCH p.categoria
                LEFT JOIN FETCH p.subcategoria
                LEFT JOIN FETCH p.modelo
                LEFT JOIN FETCH p.genero
                LEFT JOIN FETCH v.color
                LEFT JOIN FETCH v.talla
                LEFT JOIN FETCH v.genero
                WHERE v.id = :id
            """)
    Optional<ProductoVariante> findByIdConRelaciones(@Param("id") Integer id);

    @Query("SELECT pv FROM ProductoVariante pv " +
            "JOIN FETCH pv.producto p " +
            "JOIN FETCH p.modelo " +
            "JOIN FETCH p.categoria " +
            "JOIN FETCH pv.color " +
            "JOIN FETCH pv.talla " +
            "JOIN FETCH pv.genero")
    List<ProductoVariante> findAllConRelaciones();

    long countByActivoTrue();

    List<ProductoVariante> findByColor(Color exactoBruto);

    List<ProductoVariante> findByTalla(Talla exactoBruto);
}
