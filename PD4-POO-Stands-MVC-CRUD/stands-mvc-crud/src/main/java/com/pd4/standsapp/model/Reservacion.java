package com.pd4.standsapp.model;

import java.time.LocalDate;

/** Entidad de datos: Reservación de un stand por una editorial. */
public class Reservacion {
    private int id;
    private int standId;
    private int editorialId;
    private LocalDate fechaReserva;
    private String estado;

    // Datos de apoyo obtenidos con JOIN
    private String standNumero;
    private String editorialNombre;

    public Reservacion(int id, int standId, int editorialId, LocalDate fechaReserva, String estado,
                       String standNumero, String editorialNombre) {
        this.id = id;
        this.standId = standId;
        this.editorialId = editorialId;
        this.fechaReserva = fechaReserva;
        this.estado = estado;
        this.standNumero = standNumero;
        this.editorialNombre = editorialNombre;
    }

    public Reservacion(int standId, int editorialId, LocalDate fechaReserva, String estado) {
        this(0, standId, editorialId, fechaReserva, estado, null, null);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStandId() { return standId; }
    public void setStandId(int standId) { this.standId = standId; }
    public int getEditorialId() { return editorialId; }
    public void setEditorialId(int editorialId) { this.editorialId = editorialId; }
    public LocalDate getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDate fechaReserva) { this.fechaReserva = fechaReserva; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getStandNumero() { return standNumero; }
    public void setStandNumero(String standNumero) { this.standNumero = standNumero; }
    public String getEditorialNombre() { return editorialNombre; }
    public void setEditorialNombre(String editorialNombre) { this.editorialNombre = editorialNombre; }

    @Override
    public String toString() {
        return String.format("Reservacion{id=%d, stand=%s (id=%d), editorial=%s (id=%d), fecha=%s, estado=%s}",
                id, standNumero != null ? standNumero : "N/A", standId,
                editorialNombre != null ? editorialNombre : "N/A", editorialId, fechaReserva, estado);
    }
}
