package com.blossom.dao;

import com.blossom.model.Evento;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Acá va la conexión a la BD con JDBC puro para los eventos y novedades del buffet
@ApplicationScoped
public class EventoDAO {

    @Inject
    private DataSource dataSource;

    public List<Evento> listarTodos() throws SQLException {
        String sql = "SELECT id, titulo, descripcion, fecha, imagen FROM eventos ORDER BY fecha";
        List<Evento> eventos = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Evento e = new Evento();
                e.setId(rs.getInt("id"));
                e.setTitulo(rs.getString("titulo"));
                e.setDescripcion(rs.getString("descripcion"));
                e.setFecha(rs.getDate("fecha"));
                e.setImagen(rs.getString("imagen"));
                eventos.add(e);
            }
        }
        return eventos;
    }
}