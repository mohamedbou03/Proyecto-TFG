package com.example.tfg.repository.Albaran;

import com.example.tfg.model.Albaran.Albaran;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlbaranRepository extends JpaRepository<Albaran, Integer> {

    // Buscar albaranes aún no procesados
    List<Albaran> findByProcesadoFalse();

    // Guardar albarán y devolver el objeto persistido con ID
    default Albaran guardar(Albaran albaran) {
        return save(albaran);
    }

    @Query("SELECT COUNT(a) > 0 FROM Albaran a WHERE a.proveedorBruto = :proveedor AND a.nAlbaranBruto = :numero")
    boolean existePorProveedorYNumero(@Param("proveedor") String proveedor, @Param("numero") String numero);

    Optional<Albaran> findBynAlbaranAndProveedor(String nAlbaran, String proveedor);


    // En AlbaranRepository.java
    @Query("SELECT a FROM Albaran a WHERE a.procesado = false " +
            "AND (:fechaDesde IS NULL OR a.fechaCreacion >= :fechaDesde) " +
            "AND (:fechaHasta IS NULL OR a.fechaCreacion <= :fechaHasta) " +
            "ORDER BY a.fechaCreacion DESC")
    List<Albaran> findPendientesConFechas(@Param("fechaDesde") Instant fechaDesde,
                                          @Param("fechaHasta") Instant fechaHasta);



    @Query("SELECT a FROM Albaran a WHERE a.procesado = false " +
            "AND (:fechaDesde IS NULL OR a.fechaCreacion >= :fechaDesde) " +
            "AND (:fechaHasta IS NULL OR a.fechaCreacion <= :fechaHasta) " +
            "AND (:nAlbaran IS NULL OR a.nAlbaranBruto LIKE %:nAlbaran%) " +
            "ORDER BY a.fechaCreacion DESC")
    List<Albaran> findPendientesConFechasYNumero(@Param("fechaDesde") Instant fechaDesde,
                                                 @Param("fechaHasta") Instant fechaHasta,
                                                 @Param("nAlbaran") String nAlbaran);
}
