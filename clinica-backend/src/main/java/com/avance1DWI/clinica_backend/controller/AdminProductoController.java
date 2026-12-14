package com.avance1DWI.clinica_backend.controller;

import com.avance1DWI.clinica_backend.dto.DetallesProducto;
import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import com.avance1DWI.clinica_backend.service.GitHubImageStorageException;
import com.avance1DWI.clinica_backend.service.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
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
            @RequestParam(required = false) String badge,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String calce,
            @RequestParam(required = false) String cuidados,
            @RequestParam(required = false) String colores,
            @RequestParam(required = false) String ocasiones,
            @RequestParam(required = false) String guiaTallas,
            @RequestParam(required = false) String opiniones,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen,
            @RequestParam(value = "imagenes", required = false) List<MultipartFile> imagenes
    ) {
        try {
            ProductoResponse producto = productoService.crearProducto(
                    nombre, categoria, precio, descripcion, tallas, badge,
                    detalles(material, calce, cuidados, colores, ocasiones, guiaTallas, opiniones),
                    imagen, imagenes
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(producto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("No se pudo guardar la imagen.");
        } catch (GitHubImageStorageException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(e.getMessage());
        }
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<?> actualizarProducto(
            @PathVariable Long id,
            @RequestParam String nombre,
            @RequestParam String categoria,
            @RequestParam BigDecimal precio,
            @RequestParam String descripcion,
            @RequestParam String tallas,
            @RequestParam(required = false) String badge,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String calce,
            @RequestParam(required = false) String cuidados,
            @RequestParam(required = false) String colores,
            @RequestParam(required = false) String ocasiones,
            @RequestParam(required = false) String guiaTallas,
            @RequestParam(required = false) String opiniones,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen,
            @RequestParam(value = "imagenes", required = false) List<MultipartFile> imagenes
    ) {
        try {
            ProductoResponse producto = productoService.actualizarProducto(
                    id, nombre, categoria, precio, descripcion, tallas, badge,
                    detalles(material, calce, cuidados, colores, ocasiones, guiaTallas, opiniones),
                    imagen, imagenes
            );
            return ResponseEntity.ok(producto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("No se pudo guardar la imagen.");
        } catch (GitHubImageStorageException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        try {
            productoService.eliminarProducto(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (GitHubImageStorageException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/imagenes/orden")
    public ResponseEntity<?> ordenarImagenes(
            @PathVariable Long id,
            @RequestBody List<String> orden
    ) {
        try {
            ProductoResponse producto = productoService.ordenarImagenes(id, orden);
            return ResponseEntity.ok(producto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (GitHubImageStorageException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(e.getMessage());
        }
    }

    @PostMapping("/migrar-imagenes-github")
    public ResponseEntity<?> migrarImagenesExistentesAGitHub() {
        try {
            return ResponseEntity.ok(Map.of("imagenesMigradas", productoService.migrarImagenesExistentesAGitHub()));
        } catch (GitHubImageStorageException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(e.getMessage());
        }
    }

    private DetallesProducto detalles(
            String material,
            String calce,
            String cuidados,
            String colores,
            String ocasiones,
            String guiaTallas,
            String opiniones
    ) {
        return new DetallesProducto(material, calce, cuidados, colores, ocasiones, guiaTallas, opiniones);
    }
}
