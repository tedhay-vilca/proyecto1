package com.avance1DWI.clinica_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "producto_galeria_imagenes")
public class ProductoGaleriaImagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] datos;

    @Column(nullable = false, length = 50)
    private String tipoContenido;

    public ProductoGaleriaImagen() {
    }

    public ProductoGaleriaImagen(Producto producto, byte[] datos, String tipoContenido) {
        this.producto = producto;
        this.datos = datos;
        this.tipoContenido = tipoContenido;
    }

    public Long getId() {
        return id;
    }

    public Producto getProducto() {
        return producto;
    }

    public byte[] getDatos() {
        return datos;
    }

    public String getTipoContenido() {
        return tipoContenido;
    }
}
