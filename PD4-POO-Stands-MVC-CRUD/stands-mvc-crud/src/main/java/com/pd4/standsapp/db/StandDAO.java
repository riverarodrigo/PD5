package com.pd4.standsapp.db;

import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;
import com.pd4.standsapp.model.Stand;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos (JDBC - CRUD completo) de la entidad Stand. */
public class StandDAO implements CrudDAO<Stand> {

    @Override
    public Stand crear(Stand stand) throws PersistenciaException {
        String sql = "INSERT INTO stand (numero, ubicacion, tamano_m2, precio) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, stand.getNumero());
            ps.setString(2, stand.getUbicacion());
            ps.setBigDecimal(3, stand.getTamanoM2());
            ps.setBigDecimal(4, stand.getPrecio());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    stand.setId(keys.getInt(1));
                }
            }
            return stand;
        } catch (SQLException e) {
            throw new PersistenciaException("CREATE", "Stand", e.getMessage(), e);
        }
    }

    @Override
    public Stand buscarPorId(int id) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "SELECT id, numero, ubicacion, tamano_m2, precio FROM stand WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                throw new EntidadNoEncontradaException("Stand", id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("READ_BY_ID", "Stand", e.getMessage(), e);
        }
    }

    @Override
    public List<Stand> listarTodos() throws PersistenciaException {
        String sql = "SELECT id, numero, ubicacion, tamano_m2, precio FROM stand ORDER BY numero";
        List<Stand> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("READ_ALL", "Stand", e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Stand stand) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "UPDATE stand SET numero = ?, ubicacion = ?, tamano_m2 = ?, precio = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, stand.getNumero());
            ps.setString(2, stand.getUbicacion());
            ps.setBigDecimal(3, stand.getTamanoM2());
            ps.setBigDecimal(4, stand.getPrecio());
            ps.setInt(5, stand.getId());

            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException("Stand", stand.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("UPDATE", "Stand", e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "DELETE FROM stand WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException("Stand", id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("DELETE", "Stand", e.getMessage(), e);
        }
    }

    private Stand mapear(ResultSet rs) throws SQLException {
        return new Stand(
                rs.getInt("id"),
                rs.getString("numero"),
                rs.getString("ubicacion"),
                rs.getBigDecimal("tamano_m2"),
                rs.getBigDecimal("precio"));
    }
}
