package com.blossom.dao;

import com.blossom.model.Inscripcion;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;
import com.blossom.util.Codigos;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Inscripciones a eventos con cupos. Toda operación que toca los cupos corre en una transacción con un lock por evento, y cada vez
// que se libera lugar (cancelación o baja) se promueve automáticamente a quienes están en lista de espera, en orden de llegada.
@ApplicationScoped
public class InscripcionDAO {

    private static final String COLUMNAS = "i.id, i.evento_id, e.titulo AS evento_titulo, i.codigo, i.nombre, i.email, "
            + "i.telefono, i.lugares, i.estado, i.creado_en";
    private static final String FROM = " FROM evento_inscripciones i JOIN eventos e ON e.id = i.evento_id ";

    @Inject
    private DataSource dataSource;

    /* Inscribe a alguien. Si entra en el cupo queda "confirmada"; si no hay lugar (o ya hay gente esperando antes) queda en "espera". */
    public Inscripcion inscribir(int eventoId, String nombre, String email, String telefono, int lugares)
            throws SQLException, AgendaException {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                bloquearEvento(con, eventoId);

                int cupos;
                try (PreparedStatement ps = con.prepareStatement("SELECT fecha, hora, cupos FROM eventos WHERE id = ?")) {
                    ps.setInt(1, eventoId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new AgendaException("El evento ya no existe.");
                        }
                        LocalDateTime inicio = LocalDateTime.of(rs.getDate("fecha").toLocalDate(), rs.getTime("hora").toLocalTime());
                        if (inicio.isBefore(AgendaConfig.ahora())) {
                            throw new AgendaException("Este evento ya comenzó o finalizó.");
                        }
                        cupos = rs.getInt("cupos");
                    }
                }
                if (lugares > cupos) {
                    throw new AgendaException("Este evento tiene " + cupos + " lugares en total, no podemos reservar " + lugares + ".");
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT 1 FROM evento_inscripciones WHERE evento_id = ? AND lower(email) = lower(?) AND estado <> 'cancelada'")) {
                    ps.setInt(1, eventoId);
                    ps.setString(2, email);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new AgendaException("Ya tenés una inscripción activa a este evento con ese email.");
                        }
                    }
                }

                int libres = cupos - lugaresConfirmados(con, eventoId);
                boolean hayEspera = hayEnEspera(con, eventoId);
                String estado = (!hayEspera && lugares <= libres) ? Inscripcion.CONFIRMADA : Inscripcion.ESPERA;

                Inscripcion insc = insertar(con, eventoId, nombre, email, telefono, lugares, estado);
                con.commit();
                return insc;
            } catch (SQLException | AgendaException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private Inscripcion insertar(Connection con, int eventoId, String nombre, String email, String telefono, int lugares, String estado)
            throws SQLException {
        String sql = "INSERT INTO evento_inscripciones (evento_id, codigo, nombre, email, telefono, lugares, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (codigo) DO NOTHING RETURNING id, creado_en";
        for (int intento = 0; intento < 5; intento++) {
            String codigo = Codigos.nuevo("EVT");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, eventoId);
                ps.setString(2, codigo);
                ps.setString(3, nombre);
                ps.setString(4, email);
                ps.setString(5, telefono);
                ps.setInt(6, lugares);
                ps.setString(7, estado);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Inscripcion i = new Inscripcion();
                        i.setId(rs.getInt("id"));
                        i.setEventoId(eventoId);
                        i.setCodigo(codigo);
                        i.setNombre(nombre);
                        i.setEmail(email);
                        i.setTelefono(telefono);
                        i.setLugares(lugares);
                        i.setEstado(estado);
                        i.setCreadoEn(rs.getTimestamp("creado_en").toLocalDateTime());
                        return i;
                    }
                }
            }
        }
        throw new SQLException("No se pudo generar un código de inscripción único.");
    }

    public Inscripcion buscarPorCodigoYEmail(String codigo, String email) throws SQLException {
        String sql = "SELECT " + COLUMNAS + FROM + "WHERE i.codigo = ? AND lower(i.email) = lower(?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Inscripcion obtenerPorId(int id) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUMNAS + FROM + "WHERE i.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Inscripcion> listarPorEvento(int eventoId) throws SQLException {
        String sql = "SELECT " + COLUMNAS + FROM + "WHERE i.evento_id = ? ORDER BY "
                + "CASE i.estado WHEN 'confirmada' THEN 0 WHEN 'espera' THEN 1 ELSE 2 END, i.creado_en, i.id";
        List<Inscripcion> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, eventoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /* Cancelación pedida por la persona (código + email). Libera su lugar y promueve a la lista de espera. */
    public Inscripcion cancelarPorCliente(String codigo, String email) throws SQLException, AgendaException {
        Inscripcion insc = buscarPorCodigoYEmail(codigo, email);
        if (insc == null) {
            throw new AgendaException("No encontramos una inscripción con esos datos.");
        }
        if (Inscripcion.CANCELADA.equals(insc.getEstado())) {
            throw new AgendaException("Esa inscripción ya estaba cancelada.");
        }
        cambiarEstado(insc.getId(), Inscripcion.CANCELADA);
        return insc;
    }

    /* Cambio de estado (cliente o admin). Si se confirma, tiene que entrar en el cupo; si se libera lugar, se promueve la espera. */
    public void cambiarEstado(int inscripcionId, String nuevoEstado) throws SQLException, AgendaException {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                int eventoId;
                try (PreparedStatement ps = con.prepareStatement("SELECT evento_id FROM evento_inscripciones WHERE id = ?")) {
                    ps.setInt(1, inscripcionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new AgendaException("La inscripción no existe.");
                        }
                        eventoId = rs.getInt(1);
                    }
                }
                bloquearEvento(con, eventoId);

                if (Inscripcion.CONFIRMADA.equals(nuevoEstado)) {
                    int cupos = cuposDe(con, eventoId);
                    int lugares;
                    String estadoActual;
                    try (PreparedStatement ps = con.prepareStatement("SELECT lugares, estado FROM evento_inscripciones WHERE id = ?")) {
                        ps.setInt(1, inscripcionId);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            lugares = rs.getInt(1);
                            estadoActual = rs.getString(2);
                        }
                    }
                    if (!Inscripcion.CONFIRMADA.equals(estadoActual)
                            && lugares > cupos - lugaresConfirmados(con, eventoId)) {
                        throw new AgendaException("No hay cupo suficiente para confirmar esta inscripción.");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement("UPDATE evento_inscripciones SET estado = ? WHERE id = ?")) {
                    ps.setString(1, nuevoEstado);
                    ps.setInt(2, inscripcionId);
                    ps.executeUpdate();
                }
                promoverEspera(con, eventoId);
                con.commit();
            } catch (SQLException | AgendaException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void eliminar(int inscripcionId) throws SQLException {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                Integer eventoId = null;
                try (PreparedStatement ps = con.prepareStatement("SELECT evento_id FROM evento_inscripciones WHERE id = ?")) {
                    ps.setInt(1, inscripcionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            eventoId = rs.getInt(1);
                        }
                    }
                }
                if (eventoId != null) {
                    bloquearEvento(con, eventoId);
                    try (PreparedStatement ps = con.prepareStatement("DELETE FROM evento_inscripciones WHERE id = ?")) {
                        ps.setInt(1, inscripcionId);
                        ps.executeUpdate();
                    }
                    promoverEspera(con, eventoId);
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /* Pasa de "espera" a "confirmada" a quienes entran en los lugares libres, respetando el orden de llegada. Una inscripción grande
    que todavía no entra no bloquea a las más chicas que vinieron después. */
    private void promoverEspera(Connection con, int eventoId) throws SQLException {
        int libres = cuposDe(con, eventoId) - lugaresConfirmados(con, eventoId);
        if (libres <= 0) {
            return;
        }
        List<int[]> espera = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id, lugares FROM evento_inscripciones WHERE evento_id = ? AND estado = 'espera' ORDER BY creado_en, id")) {
            ps.setInt(1, eventoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    espera.add(new int[]{rs.getInt(1), rs.getInt(2)});
                }
            }
        }
        for (int[] e : espera) {
            if (e[1] <= libres) {
                try (PreparedStatement ps = con.prepareStatement("UPDATE evento_inscripciones SET estado = 'confirmada' WHERE id = ?")) {
                    ps.setInt(1, e[0]);
                    ps.executeUpdate();
                }
                libres -= e[1];
            }
        }
    }

    private void bloquearEvento(Connection con, int eventoId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT pg_advisory_xact_lock(2, ?)")) {
            ps.setInt(1, eventoId);
            ps.execute();
        }
    }

    private int cuposDe(Connection con, int eventoId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT cupos FROM eventos WHERE id = ?")) {
            ps.setInt(1, eventoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int lugaresConfirmados(Connection con, int eventoId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(SUM(lugares), 0) FROM evento_inscripciones WHERE evento_id = ? AND estado = 'confirmada'")) {
            ps.setInt(1, eventoId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private boolean hayEnEspera(Connection con, int eventoId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM evento_inscripciones WHERE evento_id = ? AND estado = 'espera' LIMIT 1")) {
            ps.setInt(1, eventoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Inscripcion mapear(ResultSet rs) throws SQLException {
        Inscripcion i = new Inscripcion();
        i.setId(rs.getInt("id"));
        i.setEventoId(rs.getInt("evento_id"));
        i.setEventoTitulo(rs.getString("evento_titulo"));
        i.setCodigo(rs.getString("codigo"));
        i.setNombre(rs.getString("nombre"));
        i.setEmail(rs.getString("email"));
        i.setTelefono(rs.getString("telefono"));
        i.setLugares(rs.getInt("lugares"));
        i.setEstado(rs.getString("estado"));
        Timestamp t = rs.getTimestamp("creado_en");
        i.setCreadoEn(t != null ? t.toLocalDateTime() : null);
        return i;
    }
}
