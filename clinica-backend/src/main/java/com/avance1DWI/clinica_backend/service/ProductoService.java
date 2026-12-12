package com.avance1DWI.clinica_backend.service;

import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import com.avance1DWI.clinica_backend.entity.Producto;
import com.avance1DWI.clinica_backend.entity.ProductoImagen;
import com.avance1DWI.clinica_backend.repository.ProductoImagenRepository;
import com.avance1DWI.clinica_backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class ProductoService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final Set<String> CATEGORIAS = Set.of("jeans", "polos", "blusas", "vestidos", "overoles");
    private static final Set<String> TALLAS_VALIDAS = Set.of("XS", "S", "M", "L", "XL", "XXL");
    private static final Set<String> TIPOS_IMAGEN = Set.of("image/jpeg", "image/png", "image/webp");

    private final ProductoRepository productoRepository;
    private final ProductoImagenRepository imagenRepository;

    public ProductoService(ProductoRepository productoRepository, ProductoImagenRepository imagenRepository) {
        this.productoRepository = productoRepository;
        this.imagenRepository = imagenRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProductos() {
        return productoRepository.findAllByOrderByIdDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductoResponse crearProducto(
            String nombre,
            String categoria,
            BigDecimal precio,
            String descripcion,
            String tallas,
            MultipartFile imagen
    ) throws IOException {
        String nombreLimpio = validarTexto(nombre, "El nombre", 120);
        String descripcionLimpia = validarTexto(descripcion, "La descripción", 1000);
        String categoriaLimpia = categoria == null ? "" : categoria.trim().toLowerCase(Locale.ROOT);

        if (!CATEGORIAS.contains(categoriaLimpia)) {
            throw new IllegalArgumentException("Elige una categoría válida.");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }

        List<String> tallasLimpias = validarTallas(tallas);
        validarImagen(imagen);
        byte[] datosImagen = imagen.getBytes();
        String tipoImagen = imagen.getContentType().toLowerCase(Locale.ROOT);

        Producto producto = productoRepository.save(new Producto(
                nombreLimpio,
                categoriaLimpia,
                precio,
                descripcionLimpia,
                String.join(",", tallasLimpias)
        ));
        imagenRepository.save(new ProductoImagen(producto, datosImagen, tipoImagen));

        return toResponse(producto);
    }

    @Transactional
    public void eliminarProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el producto."));
        imagenRepository.deleteById(id);
        productoRepository.delete(producto);
    }

    @Transactional(readOnly = true)
    public ImagenProducto obtenerImagen(Long id) {
        ProductoImagen imagen = imagenRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró la imagen."));
        return new ImagenProducto(imagen.getDatos(), imagen.getTipoContenido());
    }

    private ProductoResponse toResponse(Producto producto) {
        List<String> tallas = Arrays.stream(producto.getTallas().split(","))
                .map(String::trim)
                .filter(talla -> !talla.isEmpty())
                .toList();
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getCategoria(),
                producto.getPrecio(),
                producto.getDescripcion(),
                tallas,
                "/api/productos/" + producto.getId() + "/imagen"
        );
    }

    private String validarTexto(String valor, String nombreCampo, int maxLength) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty() || limpio.length() > maxLength) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio y no debe superar " + maxLength + " caracteres.");
        }
        return limpio;
    }

    private List<String> validarTallas(String tallas) {
        List<String> seleccionadas = tallas == null ? List.of() : Arrays.stream(tallas.split(","))
                .map(talla -> talla.trim().toUpperCase(Locale.ROOT))
                .filter(talla -> !talla.isEmpty())
                .distinct()
                .toList();

        if (seleccionadas.isEmpty() || seleccionadas.stream().anyMatch(talla -> !TALLAS_VALIDAS.contains(talla))) {
            throw new IllegalArgumentException("Indica tallas válidas separadas por coma: XS, S, M, L, XL o XXL.");
        }
        return seleccionadas;
    }

    private void validarImagen(MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("Selecciona una imagen para el producto.");
        }
        if (imagen.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("La imagen no debe superar los 5 MB.");
        }
        String tipo = imagen.getContentType();
        if (tipo == null || !TIPOS_IMAGEN.contains(tipo.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Usa una imagen JPG, PNG o WebP.");
        }
    }

    public record ImagenProducto(byte[] datos, String tipoContenido) {
    }
}
