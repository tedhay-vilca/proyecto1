package com.avance1DWI.clinica_backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Integer codigoBase;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 30)
    private String categoria;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(nullable = false, length = 100)
    private String tallas;

    @Column(length = 20)
    private String badge;

    @Column(length = 500)
    private String imagenUrl;

    @Column(length = 4000)
    private String imagenesUrls;

    @Column(length = 120)
    private String material;

    @Column(length = 120)
    private String calce;

    @Column(length = 300)
    private String cuidados;

    @Column(length = 200)
    private String colores;

    @Column(length = 300)
    private String ocasiones;

    @Column(length = 1000)
    private String guiaTallas;

    @Column(length = 4000)
    private String opiniones;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public Producto() {
    }

    public Producto(String nombre, String categoria, BigDecimal precio, String descripcion, String tallas) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.descripcion = descripcion;
        this.tallas = tallas;
    }

    public Long getId() {
        return id;
    }

    public Integer getCodigoBase() {
        return codigoBase;
    }

    public void setCodigoBase(Integer codigoBase) {
        this.codigoBase = codigoBase;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTallas() {
        return tallas;
    }

    public void setTallas(String tallas) {
        this.tallas = tallas;
    }

    public String getBadge() {
        return badge;
    }

    public void setBadge(String badge) {
        this.badge = badge;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getImagenesUrls() {
        return imagenesUrls;
    }

    public void setImagenesUrls(String imagenesUrls) {
        this.imagenesUrls = imagenesUrls;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getCalce() {
        return calce;
    }

    public void setCalce(String calce) {
        this.calce = calce;
    }

    public String getCuidados() {
        return cuidados;
    }

    public void setCuidados(String cuidados) {
        this.cuidados = cuidados;
    }

    public String getColores() {
        return colores;
    }

    public void setColores(String colores) {
        this.colores = colores;
    }

    public String getOcasiones() {
        return ocasiones;
    }

    public void setOcasiones(String ocasiones) {
        this.ocasiones = ocasiones;
    }

    public String getGuiaTallas() {
        return guiaTallas;
    }

    public void setGuiaTallas(String guiaTallas) {
        this.guiaTallas = guiaTallas;
    }

    public String getOpiniones() {
        return opiniones;
    }

    public void setOpiniones(String opiniones) {
        this.opiniones = opiniones;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    @PrePersist
    private void alCrear() {
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    private void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }
}
