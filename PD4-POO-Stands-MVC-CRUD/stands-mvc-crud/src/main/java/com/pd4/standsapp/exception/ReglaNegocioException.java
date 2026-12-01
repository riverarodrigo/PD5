package com.pd4.standsapp.exception;

/**
 * Excepción lanzada por la capa Controlador cuando una operación viola una
 * regla de dominio (ej. precios negativos, datos vacíos, doble reservación o
 * eliminación de un registro con dependencias activas).
 */
public class ReglaNegocioException extends Exception {
    private final String reglaViolada;
    private final String detalle;

    public ReglaNegocioException(String reglaViolada, String detalle) {
        super(String.format("Regla de negocio violada [%s]: %s", reglaViolada, detalle));
        this.reglaViolada = reglaViolada;
        this.detalle = detalle;
    }

    public String getReglaViolada() { return reglaViolada; }
    public String getDetalle() { return detalle; }
}
