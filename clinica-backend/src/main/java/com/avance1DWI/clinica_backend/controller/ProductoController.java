package com.avance1DWI.clinica_backend.controller;

import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import com.avance1DWI.clinica_backend.service.ProductoService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoResponse> listarProductos() {
        return productoService.listarProductos();
    }

    @GetMapping("/{id}/imagen")
    public ResponseEntity<byte[]> obtenerImagen(@PathVariable Long id) {
        try {
            ProductoService.ImagenProducto imagen = productoService.obtenerImagen(id);
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noCache())
                    .contentType(MediaType.parseMediaType(imagen.tipoContenido()))
                    .body(imagen.datos());
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/imagenes/{imagenId}")
    public ResponseEntity<byte[]> obtenerImagenGaleria(
            @PathVariable Long id,
            @PathVariable Long imagenId
    ) {
        try {
            ProductoService.ImagenProducto imagen = productoService.obtenerImagenGaleria(id, imagenId);
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noCache())
                    .contentType(MediaType.parseMediaType(imagen.tipoContenido()))
                    .body(imagen.datos());
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
