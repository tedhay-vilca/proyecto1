package com.avance1DWI.clinica_backend.service;

import com.avance1DWI.clinica_backend.dto.DetallesProducto;
import com.avance1DWI.clinica_backend.dto.ImagenGaleriaReferencia;
import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import com.avance1DWI.clinica_backend.entity.Producto;
import com.avance1DWI.clinica_backend.entity.ProductoGaleriaImagen;
import com.avance1DWI.clinica_backend.entity.ProductoImagen;
import com.avance1DWI.clinica_backend.repository.ProductoGaleriaImagenRepository;
import com.avance1DWI.clinica_backend.repository.ProductoImagenRepository;
import com.avance1DWI.clinica_backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class ProductoService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final int MAX_IMAGES_PER_PRODUCT = 5;
    private static final Set<String> CATEGORIAS = Set.of("jeans", "polos", "blusas", "vestidos", "overoles");
    private static final Set<String> TALLAS_VALIDAS = Set.of("XS", "S", "M", "L", "XL", "XXL");
    private static final Set<String> TIPOS_IMAGEN = Set.of("image/jpeg", "image/png", "image/webp");
    private static final Set<String> BADGES = Set.of("", "NUEVO", "OFERTA", "POPULAR");

    private final ProductoRepository productoRepository;
    private final ProductoImagenRepository imagenRepository;
    private final ProductoGaleriaImagenRepository galeriaImagenRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            ProductoImagenRepository imagenRepository,
            ProductoGaleriaImagenRepository galeriaImagenRepository
    ) {
        this.productoRepository = productoRepository;
        this.imagenRepository = imagenRepository;
        this.galeriaImagenRepository = galeriaImagenRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProductos() {
        List<Producto> productos = productoRepository.findAllOrderByFechaActualizacionDesc();
        if (productos.isEmpty()) {
            return List.of();
        }

        List<Long> productoIds = productos.stream().map(Producto::getId).toList();
        Map<Long, List<String>> imagenesPorProducto = new HashMap<>();
        galeriaImagenRepository.findReferenciasByProductoIds(productoIds).forEach(imagen -> {
            Long productoId = imagen.productoId();
            imagenesPorProducto.computeIfAbsent(productoId, ignored -> new ArrayList<>())
                    .add(urlGaleria(productoId, imagen.id()));
        });

        return productos.stream()
                .map(producto -> toResponse(
                        producto,
                        imagenesPorProducto.getOrDefault(producto.getId(), List.of())
                ))
                .toList();
    }

    @Transactional
    public ProductoResponse crearProducto(
            String nombre,
            String categoria,
            BigDecimal precio,
            String descripcion,
            String tallas,
            String badge,
            DetallesProducto detalles,
            MultipartFile imagen,
            List<MultipartFile> imagenes
    ) throws IOException {
        DatosProducto datos = validarDatos(nombre, categoria, precio, descripcion, tallas, badge, detalles);
        List<MultipartFile> archivos = combinarImagenes(imagen, imagenes);
        if (archivos.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos una imagen para el producto.");
        }
        validarImagenes(archivos);

        Producto producto = new Producto(
                datos.nombre(),
                datos.categoria(),
                datos.precio(),
                datos.descripcion(),
                datos.tallas()
        );
        producto.setBadge(datos.badge());
        aplicarDetalles(producto, datos, detalles);
        producto = productoRepository.save(producto);
        guardarImagenPrincipal(producto, archivos.get(0));
        guardarImagenesGaleria(producto, archivos.subList(1, archivos.size()));

        return toResponse(producto);
    }

    @Transactional
    public ProductoResponse actualizarProducto(
            Long id,
            String nombre,
            String categoria,
            BigDecimal precio,
            String descripcion,
            String tallas,
            String badge,
            DetallesProducto detalles,
            MultipartFile imagen,
            List<MultipartFile> imagenes
    ) throws IOException {
        DatosProducto datos = validarDatos(nombre, categoria, precio, descripcion, tallas, badge, detalles);
        List<MultipartFile> nuevasImagenes = filtrarImagenes(imagenes);
        validarImagenes(nuevasImagenes);
        boolean reemplazarImagenPrincipal = imagen != null && !imagen.isEmpty();
        if (reemplazarImagenPrincipal) {
            validarImagen(imagen);
        }

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el producto."));
        boolean tieneImagenPrincipal = imagenRepository.existsById(id);
        long imagenesGuardadas = galeriaImagenRepository.countByProducto_Id(id)
                + (tieneImagenPrincipal ? 1 : 0);
        long imagenesNuevas = nuevasImagenes.size()
                + (reemplazarImagenPrincipal && !tieneImagenPrincipal ? 1 : 0);
        if (imagenesGuardadas + imagenesNuevas > MAX_IMAGES_PER_PRODUCT) {
            throw new IllegalArgumentException(
                    "Cada producto puede tener hasta " + MAX_IMAGES_PER_PRODUCT + " fotos guardadas."
            );
        }

        producto.setNombre(datos.nombre());
        producto.setCategoria(datos.categoria());
        producto.setPrecio(datos.precio());
        producto.setDescripcion(datos.descripcion());
        producto.setTallas(datos.tallas());
        producto.setBadge(datos.badge());
        aplicarDetalles(producto, datos, detalles);

        if (reemplazarImagenPrincipal) {
            ProductoImagen imagenExistente = imagenRepository.findById(id).orElse(null);
            if (imagenExistente == null) {
                imagenExistente = new ProductoImagen(
                        producto,
                        imagen.getBytes(),
                        imagen.getContentType().toLowerCase(Locale.ROOT)
                );
            } else {
                imagenExistente.setDatos(imagen.getBytes());
                imagenExistente.setTipoContenido(imagen.getContentType().toLowerCase(Locale.ROOT));
            }
            imagenRepository.save(imagenExistente);
            producto.setImagenUrl(null);
            producto.setImagenesUrls(null);
        }

        producto = productoRepository.save(producto);
        guardarImagenesGaleria(producto, nuevasImagenes);
        return toResponse(producto);
    }

    @Transactional
    public ProductoResponse ordenarImagenes(Long id, List<String> orden) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el producto."));
        List<String> imagenesActuales = toResponse(producto).imagenes();
        if (orden == null
                || orden.size() != imagenesActuales.size()
                || new LinkedHashSet<>(orden).size() != orden.size()
                || !new LinkedHashSet<>(orden).equals(new LinkedHashSet<>(imagenesActuales))) {
            throw new IllegalArgumentException(
                    "La lista de fotos cambió. Actualiza el producto e inténtalo de nuevo."
            );
        }

        String urlsOrdenadas = String.join("\n", orden);
        if (urlsOrdenadas.length() > 4000) {
            throw new IllegalArgumentException("No se pudo guardar el orden de las fotos.");
        }
        producto.setImagenUrl(orden.get(0));
        producto.setImagenesUrls(urlsOrdenadas);
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public void eliminarProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el producto."));
        galeriaImagenRepository.deleteByProducto_Id(id);
        if (imagenRepository.existsById(id)) imagenRepository.deleteById(id);
        productoRepository.delete(producto);
    }

    @Transactional(readOnly = true)
    public ImagenProducto obtenerImagen(Long id) {
        ProductoImagen imagen = imagenRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró la imagen."));
        return new ImagenProducto(imagen.getDatos(), imagen.getTipoContenido());
    }

    @Transactional(readOnly = true)
    public ImagenProducto obtenerImagenGaleria(Long productoId, Long imagenId) {
        ProductoGaleriaImagen imagen = galeriaImagenRepository.findByIdAndProducto_Id(imagenId, productoId)
                .orElseThrow(() -> new NoSuchElementException("No se encontró la imagen."));
        return new ImagenProducto(imagen.getDatos(), imagen.getTipoContenido());
    }

    private ProductoResponse toResponse(Producto producto) {
        List<String> imagenesGaleria = galeriaImagenRepository
                .findReferenciasByProductoIds(List.of(producto.getId()))
                .stream()
                .map(this::urlGaleria)
                .toList();
        return toResponse(producto, imagenesGaleria);
    }

    private ProductoResponse toResponse(Producto producto, List<String> imagenesGaleria) {
        List<String> tallas = Arrays.stream(producto.getTallas().split(","))
                .map(String::trim)
                .filter(talla -> !talla.isEmpty())
                .toList();
        String imagenUrl = producto.getImagenUrl();
        if (imagenUrl == null || imagenUrl.isBlank()) {
            imagenUrl = "/api/productos/" + producto.getId() + "/imagen";
        }
        LinkedHashSet<String> imagenesUnicas = new LinkedHashSet<>();
        imagenesUnicas.add(imagenUrl);
        if (producto.getImagenesUrls() != null && !producto.getImagenesUrls().isBlank()) {
            Arrays.stream(producto.getImagenesUrls().split("\\R"))
                    .map(String::trim)
                    .filter(url -> !url.isEmpty())
                    .forEach(imagenesUnicas::add);
        }
        imagenesUnicas.addAll(imagenesGaleria);
        List<String> imagenes = new ArrayList<>(imagenesUnicas);
        return new ProductoResponse(
                producto.getId(),
                producto.getCodigoBase(),
                producto.getNombre(),
                producto.getCategoria(),
                producto.getPrecio(),
                producto.getDescripcion(),
                tallas,
                producto.getBadge() == null ? "" : producto.getBadge(),
                imagenUrl,
                imagenes,
                producto.getFechaActualizacion(),
                producto.getMaterial(),
                producto.getCalce(),
                producto.getCuidados(),
                producto.getColores(),
                dividirLista(producto.getOcasiones(), ","),
                producto.getGuiaTallas(),
                dividirLista(producto.getOpiniones(), "\\R")
        );
    }

    private List<String> dividirLista(String texto, String separador) {
        return texto == null || texto.isBlank()
                ? List.of()
                : Arrays.stream(texto.split(separador))
                        .map(String::trim)
                        .filter(valor -> !valor.isEmpty())
                        .toList();
    }

    private List<MultipartFile> combinarImagenes(MultipartFile imagen, List<MultipartFile> imagenes) {
        List<MultipartFile> archivos = new ArrayList<>();
        if (imagen != null && !imagen.isEmpty()) {
            archivos.add(imagen);
        }
        archivos.addAll(filtrarImagenes(imagenes));
        return archivos;
    }

    private List<MultipartFile> filtrarImagenes(List<MultipartFile> imagenes) {
        return imagenes == null
                ? List.of()
                : imagenes.stream()
                        .filter(imagen -> imagen != null && !imagen.isEmpty())
                        .toList();
    }

    private void validarImagenes(List<MultipartFile> imagenes) {
        if (imagenes.size() > MAX_IMAGES_PER_PRODUCT) {
            throw new IllegalArgumentException(
                    "Cada producto puede tener hasta " + MAX_IMAGES_PER_PRODUCT + " fotos guardadas."
            );
        }
        for (MultipartFile imagen : imagenes) {
            validarImagen(imagen);
        }
    }

    private void guardarImagenPrincipal(Producto producto, MultipartFile imagen) throws IOException {
        imagenRepository.save(new ProductoImagen(
                producto,
                imagen.getBytes(),
                imagen.getContentType().toLowerCase(Locale.ROOT)
        ));
    }

    private void guardarImagenesGaleria(Producto producto, List<MultipartFile> imagenes) throws IOException {
        for (MultipartFile imagen : imagenes) {
            galeriaImagenRepository.save(new ProductoGaleriaImagen(
                    producto,
                    imagen.getBytes(),
                    imagen.getContentType().toLowerCase(Locale.ROOT)
            ));
        }
    }

    private String urlGaleria(Long productoId, Long imagenId) {
        return "/api/productos/" + productoId + "/imagenes/" + imagenId;
    }

    private String urlGaleria(ImagenGaleriaReferencia imagen) {
        return urlGaleria(imagen.productoId(), imagen.id());
    }

    private DatosProducto validarDatos(
            String nombre,
            String categoria,
            BigDecimal precio,
            String descripcion,
            String tallas,
            String badge,
            DetallesProducto detalles
    ) {
        String nombreLimpio = validarTexto(nombre, "El nombre", 120);
        String descripcionLimpia = validarTexto(descripcion, "La descripción", 1000);
        String categoriaLimpia = categoria == null ? "" : categoria.trim().toLowerCase(Locale.ROOT);
        String badgeLimpio = badge == null ? "" : badge.trim().toUpperCase(Locale.ROOT);

        if (!CATEGORIAS.contains(categoriaLimpia)) {
            throw new IllegalArgumentException("Elige una categoría válida.");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        if (!BADGES.contains(badgeLimpio)) {
            throw new IllegalArgumentException("Elige una etiqueta válida.");
        }

        DetallesProducto detallesLimpios = detalles == null
                ? new DetallesProducto(null, null, null, null, null, null, null)
                : detalles;
        return new DatosProducto(
                nombreLimpio,
                categoriaLimpia,
                precio,
                descripcionLimpia,
                String.join(",", validarTallas(tallas)),
                badgeLimpio.isEmpty() ? null : badgeLimpio,
                validarTextoOpcional(detallesLimpios.material(), "El material", 120),
                validarTextoOpcional(detallesLimpios.calce(), "El calce", 120),
                validarTextoOpcional(detallesLimpios.cuidados(), "Los cuidados", 300),
                validarTextoOpcional(detallesLimpios.colores(), "Los colores", 200),
                validarListaOpcional(detallesLimpios.ocasiones(), "Las ocasiones", 300),
                validarTextoOpcional(detallesLimpios.guiaTallas(), "La guía de tallas", 1000),
                validarLineasOpcionales(detallesLimpios.opiniones(), "Las opiniones", 4000)
        );
    }

    private void aplicarDetalles(Producto producto, DatosProducto datos, DetallesProducto detalles) {
        if (detalles == null) return;
        if (detalles.material() != null) producto.setMaterial(datos.material());
        if (detalles.calce() != null) producto.setCalce(datos.calce());
        if (detalles.cuidados() != null) producto.setCuidados(datos.cuidados());
        if (detalles.colores() != null) producto.setColores(datos.colores());
        if (detalles.ocasiones() != null) producto.setOcasiones(datos.ocasiones());
        if (detalles.guiaTallas() != null) producto.setGuiaTallas(datos.guiaTallas());
        if (detalles.opiniones() != null) producto.setOpiniones(datos.opiniones());
    }

    private String validarTextoOpcional(String valor, String nombreCampo, int maxLength) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.length() > maxLength) {
            throw new IllegalArgumentException(nombreCampo + " no debe superar " + maxLength + " caracteres.");
        }
        return limpio.isEmpty() ? null : limpio;
    }

    private String validarListaOpcional(String valor, String nombreCampo, int maxLength) {
        String limpio = validarTextoOpcional(valor, nombreCampo, maxLength);
        if (limpio == null) return null;
        List<String> elementos = Arrays.stream(limpio.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .distinct()
                .toList();
        return elementos.isEmpty() ? null : String.join(", ", elementos);
    }

    private String validarLineasOpcionales(String valor, String nombreCampo, int maxLength) {
        String limpio = validarTextoOpcional(valor, nombreCampo, maxLength);
        if (limpio == null) return null;
        List<String> lineas = Arrays.stream(limpio.split("\\R"))
                .map(String::trim)
                .filter(linea -> !linea.isEmpty())
                .toList();
        return lineas.isEmpty() ? null : String.join("\n", lineas);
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

    private record DatosProducto(
            String nombre,
            String categoria,
            BigDecimal precio,
            String descripcion,
            String tallas,
            String badge,
            String material,
            String calce,
            String cuidados,
            String colores,
            String ocasiones,
            String guiaTallas,
            String opiniones
    ) {
    }

    public record ImagenProducto(byte[] datos, String tipoContenido) {
    }
}
