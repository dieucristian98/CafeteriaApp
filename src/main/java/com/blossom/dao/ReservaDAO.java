package com.blossom.dao;

import com.blossom.model.Reserva;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;
import com.blossom.util.Codigos;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Acá va la conexión a la BD con JDBC puro para la tabla de reservas: alta pública desde la agenda (con control de capacidad),
// consulta/cancelación por código, y gestión de estado/baja desde el panel admin.
@ApplicationScoped
public class ReservaDAO {

    private static final String COLUMNAS = "id, codigo, nombre, email, telefono, fecha, hora, personas, mensaje, estado, creado_en";

    @Inject
    private DataSource dataSource;

    /* Guarda la reserva solo si hay lugar. El control y el INSERT se hacen en una misma transacción, protegida con un lock por día
    (pg_advisory_xact_lock): dos personas que reservan a la vez la última mesa no pueden pasarse de la capacidad. */
    public Reserva reservar(Reserva reserva) throws SQLException, AgendaException {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                bloquearDia(con, reserva.getFecha());

                if (diaCerrado(con, reserva.getFecha())) {
                    throw new AgendaException("Ese día el local permanece cerrado. Elegí otra fecha.");
                }
                int ocupados = ocupadosEnFranja(con, reserva.getFecha(), reserva.getHora());
                int libres = AgendaConfig.CAPACIDAD_POR_FRANJA - ocupados;
                if (reserva.getPersonas() > libres) {
                    throw new AgendaException(libres <= 0
                            ? "Esa franja se completó mientras reservabas. Elegí otro horario."
                            : "Solo quedan " + libres + " lugares en esa franja. Probá con menos personas u otro horario.");
                }

                insertar(con, reserva);
                con.commit();
                return reserva;
            } catch (SQLException | AgendaException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void insertar(Connection con, Reserva reserva) throws SQLException {
        String sql = "INSERT INTO reservas (codigo, nombre, email, telefono, fecha, hora, personas, mensaje) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (codigo) DO NOTHING RETURNING id, estado, creado_en";
        /* El código es aleatorio; si justo choca con otro (casi imposible) se reintenta con uno nuevo. */
        for (int intento = 0; intento < 5; intento++) {
            String codigo = Codigos.nuevo("BLS");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, codigo);
                ps.setString(2, reserva.getNombre());
                ps.setString(3, reserva.getEmail());
                ps.setString(4, reserva.getTelefono());
                ps.setDate(5, Date.valueOf(reserva.getFecha()));
                ps.setTime(6, Time.valueOf(reserva.getHora()));
                ps.setInt(7, reserva.getPersonas());
                ps.setString(8, reserva.getMensaje());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        reserva.setId(rs.getInt("id"));
                        reserva.setCodigo(codigo);
                        reserva.setEstado(rs.getString("estado"));
                        reserva.setCreadoEn(rs.getTimestamp("creado_en").toLocalDateTime());
                        return;
                    }
                }
            }
        }
        throw new SQLException("No se pudo generar un código de reserva único.");
    }

    private void bloquearDia(Connection con, LocalDate fecha) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT pg_advisory_xact_lock(1, ?)")) {
            ps.setInt(1, (int) fecha.toEpochDay());
            ps.execute();
        }
    }

    private boolean diaCerrado(Connection con, LocalDate fecha) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM agenda_cierres WHERE fecha = ?")) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int ocupadosEnFranja(Connection con, LocalDate fecha, LocalTime hora) throws SQLException {
        String sql = "SELECT COALESCE(SUM(personas), 0) FROM reservas WHERE fecha = ? AND hora = ? AND estado <> 'cancelada'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setTime(2, Time.valueOf(hora));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /* Comensales ya reservados por día y franja en un rango de fechas (ignora las canceladas). Con esto se arma la disponibilidad
    de todo un mes en una sola consulta. */
    public Map<LocalDate, Map<LocalTime, Integer>> ocupacion(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT fecha, hora, SUM(personas) AS total FROM reservas "
                + "WHERE fecha BETWEEN ? AND ? AND estado <> 'cancelada' GROUP BY fecha, hora";
        Map<LocalDate, Map<LocalTime, Integer>> resultado = new HashMap<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.computeIfAbsent(rs.getDate("fecha").toLocalDate(), k -> new HashMap<>())
                            .put(rs.getTime("hora").toLocalTime(), rs.getInt("total"));
                }
            }
        }
        return resultado;
    }

    public List<Reserva> listarTodas() throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM reservas ORDER BY fecha DESC, hora DESC, id DESC";
        List<Reserva> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public int contarProximasConfirmadas() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservas WHERE fecha >= ? AND estado = 'confirmada'";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(AgendaConfig.hoy()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /* Busca por código + email (el email funciona como segundo factor para que nadie vea reservas ajenas adivinando códigos). */
    public Reserva buscarPorCodigoYEmail(String codigo, String email) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM reservas WHERE codigo = ? AND lower(email) = lower(?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /* Cancelación hecha por el cliente: solo si la reserva está activa y falta el mínimo de anticipación. */
    public void cancelarPorCliente(String codigo, String email) throws SQLException, AgendaException {
        Reserva r = buscarPorCodigoYEmail(codigo, email);
        if (r == null) {
            throw new AgendaException("No encontramos una reserva con esos datos.");
        }
        if ("cancelada".equals(r.getEstado())) {
            throw new AgendaException("Esa reserva ya estaba cancelada.");
        }
        LocalDateTime inicio = LocalDateTime.of(r.getFecha(), r.getHora());
        if (inicio.isBefore(AgendaConfig.ahora().plusMinutes(AgendaConfig.MIN_CANCELACION_MIN))) {
            throw new AgendaException("Ya no se puede cancelar online (faltan menos de "
                    + (AgendaConfig.MIN_CANCELACION_MIN / 60) + " horas). Escribinos por WhatsApp.");
        }
        actualizarEstado(r.getId(), "cancelada");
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

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getInt("id"));
        r.setCodigo(rs.getString("codigo"));
        r.setNombre(rs.getString("nombre"));
        r.setEmail(rs.getString("email"));
        r.setTelefono(rs.getString("telefono"));
        Date fecha = rs.getDate("fecha");
        r.setFecha(fecha != null ? fecha.toLocalDate() : null);
        Time hora = rs.getTime("hora");
        r.setHora(hora != null ? hora.toLocalTime() : null);
        r.setPersonas(rs.getInt("personas"));
        r.setMensaje(rs.getString("mensaje"));
        r.setEstado(rs.getString("estado"));
        Timestamp creado = rs.getTimestamp("creado_en");
        r.setCreadoEn(creado != null ? creado.toLocalDateTime() : null);
        return r;
    }
}
