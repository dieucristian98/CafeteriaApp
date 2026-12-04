package com.blossom.dao;

import com.blossom.datasource.DataSourceProvider;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;
import com.blossom.util.Codigos;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Check-in en el local: el personal escanea el QR (o escribe el código) y se registra la asistencia, que suma un sello al pasaporte.
public class CheckinDAO {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /* Una reserva o inscripción, con su estado de asistencia. */
    public record Registro(String tipo, String codigo, String nombre, String email, String detalle, String estado,
                           LocalDate fecha, LocalTime hora, int cantidad, LocalDateTime asistioEn) {
        public boolean getAsistio() {
            return asistioEn != null;
        }

        public boolean isMesa() {
            return "mesa".equals(tipo);
        }

        public String getHoraTexto() {
            return hora.toString();
        }

        public String getAsistioTexto() {
            return asistioEn == null ? "" : asistioEn.toLocalTime().withSecond(0).withNano(0).toString();
        }

        public String getFechaTexto() {
            return fecha.format(FECHA);
        }

        public String getTipo() {
            return tipo;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public String getEmail() {
            return email;
        }

        public String getDetalle() {
            return detalle;
        }

        public String getEstado() {
            return estado;
        }

        public int getCantidad() {
            return cantidad;
        }
    }

    private static final String SQL_MESA = "SELECT 'mesa' AS tipo, codigo, nombre, email, NULL AS titulo, fecha, hora, personas AS cantidad, "
            + "estado, asistio_en FROM reservas ";
    private static final String SQL_EVENTO = "SELECT 'evento' AS tipo, i.codigo, i.nombre, i.email, e.titulo, e.fecha, e.hora, "
            + "i.lugares AS cantidad, i.estado, i.asistio_en FROM evento_inscripciones i JOIN eventos e ON e.id = i.evento_id ";

    private final DataSource dataSource = DataSourceProvider.get();

    /* Solo consulta: no cambia nada. Devuelve null si el código no existe. */
    public Registro consultar(String codigo) throws SQLException {
        codigo = Codigos.normalizar(codigo);
        boolean evento = codigo.startsWith("EVT-");
        String sql = evento ? SQL_EVENTO + "WHERE i.codigo = ?" : SQL_MESA + "WHERE codigo = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /* Registra la asistencia y devuelve el registro ya actualizado. Si la asistencia ya estaba registrada no cambia nada. */
    public Registro registrar(String codigo) throws SQLException, AgendaException {
        codigo = Codigos.normalizar(codigo);
        Registro r = consultar(codigo);
        if (r == null) {
            throw new AgendaException("No encontramos ninguna reserva ni inscripción con el código " + codigo + ".");
        }
        if ("cancelada".equals(r.estado())) {
            throw new AgendaException("Ese código corresponde a una reserva cancelada.");
        }
        if ("espera".equals(r.estado())) {
            throw new AgendaException("Esa persona está en la lista de espera: todavía no tiene un lugar confirmado.");
        }
        LocalDate hoy = AgendaConfig.hoy();
        if (!r.fecha().equals(hoy)) {
            throw new AgendaException(r.fecha().isBefore(hoy)
                    ? "Esa reserva era para el " + r.fecha().format(FECHA) + ": ya pasó el día y no se puede registrar la asistencia."
                    : "Esa reserva es para el " + r.fecha().format(FECHA) + ": solo se registra la asistencia el mismo día.");
        }
        if (r.asistioEn() != null) {
            return r;
        }
        String tabla = r.isMesa() ? "reservas" : "evento_inscripciones";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE " + tabla + " SET asistio_en = ? WHERE codigo = ? AND asistio_en IS NULL")) {
            ps.setTimestamp(1, Timestamp.valueOf(AgendaConfig.ahora()));
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
        return consultar(codigo);
    }

    /* Todo lo que se espera hoy en el local (mesas y eventos), con quién ya llegó. */
    public List<Registro> deHoy() throws SQLException {
        String sql = "SELECT * FROM (" + SQL_MESA + "WHERE fecha = ? AND estado = 'confirmada' "
                + "UNION ALL " + SQL_EVENTO + "WHERE e.fecha = ? AND i.estado = 'confirmada') t ORDER BY hora, nombre";
        List<Registro> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            Date hoy = Date.valueOf(AgendaConfig.hoy());
            ps.setDate(1, hoy);
            ps.setDate(2, hoy);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Registro mapear(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        int cantidad = rs.getInt("cantidad");
        String detalle = "mesa".equals(tipo)
                ? "Mesa · " + cantidad + (cantidad == 1 ? " persona" : " personas")
                : rs.getString("titulo") + " · " + cantidad + (cantidad == 1 ? " lugar" : " lugares");
        Timestamp asistio = rs.getTimestamp("asistio_en");
        return new Registro(tipo, rs.getString("codigo"), rs.getString("nombre"), rs.getString("email"), detalle,
                rs.getString("estado"), rs.getDate("fecha").toLocalDate(), rs.getTime("hora").toLocalTime(), cantidad,
                asistio == null ? null : asistio.toLocalDateTime());
    }
}
