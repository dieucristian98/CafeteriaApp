package com.blossom.dao;

import com.blossom.model.Reserva;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// Acá va la conexión a la BD con JDBC puro para la tabla de reservas, alta pública desde el formulario de contacto, y gestión de estado/baja desde el panel admin.
@ApplicationScoped
public class ReservaDAO {

    @Inject
    private DataSource dataSource;

    public void guardar(Reserva reserva) throws SQLException {
        String sql = "INSERT INTO reservas (nombre, email, telefono, fecha, personas, mensaje) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, reserva.getNombre());
            ps.setString(2, reserva.getEmail());
            ps.setString(3, reserva.getTelefono());
            ps.setDate(4, reserva.getFecha() != null ? Date.valueOf(reserva.getFecha()) : null);
            ps.setInt(5, reserva.getPersonas());
            ps.setString(6, reserva.getMensaje());
            ps.executeUpdate();
        }
    }

    public List<Reserva> listarTodas() throws SQLException {
        String sql = "SELECT id, nombre, email, telefono, fecha, personas, mensaje, estado, creado_en "
                + "FROM reservas ORDER BY creado_en DESC";
        List<Reserva> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Reserva r = new Reserva();
                r.setId(rs.getInt("id"));
                r.setNombre(rs.getString("nombre"));
                r.setEmail(rs.getString("email"));
                r.setTelefono(rs.getString("telefono"));
                Date fecha = rs.getDate("fecha");
                r.setFecha(fecha != null ? fecha.toLocalDate() : null);
                r.setPersonas(rs.getInt("personas"));
                r.setMensaje(rs.getString("mensaje"));
                r.setEstado(rs.getString("estado"));
                Timestamp creado = rs.getTimestamp("creado_en");
                r.setCreadoEn(creado != null ? creado.toLocalDateTime() : null);
                lista.add(r);
            }
        }
        return lista;
    }

    public void actualizarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE reservas SET estado = ? WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM reservas WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
