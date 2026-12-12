package com.avance1DWI.clinica_backend.repository;

import com.avance1DWI.clinica_backend.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findAllByOrderByIdDesc();

    boolean existsByCodigoBase(Integer codigoBase);
}
