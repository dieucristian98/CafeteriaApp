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

    private static final String SELECT_EVENTO = "SELECT e.id, e.titulo, e.descripcion, e.fecha, e.hora, e.cupos, e.imagen, "
            + "COALESCE((SELECT SUM(i.lugares) FROM evento_inscripciones i WHERE i.evento_id = e.id AND i.estado = 'confirmada'), 0) AS ocupados, "
            + "COALESCE((SELECT COUNT(*) FROM evento_inscripciones i WHERE i.evento_id = e.id AND i.estado = 'espera'), 0) AS en_espera "
            + "FROM eventos e ";

    @Inject
    private DataSource dataSource;

    public List<Evento> listarTodos() throws SQLException {
        String sql = SELECT_EVENTO + "ORDER BY e.fecha, e.hora";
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

    /* Eventos de un rango de fechas (inclusive), para pintar la grilla del calendario público. */
    public List<Evento> listarEntre(java.time.LocalDate desde, java.time.LocalDate hasta) throws SQLException {
        String sql = SELECT_EVENTO + "WHERE e.fecha BETWEEN ? AND ? ORDER BY e.fecha, e.hora";
        List<Evento> eventos = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    eventos.add(mapear(rs));
                }
            }
        }
        return eventos;
    }

    public Evento obtenerPorId(int id) throws SQLException {
        String sql = SELECT_EVENTO + "WHERE e.id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int crear(Evento evento) throws SQLException {
        String sql = "INSERT INTO eventos (titulo, descripcion, fecha, hora, cupos, imagen) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getDescripcion());
            ps.setDate(3, evento.getFecha());
            ps.setTime(4, evento.getHora());
            ps.setInt(5, evento.getCupos());
            ps.setString(6, evento.getImagen());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public void actualizar(Evento evento) throws SQLException {
        String sql = "UPDATE eventos SET titulo = ?, descripcion = ?, fecha = ?, hora = ?, cupos = ?, imagen = ? WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getDescripcion());
            ps.setDate(3, evento.getFecha());
            ps.setTime(4, evento.getHora());
            ps.setInt(5, evento.getCupos());
            ps.setString(6, evento.getImagen());
            ps.setInt(7, evento.getId());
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
        e.setHora(rs.getTime("hora"));
        e.setCupos(rs.getInt("cupos"));
        e.setOcupados(rs.getInt("ocupados"));
        e.setEnEspera(rs.getInt("en_espera"));
        e.setImagen(rs.getString("imagen"));
        return e;
    }
}