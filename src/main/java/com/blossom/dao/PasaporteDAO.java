package com.blossom.dao;

import com.blossom.datasource.DataSourceProvider;
import com.blossom.util.AgendaException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Acá va la conexión a la BD con JDBC puro para el Pasaporte Blossom: cada visita con asistencia registrada (mesa o evento) es un sello,
// y cada premio entregado queda en pasaporte_canjes.
public class PasaporteDAO {

    /* Una visita con asistencia registrada. "titulo" es el nombre del evento (null cuando fue una mesa). */
    public record Visita(String tipo, String codigo, String titulo, LocalDate fecha, LocalTime hora, int personas,
                         LocalDateTime asistioEn) {
    }

    private static final String SQL_VISITAS =
            "SELECT 'mesa' AS tipo, codigo, NULL AS titulo, fecha, hora, personas, asistio_en "
                    + "FROM reservas WHERE lower(email) = lower(?) AND asistio_en IS NOT NULL "
                    + "UNION ALL "
                    + "SELECT 'evento', i.codigo, e.titulo, e.fecha, e.hora, i.lugares, i.asistio_en "
                    + "FROM evento_inscripciones i JOIN eventos e ON e.id = i.evento_id "
                    + "WHERE lower(i.email) = lower(?) AND i.asistio_en IS NOT NULL "
                    + "ORDER BY asistio_en";

    private final DataSource dataSource = DataSourceProvider.get();

    public List<Visita> visitas(String email) throws SQLException {
        try (Connection con = dataSource.getConnection()) {
            return visitas(con, email);
        }
    }

    private List<Visita> visitas(Connection con, String email) throws SQLException {
        List<Visita> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SQL_VISITAS)) {
            ps.setString(1, email);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Visita(rs.getString("tipo"), rs.getString("codigo"), rs.getString("titulo"),
                            rs.getDate("fecha").toLocalDate(), rs.getTime("hora").toLocalTime(), rs.getInt("personas"),
                            rs.getTimestamp("asistio_en").toLocalDateTime()));
                }
            }
        }
        return lista;
    }

    public int contarCanjes(String email) throws SQLException {
        try (Connection con = dataSource.getConnection()) {
            return contarCanjes(con, email);
        }
    }

    private int contarCanjes(Connection con, String email) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM pasaporte_canjes WHERE lower(email) = lower(?)")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /* Entrega un premio. Se hace en una transacción con un lock por email, así dos cajas que canjean a la vez no pueden entregar
    dos veces el mismo premio. */
    public void canjear(String email, int sellosPorPremio) throws SQLException, AgendaException {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("SELECT pg_advisory_xact_lock(2, hashtext(lower(?)))")) {
                    ps.setString(1, email);
                    ps.execute();
                }
                int sellos = visitas(con, email).size();
                int disponibles = sellos / sellosPorPremio - contarCanjes(con, email);
                if (disponibles <= 0) {
                    throw new AgendaException("Esa persona todavía no tiene un premio disponible para canjear.");
                }
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO pasaporte_canjes (email) VALUES (lower(?))")) {
                    ps.setString(1, email);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | AgendaException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
