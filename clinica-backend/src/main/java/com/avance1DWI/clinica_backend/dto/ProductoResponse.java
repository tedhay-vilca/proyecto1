package com.avance1DWI.clinica_backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductoResponse(
        Long id,
        String nombre,
        String categoria,
        BigDecimal precio,
        String descripcion,
        List<String> tallas,
        String imagenUrl
) {
}
