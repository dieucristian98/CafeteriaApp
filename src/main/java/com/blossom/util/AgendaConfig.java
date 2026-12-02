package com.blossom.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/* Reglas de la agenda de reservas en un solo lugar: horarios, franjas, capacidad y anticipación. Todo se calcula con la zona
horaria de Argentina, porque el servidor (Docker) suele estar en UTC y "hoy" o "ahora" quedarían corridos. */
public final class AgendaConfig {

    public static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

    /* Horario de atención: lunes a sábado de 8:30 a 20:30. */
    public static final LocalTime APERTURA = LocalTime.of(8, 30);
    public static final LocalTime CIERRE = LocalTime.of(20, 30);
    public static final Set<DayOfWeek> DIAS_SIN_ATENCION = EnumSet.of(DayOfWeek.SUNDAY);

    /* Cada reserva ocupa una franja de 60 minutos y cada franja tiene una cantidad máxima de comensales. */
    public static final int DURACION_FRANJA_MIN = 60;
    public static final int CAPACIDAD_POR_FRANJA = 30;

    /* Máximo de personas por reserva online (grupos más grandes se coordinan por WhatsApp). */
    public static final int MAX_PERSONAS_RESERVA = 12;

    /* No se puede reservar una franja que empieza en menos de este tiempo, ni más allá de DIAS_ADELANTE. */
    public static final int MIN_ANTICIPACION_MIN = 60;
    public static final int DIAS_ADELANTE = 90;

    /* Si falta menos que esto para la reserva, ya no se puede cancelar online. */
    public static final int MIN_CANCELACION_MIN = 120;

    private AgendaConfig() {
    }

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA);
    }

    public static boolean atiendeEseDia(LocalDate fecha) {
        return !DIAS_SIN_ATENCION.contains(fecha.getDayOfWeek());
    }

    /* Horas de inicio de todas las franjas del día: 08:30, 09:30, ... 19:30 (la última termina a las 20:30). */
    public static List<LocalTime> franjas() {
        List<LocalTime> lista = new ArrayList<>();
        LocalTime h = APERTURA;
        while (!h.plusMinutes(DURACION_FRANJA_MIN).isAfter(CIERRE)) {
            lista.add(h);
            h = h.plusMinutes(DURACION_FRANJA_MIN);
        }
        return lista;
    }

    public static boolean esFranjaValida(LocalTime hora) {
        return franjas().contains(hora);
    }

    /* La franja ya no se puede reservar por estar pasada o demasiado encima. */
    public static boolean franjaVencida(LocalDate fecha, LocalTime hora) {
        return LocalDateTime.of(fecha, hora).isBefore(ahora().plusMinutes(MIN_ANTICIPACION_MIN));
    }

    public static LocalDate ultimoDiaReservable() {
        return hoy().plusDays(DIAS_ADELANTE);
    }
}
