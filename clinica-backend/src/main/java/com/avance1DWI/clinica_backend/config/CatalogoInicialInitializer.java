package com.avance1DWI.clinica_backend.config;

import com.avance1DWI.clinica_backend.entity.Producto;
import com.avance1DWI.clinica_backend.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Component
public class CatalogoInicialInitializer implements CommandLineRunner {

    private final ProductoRepository productoRepository;
    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;

    public CatalogoInicialInitializer(
            ProductoRepository productoRepository,
            ObjectMapper objectMapper,
            ResourceLoader resourceLoader
    ) {
        this.productoRepository = productoRepository;
        this.objectMapper = objectMapper;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void run(String... args) {
        try (var input = resourceLoader.getResource("classpath:catalogo-inicial.json").getInputStream()) {
            List<ProductoInicial> productos = objectMapper.readValue(input, new TypeReference<>() {});
            for (ProductoInicial inicial : productos) {
                if (productoRepository.existsByCodigoBase(inicial.codigoBase())) continue;

                Producto producto = new Producto(
                        inicial.nombre(),
                        inicial.categoria(),
                        inicial.precio(),
                        inicial.descripcion(),
                        String.join(",", inicial.tallas())
                );
                producto.setCodigoBase(inicial.codigoBase());
                producto.setBadge(inicial.badge().isBlank() ? null : inicial.badge());
                producto.setImagenUrl(inicial.imagenUrl());
                producto.setImagenesUrls(String.join("\n", inicial.imagenes()));
                productoRepository.save(producto);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar el catálogo inicial de productos.", e);
        }
    }

    private record ProductoInicial(
            Integer codigoBase,
            String nombre,
            String categoria,
            BigDecimal precio,
            String descripcion,
            String badge,
            String imagenUrl,
            List<String> imagenes,
            List<String> tallas
    ) {
    }
}
