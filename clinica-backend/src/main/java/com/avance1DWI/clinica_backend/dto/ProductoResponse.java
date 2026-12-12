package com.avance1DWI.clinica_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductoResponse(
        Long id,
        Integer codigoBase,
        String nombre,
        String categoria,
        BigDecimal precio,
        String descripcion,
        List<String> tallas,
        String badge,
        String imagenUrl,
        List<String> imagenes,
        LocalDateTime fechaActualizacion
) {
}
