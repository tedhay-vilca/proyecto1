package com.avance1DWI.clinica_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "catalogo_inicial_estado")
public class CatalogoInicialEstado {

    @Id
    @Column(nullable = false, length = 64)
    private String clave;

    protected CatalogoInicialEstado() {
    }

    public CatalogoInicialEstado(String clave) {
        this.clave = clave;
    }
}
