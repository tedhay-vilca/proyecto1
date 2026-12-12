package com.avance1DWI.clinica_backend.service;

import com.avance1DWI.clinica_backend.entity.Producto;
import com.avance1DWI.clinica_backend.entity.ProductoGaleriaImagen;
import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import com.avance1DWI.clinica_backend.repository.ProductoGaleriaImagenRepository;
import com.avance1DWI.clinica_backend.repository.ProductoImagenRepository;
import com.avance1DWI.clinica_backend.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductoServiceTest {

    private ProductoRepository productoRepository;
    private ProductoImagenRepository imagenRepository;
    private ProductoGaleriaImagenRepository galeriaImagenRepository;
    private ProductoService productoService;

    @BeforeEach
    void setUp() {
        productoRepository = mock(ProductoRepository.class);
        imagenRepository = mock(ProductoImagenRepository.class);
        galeriaImagenRepository = mock(ProductoGaleriaImagenRepository.class);
        productoService = new ProductoService(productoRepository, imagenRepository, galeriaImagenRepository);

        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
            Producto producto = invocation.getArgument(0);
            ReflectionTestUtils.setField(producto, "id", 1L);
            return producto;
        });
        when(galeriaImagenRepository.findReferenciasByProductoIds(List.of(1L))).thenReturn(List.of());
    }

    @Test
    void crearProductoGuardaUnaFotoPrincipalYLasOtrasEnLaGaleria() throws Exception {
        List<MultipartFile> imagenes = List.of(
                imagen("frente.png"),
                imagen("espalda.png"),
                imagen("detalle.png")
        );

        productoService.crearProducto(
                "Blusa", "blusas", new BigDecimal("59.90"), "Blusa de maternidad",
                "S, M, L", "", null, imagenes
        );

        verify(imagenRepository).save(any());
        verify(galeriaImagenRepository, times(2)).save(any(ProductoGaleriaImagen.class));
    }

    @Test
    void crearProductoRechazaMasDeCincoImagenes() {
        List<MultipartFile> imagenes = List.of(
                imagen("1.png"),
                imagen("2.png"),
                imagen("3.png"),
                imagen("4.png"),
                imagen("5.png"),
                imagen("6.png")
        );

        assertThrows(IllegalArgumentException.class, () -> productoService.crearProducto(
                "Blusa", "blusas", new BigDecimal("59.90"), "Blusa de maternidad",
                "S, M, L", "", null, imagenes
        ));
        verifyNoInteractions(productoRepository, imagenRepository, galeriaImagenRepository);
    }

    @Test
    void ordenarImagenesGuardaLaPrimeraComoFotoPrincipal() {
        Producto producto = productoExistente();
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        List<String> nuevoOrden = List.of(
                "https://ejemplo.test/segunda.png",
                "https://ejemplo.test/primera.png"
        );
        ProductoResponse respuesta = productoService.ordenarImagenes(1L, nuevoOrden);

        assertEquals(nuevoOrden, respuesta.imagenes());
        assertEquals(nuevoOrden.get(0), respuesta.imagenUrl());
        verify(productoRepository).save(producto);
    }

    @Test
    void ordenarImagenesRechazaFotosQueNoPertenecenAlProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoExistente()));

        assertThrows(IllegalArgumentException.class, () ->
                productoService.ordenarImagenes(1L, List.of("https://ejemplo.test/no-existe.png"))
        );

        verify(productoRepository, never()).save(any(Producto.class));
    }

    private Producto productoExistente() {
        Producto producto = new Producto(
                "Jean", "jeans", new BigDecimal("85.00"), "Descripción", "S, M, L"
        );
        ReflectionTestUtils.setField(producto, "id", 1L);
        producto.setImagenUrl("https://ejemplo.test/primera.png");
        producto.setImagenesUrls("https://ejemplo.test/primera.png\nhttps://ejemplo.test/segunda.png");
        return producto;
    }

    private MockMultipartFile imagen(String nombre) {
        return new MockMultipartFile("imagenes", nombre, "image/png", new byte[]{1, 2, 3});
    }
}
