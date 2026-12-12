package com.avance1DWI.clinica_backend.controller;

import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import com.avance1DWI.clinica_backend.service.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin/productos")
public class AdminProductoController {

    private final ProductoService productoService;

    public AdminProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> crearProducto(
            @RequestParam String nombre,
            @RequestParam String categoria,
            @RequestParam BigDecimal precio,
            @RequestParam String descripcion,
            @RequestParam String tallas,
            @RequestParam("imagen") MultipartFile imagen
    ) {
        try {
            ProductoResponse producto = productoService.crearProducto(
                    nombre, categoria, precio, descripcion, tallas, imagen
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(producto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("No se pudo guardar la imagen.");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        try {
            productoService.eliminarProducto(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
