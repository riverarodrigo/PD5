package com.pd4.standsapp.controller;

import com.pd4.standsapp.db.EditorialDAO;
import com.pd4.standsapp.db.ReservacionDAO;
import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;
import com.pd4.standsapp.exception.ReglaNegocioException;
import com.pd4.standsapp.model.Editorial;

import java.util.List;

/** Lógica de negocio y orquestación CRUD de Editoriales. */
public class EditorialController {
    private final EditorialDAO editorialDAO = new EditorialDAO();
    private final ReservacionDAO reservacionDAO = new ReservacionDAO();

    public Editorial registrarEditorial(String nombre, String pais, String email)
            throws ReglaNegocioException, PersistenciaException {
        validarDatos(nombre, pais, email);
        return editorialDAO.crear(new Editorial(nombre.trim(), pais.trim(), email.trim()));
    }

    public Editorial obtenerEditorialPorId(int id) throws PersistenciaException, EntidadNoEncontradaException {
        return editorialDAO.buscarPorId(id);
    }

    public List<Editorial> listarEditoriales() throws PersistenciaException {
        return editorialDAO.listarTodos();
    }

    public void actualizarEditorial(int id, String nombre, String pais, String email)
            throws ReglaNegocioException, PersistenciaException, EntidadNoEncontradaException {
        validarDatos(nombre, pais, email);
        editorialDAO.actualizar(new Editorial(id, nombre.trim(), pais.trim(), email.trim()));
    }

    public void eliminarEditorial(int id)
            throws ReglaNegocioException, PersistenciaException, EntidadNoEncontradaException {
        if (reservacionDAO.tieneReservacionesAsociadas("editorial_id", id)) {
            throw new ReglaNegocioException("INTEGRIDAD_REFERENCIAL",
                    "No se puede eliminar la Editorial ID=" + id + " porque tiene reservaciones asociadas.");
        }
        editorialDAO.eliminar(id);
    }

    public List<Editorial> listarPorPais(String pais) throws PersistenciaException {
        return editorialDAO.listarTodos().stream()
                .filter(e -> e.getPais().equalsIgnoreCase(pais))
                .toList();
    }

    private void validarDatos(String nombre, String pais, String email) throws ReglaNegocioException {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("DATO_OBLIGATORIO", "El nombre de la editorial es obligatorio.");
        }
        if (pais == null || pais.isBlank()) {
            throw new ReglaNegocioException("DATO_OBLIGATORIO", "El país de la editorial es obligatorio.");
        }
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new ReglaNegocioException("FORMATO_INVALIDO", "El correo electrónico no tiene un formato válido.");
        }
    }
}
