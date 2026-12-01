package com.pd4.standsapp.controller;

import com.pd4.standsapp.db.ReservacionDAO;
import com.pd4.standsapp.db.StandDAO;
import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;
import com.pd4.standsapp.exception.ReglaNegocioException;
import com.pd4.standsapp.model.Stand;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Lógica de negocio y orquestación CRUD de Stands. */
public class StandController {
    private final StandDAO standDAO = new StandDAO();
    private final ReservacionDAO reservacionDAO = new ReservacionDAO();

    public Stand registrarStand(String numero, String ubicacion, BigDecimal tamanoM2, BigDecimal precio)
            throws ReglaNegocioException, PersistenciaException {
        validarDatos(numero, ubicacion, tamanoM2, precio);
        return standDAO.crear(new Stand(numero.trim().toUpperCase(), ubicacion.trim(), tamanoM2, precio));
    }

    public Stand obtenerStandPorId(int id) throws PersistenciaException, EntidadNoEncontradaException {
        return standDAO.buscarPorId(id);
    }

    public List<Stand> listarStands() throws PersistenciaException {
        return standDAO.listarTodos();
    }

    public void actualizarStand(int id, String numero, String ubicacion, BigDecimal tamanoM2, BigDecimal precio)
            throws ReglaNegocioException, PersistenciaException, EntidadNoEncontradaException {
        validarDatos(numero, ubicacion, tamanoM2, precio);
        standDAO.actualizar(new Stand(id, numero.trim().toUpperCase(), ubicacion.trim(), tamanoM2, precio));
    }

    public void eliminarStand(int id)
            throws ReglaNegocioException, PersistenciaException, EntidadNoEncontradaException {
        if (reservacionDAO.tieneReservacionesAsociadas("stand_id", id)) {
            throw new ReglaNegocioException("INTEGRIDAD_REFERENCIAL",
                    "No se puede eliminar el Stand ID=" + id + " porque tiene reservaciones registradas.");
        }
        standDAO.eliminar(id);
    }

    public List<Stand> listarPorPrecio() throws PersistenciaException {
        List<Stand> stands = standDAO.listarTodos();
        stands.sort(Comparator.comparing(Stand::getPrecio));
        return stands;
    }

    public BigDecimal ingresoPotencial() throws PersistenciaException {
        return standDAO.listarTodos().stream()
                .map(Stand::getPrecio)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validarDatos(String numero, String ubicacion, BigDecimal tamanoM2, BigDecimal precio)
            throws ReglaNegocioException {
        if (numero == null || numero.isBlank()) {
            throw new ReglaNegocioException("DATO_OBLIGATORIO", "El número de stand no puede estar vacío.");
        }
        if (ubicacion == null || ubicacion.isBlank()) {
            throw new ReglaNegocioException("DATO_OBLIGATORIO", "La ubicación del stand es obligatoria.");
        }
        if (tamanoM2 == null || tamanoM2.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("VALOR_INVALIDO", "El tamaño en m2 debe ser mayor a cero.");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("VALOR_INVALIDO", "El precio del stand debe ser mayor a cero.");
        }
    }
}
