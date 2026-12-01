package com.pd4.standsapp.db;

import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;

import java.util.List;

/**
 * Contrato genérico CRUD para los DAOs de la capa de base de datos.
 * @param <T> Tipo de entidad del modelo.
 */
public interface CrudDAO<T> {
    T crear(T entidad) throws PersistenciaException;
    T buscarPorId(int id) throws PersistenciaException, EntidadNoEncontradaException;
    List<T> listarTodos() throws PersistenciaException;
    void actualizar(T entidad) throws PersistenciaException, EntidadNoEncontradaException;
    void eliminar(int id) throws PersistenciaException, EntidadNoEncontradaException;
}
