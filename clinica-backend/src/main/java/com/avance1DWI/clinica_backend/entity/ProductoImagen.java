package com.avance1DWI.clinica_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "producto_imagenes")
public class ProductoImagen {

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] datos;

    @Column(nullable = false, length = 50)
    private String tipoContenido;

    public ProductoImagen() {
    }

    public ProductoImagen(Producto producto, byte[] datos, String tipoContenido) {
        this.producto = producto;
        this.datos = datos;
        this.tipoContenido = tipoContenido;
    }

    public byte[] getDatos() {
        return datos;
    }

    public void setDatos(byte[] datos) {
        this.datos = datos;
    }

    public String getTipoContenido() {
        return tipoContenido;
    }

    public void setTipoContenido(String tipoContenido) {
        this.tipoContenido = tipoContenido;
    }
}
