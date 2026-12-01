package com.pd4.standsapp.controller;

import com.pd4.standsapp.db.EditorialDAO;
import com.pd4.standsapp.db.ReservacionDAO;
import com.pd4.standsapp.db.StandDAO;
import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;
import com.pd4.standsapp.exception.ReglaNegocioException;
import com.pd4.standsapp.model.Reservacion;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Lógica de negocio y orquestación CRUD de Reservaciones. */
public class ReservacionController {
    private static final Set<String> ESTADOS_VALIDOS = Set.of("PENDIENTE", "CONFIRMADA", "CANCELADA");

    private final ReservacionDAO reservacionDAO = new ReservacionDAO();
    private final StandDAO standDAO = new StandDAO();
    private final EditorialDAO editorialDAO = new EditorialDAO();

    public Reservacion registrarReservacion(int standId, int editorialId, LocalDate fechaReserva, String estado)
            throws ReglaNegocioException, PersistenciaException, EntidadNoEncontradaException {
        String estadoNormalizado = validarDatos(fechaReserva, estado);

        // Verifica que existan ambas entidades padre antes de reservar
        standDAO.buscarPorId(standId);
        editorialDAO.buscarPorId(editorialId);

        // Regla de dominio: no permitir doble reservación activa sobre un mismo stand
        if (!"CANCELADA".equals(estadoNormalizado) && reservacionDAO.existeReservacionActivaParaStand(standId)) {
            throw new ReglaNegocioException("STAND_OCUPADO",
                    "El Stand ID=" + standId + " ya cuenta con una reservación activa.");
        }

        Reservacion creada = reservacionDAO.crear(new Reservacion(standId, editorialId, fechaReserva, estadoNormalizado));
        return reservacionDAO.buscarPorId(creada.getId());
    }

    public Reservacion obtenerReservacionPorId(int id) throws PersistenciaException, EntidadNoEncontradaException {
        return reservacionDAO.buscarPorId(id);
    }

    public List<Reservacion> listarReservaciones() throws PersistenciaException {
        return reservacionDAO.listarTodos();
    }

    public void actualizarEstadoReservacion(int id, String nuevoEstado)
            throws ReglaNegocioException, PersistenciaException, EntidadNoEncontradaException {
        Reservacion actual = reservacionDAO.buscarPorId(id);
        String estadoNormalizado = validarDatos(actual.getFechaReserva(), nuevoEstado);
        actual.setEstado(estadoNormalizado);
        reservacionDAO.actualizar(actual);
    }

    public void eliminarReservacion(int id) throws PersistenciaException, EntidadNoEncontradaException {
        reservacionDAO.eliminar(id);
    }

    public List<Reservacion> listarConfirmadas() throws PersistenciaException {
        return reservacionDAO.listarTodos().stream()
                .filter(r -> "CONFIRMADA".equalsIgnoreCase(r.getEstado()))
                .toList();
    }

    public long contarPorEstado(String estado) throws PersistenciaException {
        return reservacionDAO.listarTodos().stream()
                .filter(r -> estado.equalsIgnoreCase(r.getEstado()))
                .count();
    }

    private String validarDatos(LocalDate fechaReserva, String estado) throws ReglaNegocioException {
        if (fechaReserva == null) {
            throw new ReglaNegocioException("DATO_OBLIGATORIO", "La fecha de reservación es obligatoria.");
        }
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.trim().toUpperCase())) {
            throw new ReglaNegocioException("ESTADO_INVALIDO",
                    "Estado no válido. Valores permitidos: " + ESTADOS_VALIDOS);
        }
        return estado.trim().toUpperCase();
    }
}
