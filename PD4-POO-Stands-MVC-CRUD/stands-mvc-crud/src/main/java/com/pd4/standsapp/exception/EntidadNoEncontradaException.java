package com.pd4.standsapp.exception;

/**
 * Excepción lanzada cuando se intenta consultar, actualizar o eliminar
 * un registro por un ID que no existe en la base de datos.
 */
public class EntidadNoEncontradaException extends Exception {
    private final String entidad;
    private final int idBuscado;

    public EntidadNoEncontradaException(String entidad, int idBuscado) {
        super(String.format("No se encontró la entidad '%s' con ID = %d", entidad, idBuscado));
        this.entidad = entidad;
        this.idBuscado = idBuscado;
    }

    public String getEntidad() { return entidad; }
    public int getIdBuscado() { return idBuscado; }
}
