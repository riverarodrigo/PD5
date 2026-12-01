package com.pd4.standsapp.exception;

/**
 * Excepción lanzada por la capa de acceso a datos (db) ante fallos de conexión,
 * errores de sintaxis SQL o violaciones de integridad referencial.
 */
public class PersistenciaException extends Exception {
    private final String operacion;
    private final String entidad;

    public PersistenciaException(String operacion, String entidad, String mensaje, Throwable causa) {
        super(String.format("Error de persistencia en [%s - %s]: %s", entidad, operacion, mensaje), causa);
        this.operacion = operacion;
        this.entidad = entidad;
    }

    public String getOperacion() { return operacion; }
    public String getEntidad() { return entidad; }
}
