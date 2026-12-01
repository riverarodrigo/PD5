package com.pd4.standsapp.model;

import java.math.BigDecimal;

/** Entidad de datos: Stand de la feria. */
public class Stand {
    private int id;
    private String numero;
    private String ubicacion;
    private BigDecimal tamanoM2;
    private BigDecimal precio;

    public Stand(int id, String numero, String ubicacion, BigDecimal tamanoM2, BigDecimal precio) {
        this.id = id;
        this.numero = numero;
        this.ubicacion = ubicacion;
        this.tamanoM2 = tamanoM2;
        this.precio = precio;
    }

    public Stand(String numero, String ubicacion, BigDecimal tamanoM2, BigDecimal precio) {
        this(0, numero, ubicacion, tamanoM2, precio);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public BigDecimal getTamanoM2() { return tamanoM2; }
    public void setTamanoM2(BigDecimal tamanoM2) { this.tamanoM2 = tamanoM2; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    @Override
    public String toString() {
        return String.format("Stand{id=%d, numero=%s, ubicacion=%s, tamano=%s m2, precio=$%s}",
                id, numero, ubicacion, tamanoM2, precio);
    }
}
