package com.example.tfg.repository.Albaran;

import com.example.tfg.model.Albaran.AlbaranLinea;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlbaranLineaRepository extends JpaRepository<AlbaranLinea, Long> {

    // Todas las líneas de un albarán
    List<AlbaranLinea> findByAlbaranId(Integer albaranBrutoId);
}
