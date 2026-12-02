package com.blossom.service;

import com.blossom.dao.CierreDAO;
import com.blossom.dao.ReservaDAO;
import com.blossom.model.Reserva;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/* Lógica de negocio de la agenda de reservas: qué días y qué horarios están disponibles según la cantidad de personas, el horario
de atención, los cierres y lo que ya está reservado. Las reglas (franjas, capacidad, anticipación) viven en AgendaConfig. */
@ApplicationScoped
public class AgendaService {

    /* Estados posibles de un día en el calendario. */
    public static final String DISPONIBLE = "disponible";
    public static final String POCOS = "pocos";
    public static final String COMPLETO = "completo";
    public static final String CERRADO = "cerrado";
    public static final String NO_RESERVABLE = "no_reservable";

    public record Dia(LocalDate fecha, String estado, String motivo) {
    }

    public record Franja(LocalTime hora, int libres, String estado) {
    }

    public record HorariosDia(LocalDate fecha, String estadoDia, String motivo, List<Franja> franjas) {
    }

    @Inject
    private ReservaDAO reservaDAO;

    @Inject
    private CierreDAO cierreDAO;

    public List<Dia> diasDelMes(YearMonth mes, int personas) throws SQLException {
        LocalDate desde = mes.atDay(1);
        LocalDate hasta = mes.atEndOfMonth();
        Map<LocalDate, Map<LocalTime, Integer>> ocupacion = reservaDAO.ocupacion(desde, hasta);
        Map<LocalDate, String> cierres = cierreDAO.entre(desde, hasta);

        List<Dia> dias = new ArrayList<>();
        for (LocalDate f = desde; !f.isAfter(hasta); f = f.plusDays(1)) {
            dias.add(calcularDia(f, personas, ocupacion.getOrDefault(f, Collections.emptyMap()), cierres.get(f)));
        }
        return dias;
    }

    public HorariosDia horariosDelDia(LocalDate fecha, int personas) throws SQLException {
        Map<LocalDate, Map<LocalTime, Integer>> ocupacion = reservaDAO.ocupacion(fecha, fecha);
        String motivoCierre = cierreDAO.entre(fecha, fecha).get(fecha);
        Dia dia = calcularDia(fecha, personas, ocupacion.getOrDefault(fecha, Collections.emptyMap()), motivoCierre);
        List<Franja> franjas = (CERRADO.equals(dia.estado()) || NO_RESERVABLE.equals(dia.estado()))
                ? Collections.emptyList()
                : franjasDelDia(fecha, personas, ocupacion.getOrDefault(fecha, Collections.emptyMap()));
        return new HorariosDia(fecha, dia.estado(), dia.motivo(), franjas);
    }

    private Dia calcularDia(LocalDate fecha, int personas, Map<LocalTime, Integer> ocupadoPorFranja, String motivoCierre) {
        if (fecha.isBefore(AgendaConfig.hoy())) {
            return new Dia(fecha, NO_RESERVABLE, "Fecha pasada");
        }
        if (fecha.isAfter(AgendaConfig.ultimoDiaReservable())) {
            return new Dia(fecha, NO_RESERVABLE, "Todavía no abrimos reservas para esa fecha");
        }
        if (!AgendaConfig.atiendeEseDia(fecha)) {
            return new Dia(fecha, CERRADO, "No abrimos los domingos");
        }
        if (motivoCierre != null) {
            return new Dia(fecha, CERRADO, motivoCierre);
        }

        List<Franja> franjas = franjasDelDia(fecha, personas, ocupadoPorFranja);
        long disponibles = franjas.stream().filter(f -> !COMPLETO.equals(f.estado())).count();
        if (disponibles == 0) {
            return new Dia(fecha, COMPLETO, null);
        }
        return new Dia(fecha, disponibles * 3 <= franjas.size() ? POCOS : DISPONIBLE, null);
    }

    private List<Franja> franjasDelDia(LocalDate fecha, int personas, Map<LocalTime, Integer> ocupadoPorFranja) {
        List<Franja> lista = new ArrayList<>();
        for (LocalTime hora : AgendaConfig.franjas()) {
            int libres = Math.max(0, AgendaConfig.CAPACIDAD_POR_FRANJA - ocupadoPorFranja.getOrDefault(hora, 0));
            String estado;
            if (AgendaConfig.franjaVencida(fecha, hora) || libres < personas) {
                estado = COMPLETO;
            } else if (libres <= AgendaConfig.CAPACIDAD_POR_FRANJA / 4) {
                estado = POCOS;
            } else {
                estado = DISPONIBLE;
            }
            lista.add(new Franja(hora, libres, estado));
        }
        return lista;
    }

    /* Valida las reglas de negocio y reserva. La disponibilidad real se vuelve a chequear dentro de la transacción del DAO. */
    public Reserva reservar(String nombre, String email, String telefono, LocalDate fecha, LocalTime hora,
                            int personas, String mensaje) throws SQLException, AgendaException {
        if (personas < 1 || personas > AgendaConfig.MAX_PERSONAS_RESERVA) {
            throw new AgendaException("Podés reservar de 1 a " + AgendaConfig.MAX_PERSONAS_RESERVA
                    + " personas por la web. Para grupos más grandes escribinos por WhatsApp.");
        }
        if (fecha.isBefore(AgendaConfig.hoy()) || fecha.isAfter(AgendaConfig.ultimoDiaReservable())) {
            throw new AgendaException("Elegí una fecha entre hoy y los próximos " + AgendaConfig.DIAS_ADELANTE + " días.");
        }
        if (!AgendaConfig.atiendeEseDia(fecha)) {
            throw new AgendaException("Los domingos el local permanece cerrado.");
        }
        if (!AgendaConfig.esFranjaValida(hora)) {
            throw new AgendaException("El horario elegido no es válido.");
        }
        if (AgendaConfig.franjaVencida(fecha, hora)) {
            throw new AgendaException("Ese horario ya no está disponible. Elegí uno con al menos "
                    + AgendaConfig.MIN_ANTICIPACION_MIN + " minutos de anticipación.");
        }

        Reserva r = new Reserva();
        r.setNombre(nombre);
        r.setEmail(email);
        r.setTelefono(telefono);
        r.setFecha(fecha);
        r.setHora(hora);
        r.setPersonas(personas);
        r.setMensaje(mensaje);
        return reservaDAO.reservar(r);
    }
}
