package com.blossom.dao;

import com.blossom.model.Reserva;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/* Acá va la conexión a la BD con JDBC puro para la tabla de reservas. */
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
}