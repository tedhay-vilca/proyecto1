package com.avance1DWI.clinica_backend.repository;

import com.avance1DWI.clinica_backend.dto.ImagenGaleriaReferencia;
import com.avance1DWI.clinica_backend.entity.ProductoGaleriaImagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoGaleriaImagenRepository extends JpaRepository<ProductoGaleriaImagen, Long> {
    @Query("""
            SELECT new com.avance1DWI.clinica_backend.dto.ImagenGaleriaReferencia(imagen.id, imagen.producto.id)
            FROM ProductoGaleriaImagen imagen
            WHERE imagen.producto.id IN :productoIds
            ORDER BY imagen.id
            """)
    List<ImagenGaleriaReferencia> findReferenciasByProductoIds(@Param("productoIds") List<Long> productoIds);

    long countByProducto_Id(Long productoId);

    List<ProductoGaleriaImagen> findByProducto_IdOrderById(Long productoId);

    Optional<ProductoGaleriaImagen> findByIdAndProducto_Id(Long id, Long productoId);

    void deleteByProducto_Id(Long productoId);
}
