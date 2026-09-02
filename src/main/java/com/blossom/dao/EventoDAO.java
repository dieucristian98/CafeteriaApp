package com.blossom.dao;

import com.blossom.model.Evento;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Acá va la conexión a la BD con JDBC puro para los eventos: lectura pública y ABM del panel admin.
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
                eventos.add(mapear(rs));
            }
        }
        return eventos;
    }

    public Evento obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, titulo, descripcion, fecha, imagen FROM eventos WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int crear(Evento evento) throws SQLException {
        String sql = "INSERT INTO eventos (titulo, descripcion, fecha, imagen) VALUES (?, ?, ?, ?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getDescripcion());
            ps.setDate(3, evento.getFecha());
            ps.setString(4, evento.getImagen());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public void actualizar(Evento evento) throws SQLException {
        String sql = "UPDATE eventos SET titulo = ?, descripcion = ?, fecha = ?, imagen = ? WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getDescripcion());
            ps.setDate(3, evento.getFecha());
            ps.setString(4, evento.getImagen());
            ps.setInt(5, evento.getId());
            ps.executeUpdate();
        }
    }

    public String eliminar(int id) throws SQLException {
        String imagenPrevia = null;
        Evento existente = obtenerPorId(id);
        if (existente != null) {
            imagenPrevia = existente.getImagen();
        }
        String sql = "DELETE FROM eventos WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        return imagenPrevia;
    }

    private Evento mapear(ResultSet rs) throws SQLException {
        Evento e = new Evento();
        e.setId(rs.getInt("id"));
        e.setTitulo(rs.getString("titulo"));
        e.setDescripcion(rs.getString("descripcion"));
        e.setFecha(rs.getDate("fecha"));
        e.setImagen(rs.getString("imagen"));
        return e;
    }
}