package com.pd4.standsapp.db;

import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;
import com.pd4.standsapp.model.Editorial;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos (JDBC - CRUD completo) de la entidad Editorial. */
public class EditorialDAO implements CrudDAO<Editorial> {

    @Override
    public Editorial crear(Editorial editorial) throws PersistenciaException {
        String sql = "INSERT INTO editorial (nombre, pais, email) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, editorial.getNombre());
            ps.setString(2, editorial.getPais());
            ps.setString(3, editorial.getEmail());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    editorial.setId(keys.getInt(1));
                }
            }
            return editorial;
        } catch (SQLException e) {
            throw new PersistenciaException("CREATE", "Editorial", e.getMessage(), e);
        }
    }

    @Override
    public Editorial buscarPorId(int id) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "SELECT id, nombre, pais, email FROM editorial WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                throw new EntidadNoEncontradaException("Editorial", id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("READ_BY_ID", "Editorial", e.getMessage(), e);
        }
    }

    @Override
    public List<Editorial> listarTodos() throws PersistenciaException {
        String sql = "SELECT id, nombre, pais, email FROM editorial ORDER BY nombre";
        List<Editorial> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("READ_ALL", "Editorial", e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Editorial editorial) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "UPDATE editorial SET nombre = ?, pais = ?, email = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, editorial.getNombre());
            ps.setString(2, editorial.getPais());
            ps.setString(3, editorial.getEmail());
            ps.setInt(4, editorial.getId());

            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException("Editorial", editorial.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("UPDATE", "Editorial", e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "DELETE FROM editorial WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException("Editorial", id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("DELETE", "Editorial", e.getMessage(), e);
        }
    }

    private Editorial mapear(ResultSet rs) throws SQLException {
        return new Editorial(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("pais"),
                rs.getString("email"));
    }
}
