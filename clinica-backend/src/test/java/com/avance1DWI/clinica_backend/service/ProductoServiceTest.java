package com.avance1DWI.clinica_backend.service;

import com.avance1DWI.clinica_backend.dto.DetallesProducto;
import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import com.avance1DWI.clinica_backend.entity.Producto;
import com.avance1DWI.clinica_backend.entity.ProductoGaleriaImagen;
import com.avance1DWI.clinica_backend.entity.ProductoImagen;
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
    private GitHubImageStorage githubImageStorage;
    private ProductoService productoService;

    @BeforeEach
    void setUp() {
        productoRepository = mock(ProductoRepository.class);
        imagenRepository = mock(ProductoImagenRepository.class);
        galeriaImagenRepository = mock(ProductoGaleriaImagenRepository.class);
        githubImageStorage = mock(GitHubImageStorage.class);
        productoService = new ProductoService(
                productoRepository, imagenRepository, galeriaImagenRepository, githubImageStorage
        );
        java.util.concurrent.atomic.AtomicInteger imageNumber = new java.util.concurrent.atomic.AtomicInteger();
        when(githubImageStorage.upload(anyLong(), anyString(), any(byte[].class)))
                .thenAnswer(invocation -> "https://raw.githubusercontent.com/tedhay-vilca/proyecto1/main/"
                        + imageNumber.incrementAndGet() + ".png");

        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
            Producto producto = invocation.getArgument(0);
            ReflectionTestUtils.setField(producto, "id", 1L);
            return producto;
        });
        when(galeriaImagenRepository.findReferenciasByProductoIds(List.of(1L))).thenReturn(List.of());
    }

    @Test
    void crearProductoGuardaLasFotosEnGitHubYDevuelveSusEnlaces() throws Exception {
        List<MultipartFile> imagenes = List.of(
                imagen("frente.png"),
                imagen("espalda.png"),
                imagen("detalle.png")
        );

        ProductoResponse respuesta = productoService.crearProducto(
                "Blusa", "blusas", new BigDecimal("59.90"), "Blusa de maternidad",
                "S, M, L", "", null, null, imagenes
        );

        assertEquals(3, respuesta.imagenes().size());
        assertEquals(respuesta.imagenes().get(0), respuesta.imagenUrl());
        verify(githubImageStorage, times(3)).upload(anyLong(), anyString(), any(byte[].class));
        verifyNoInteractions(imagenRepository, galeriaImagenRepository);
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
                "S, M, L", "", null, null, imagenes
        ));
        verifyNoInteractions(productoRepository, imagenRepository, galeriaImagenRepository);
    }

    @Test
    void crearProductoGuardaYDevuelveDetallesOpcionales() throws Exception {
        DetallesProducto detalles = new DetallesProducto(
                "Algodón", "Holgado", "Lavar a mano", "Azul, Negro",
                "Diario, Baby shower", "S: medidas reales", "Opinión real\nOtra opinión"
        );

        ProductoResponse respuesta = productoService.crearProducto(
                "Blusa", "blusas", new BigDecimal("59.90"), "Blusa de maternidad",
                "S, M, L", "", detalles, null, List.of(imagen("blusa.png"))
        );

        assertEquals("Algodón", respuesta.material());
        assertEquals("Holgado", respuesta.calce());
        assertEquals("Lavar a mano", respuesta.cuidados());
        assertEquals("Azul, Negro", respuesta.colores());
        assertEquals(List.of("Diario", "Baby shower"), respuesta.ocasiones());
        assertEquals("S: medidas reales", respuesta.guiaTallas());
        assertEquals(List.of("Opinión real", "Otra opinión"), respuesta.opiniones());
    }

    @Test
    void crearProductoRechazaDetallesOpcionalesDemasiadoLargos() {
        DetallesProducto detalles = new DetallesProducto(
                "a".repeat(121), null, null, null, null, null, null
        );

        assertThrows(IllegalArgumentException.class, () -> productoService.crearProducto(
                "Blusa", "blusas", new BigDecimal("59.90"), "Blusa de maternidad",
                "S, M, L", "", detalles, null, List.of()
        ));
        verifyNoInteractions(productoRepository, imagenRepository, galeriaImagenRepository);
    }

    @Test
    void actualizarProductoSinDetallesNuevosConservaLosDatosExistentes() throws Exception {
        Producto producto = productoExistente();
        producto.setMaterial("Algodón");
        producto.setOcasiones("Diario");
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        ProductoResponse respuesta = productoService.actualizarProducto(
                1L, "Jean", "jeans", new BigDecimal("85.00"), "Descripción",
                "S, M, L", "", new DetallesProducto(null, null, null, null, null, null, null),
                null, List.of()
        );

        assertEquals("Algodón", respuesta.material());
        assertEquals(List.of("Diario"), respuesta.ocasiones());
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

    @Test
    void ordenarImagenesPermiteQuitarFotosPeroDebeConservarUna() {
        Producto producto = productoExistente();
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        ProductoResponse respuesta = productoService.ordenarImagenes(
                1L, List.of("https://ejemplo.test/segunda.png")
        );

        assertEquals(List.of("https://ejemplo.test/segunda.png"), respuesta.imagenes());
        assertEquals("https://ejemplo.test/segunda.png", producto.getImagenUrl());
        verify(productoRepository).save(producto);
        verify(imagenRepository, never()).deleteById(anyLong());
    }

    @Test
    void migrarImagenesSubeLasFotosGuardadasEnLaBaseDeDatos() {
        Producto producto = productoExistente();
        ProductoImagen fotoPrincipal = new ProductoImagen(producto, new byte[]{1, 2}, "image/png");
        when(productoRepository.findAllOrderByFechaActualizacionDesc()).thenReturn(List.of(producto));
        when(galeriaImagenRepository.findByProducto_IdOrderById(1L)).thenReturn(List.of());
        when(imagenRepository.findById(1L)).thenReturn(Optional.of(fotoPrincipal));

        int cantidad = productoService.migrarImagenesExistentesAGitHub();

        assertEquals(1, cantidad);
        assertEquals("https://raw.githubusercontent.com/tedhay-vilca/proyecto1/main/1.png", producto.getImagenUrl());
        verify(imagenRepository).deleteById(1L);
        verify(githubImageStorage).saveProductCatalog(argThat(catalogo ->
                catalogo.size() == 1
                        && catalogo.get(0).imagenUrl().equals(producto.getImagenUrl())
        ));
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
