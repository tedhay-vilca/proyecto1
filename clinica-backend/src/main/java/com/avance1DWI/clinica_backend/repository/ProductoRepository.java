package com.avance1DWI.clinica_backend.repository;

import com.avance1DWI.clinica_backend.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Query("""
            SELECT p FROM Producto p
            ORDER BY CASE WHEN p.fechaActualizacion IS NULL THEN 1 ELSE 0 END,
                     p.fechaActualizacion DESC,
                     p.id DESC
            """)
    List<Producto> findAllOrderByFechaActualizacionDesc();

    boolean existsByCodigoBase(Integer codigoBase);
}
