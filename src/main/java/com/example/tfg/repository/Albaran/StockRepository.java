package com.example.tfg.repository.Albaran;

import com.example.tfg.model.Albaran.Stock;
import com.example.tfg.model.Producto.ProductoVariante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {

    @Query("SELECT COALESCE(SUM(s.cantidad), 0) FROM Stock s")
    Integer sumarTotalUnidades();
    @Query("SELECT s FROM Stock s WHERE s.productoVariante = :variante")
    Stock findByProductoVariante(@Param("variante") ProductoVariante variante);

    @Query("SELECT s FROM Stock s " +
            "JOIN FETCH s.productoVariante pv " +
            "JOIN FETCH pv.producto p " +
            "JOIN FETCH p.categoria " +
            "JOIN FETCH p.subcategoria " +
            "JOIN FETCH p.modelo " +
            "JOIN FETCH pv.color " +
            "JOIN FETCH pv.talla")
    List<Stock> findAllConRelaciones();
/*
    @Query("SELECT s FROM Stock s " +
            "JOIN FETCH s.productoVariante pv " +
            "JOIN FETCH pv.producto p " +
            "JOIN FETCH p.categoria c " +
            "LEFT JOIN FETCH p.subcategoria sc " +
            "JOIN FETCH p.modelo m " +
            "JOIN FETCH pv.color col " +
            "JOIN FETCH pv.talla t " +
            "JOIN FETCH pv.genero g " +
            "WHERE (:termino IS NULL OR :termino = '' OR " +
            "      LOWER(m.nombreModelo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(c.nombreCategoria) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(sc.nombreSubcategoria) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(col.nombreColor) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "      LOWER(t.nombreTalla) LIKE LOWER(CONCAT('%', :termino, '%'))) " +
            "AND (:categoria IS NULL OR LOWER(c.nombreCategoria) = LOWER(:categoria)) " +
            "AND (:subcategoria IS NULL OR LOWER(sc.nombreSubcategoria) = LOWER(:subcategoria)) " +
            "AND (:modelo IS NULL OR LOWER(m.nombreModelo) = LOWER(:modelo)) " +
            "AND (:color IS NULL OR LOWER(col.nombreColor) = LOWER(:color)) " +
            "AND (:talla IS NULL OR LOWER(t.nombreTalla) = LOWER(:talla))")
    List<Stock> findAllFiltrado(
            @Param("termino") String termino,
            @Param("categoria") String categoria,
            @Param("subcategoria") String subcategoria,
            @Param("modelo") String modelo,
            @Param("color") String color,
            @Param("talla") String talla
    );*/

    @Query("SELECT s FROM Stock s " +
            "JOIN FETCH s.productoVariante pv " +
            "JOIN FETCH pv.producto p " +
            "JOIN FETCH p.categoria c " +
            "LEFT JOIN FETCH p.subcategoria sc " +
            "JOIN FETCH p.modelo m " +
            "JOIN FETCH pv.color col " +
            "JOIN FETCH pv.talla t " +
            "JOIN FETCH pv.genero g " +
            "WHERE (:categoria IS NULL OR LOWER(c.nombreCategoria) = LOWER(:categoria)) " +
            "AND (:subcategoria IS NULL OR LOWER(sc.nombreSubcategoria) = LOWER(:subcategoria)) " +
            "AND (:modelo IS NULL OR LOWER(m.nombreModelo) = LOWER(:modelo)) " +
            "AND (:color IS NULL OR LOWER(col.nombreColor) = LOWER(:color)) " +
            "AND (:talla IS NULL OR LOWER(t.nombreTalla) = LOWER(:talla))")
    List<Stock> findAllFiltrado(
            @Param("categoria") String categoria,
            @Param("subcategoria") String subcategoria,
            @Param("modelo") String modelo,
            @Param("color") String color,
            @Param("talla") String talla,
            @Param("genero") String genero
    );

    @Query("SELECT DISTINCT p.categoria.nombreCategoria FROM Stock s JOIN s.productoVariante pv JOIN pv.producto p ORDER BY p.categoria.nombreCategoria")
    List<String> findAllCategorias();

    @Query("SELECT DISTINCT p.subcategoria.nombreSubcategoria FROM Stock s JOIN s.productoVariante pv JOIN pv.producto p WHERE p.subcategoria IS NOT NULL ORDER BY p.subcategoria.nombreSubcategoria")
    List<String> findAllSubcategorias();

    @Query("SELECT DISTINCT p.modelo.nombreModelo FROM Stock s JOIN s.productoVariante pv JOIN pv.producto p ORDER BY p.modelo.nombreModelo")
    List<String> findAllModelos();

    @Query("SELECT DISTINCT pv.color.nombreColor FROM Stock s JOIN s.productoVariante pv ORDER BY pv.color.nombreColor")
    List<String> findAllColores();

    @Query("SELECT DISTINCT pv.talla.nombreTalla FROM Stock s JOIN s.productoVariante pv ORDER BY pv.talla.nombreTalla")
    List<String> findAllTallas();


}