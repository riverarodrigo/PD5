package com.pd4.standsapp.db;

import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;
import com.pd4.standsapp.model.Reservacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos (JDBC - CRUD completo) de la entidad asociativa Reservación. */
public class ReservacionDAO implements CrudDAO<Reservacion> {

    private static final String BASE_SELECT =
            "SELECT r.id, r.stand_id, r.editorial_id, r.fecha_reserva, r.estado, " +
            "s.numero AS stand_numero, e.nombre AS editorial_nombre " +
            "FROM reservacion r " +
            "JOIN stand s ON s.id = r.stand_id " +
            "JOIN editorial e ON e.id = r.editorial_id ";

    @Override
    public Reservacion crear(Reservacion res) throws PersistenciaException {
        String sql = "INSERT INTO reservacion (stand_id, editorial_id, fecha_reserva, estado) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, res.getStandId());
            ps.setInt(2, res.getEditorialId());
            ps.setDate(3, Date.valueOf(res.getFechaReserva()));
            ps.setString(4, res.getEstado());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    res.setId(keys.getInt(1));
                }
            }
            return res;
        } catch (SQLException e) {
            throw new PersistenciaException("CREATE", "Reservacion", e.getMessage(), e);
        }
    }

    @Override
    public Reservacion buscarPorId(int id) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = BASE_SELECT + "WHERE r.id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                throw new EntidadNoEncontradaException("Reservacion", id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("READ_BY_ID", "Reservacion", e.getMessage(), e);
        }
    }

    @Override
    public List<Reservacion> listarTodos() throws PersistenciaException {
        String sql = BASE_SELECT + "ORDER BY r.fecha_reserva";
        List<Reservacion> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("READ_ALL", "Reservacion", e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Reservacion res) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "UPDATE reservacion SET stand_id = ?, editorial_id = ?, fecha_reserva = ?, estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, res.getStandId());
            ps.setInt(2, res.getEditorialId());
            ps.setDate(3, Date.valueOf(res.getFechaReserva()));
            ps.setString(4, res.getEstado());
            ps.setInt(5, res.getId());

            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException("Reservacion", res.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("UPDATE", "Reservacion", e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException, EntidadNoEncontradaException {
        String sql = "DELETE FROM reservacion WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException("Reservacion", id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("DELETE", "Reservacion", e.getMessage(), e);
        }
    }

    /** Consulta de apoyo para verificar si un stand ya tiene reservación activa (no cancelada). */
    public boolean existeReservacionActivaParaStand(int standId) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM reservacion WHERE stand_id = ? AND estado <> 'CANCELADA'";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, standId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("CHECK_DISPONIBILIDAD", "Reservacion", e.getMessage(), e);
        }
    }

    /** Consulta de apoyo para integridad referencial antes de eliminar Stand o Editorial. */
    public boolean tieneReservacionesAsociadas(String columnaFk, int idEntidad) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM reservacion WHERE " + columnaFk + " = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEntidad);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("CHECK_DEPENDENCIAS", "Reservacion", e.getMessage(), e);
        }
    }

    private Reservacion mapear(ResultSet rs) throws SQLException {
        return new Reservacion(
                rs.getInt("id"),
                rs.getInt("stand_id"),
                rs.getInt("editorial_id"),
                rs.getDate("fecha_reserva").toLocalDate(),
                rs.getString("estado"),
                rs.getString("stand_numero"),
                rs.getString("editorial_nombre"));
    }
}
