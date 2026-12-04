package com.blossom.service;

import com.blossom.dao.PasaporteDAO;
import com.blossom.dao.PasaporteDAO.Visita;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/* Arma el Pasaporte Blossom a partir de las visitas con asistencia registrada. Todo se calcula en el momento: los sellos, el nivel
y las insignias no se guardan, así que nunca quedan desactualizados. */
public class PasaporteService {

    public static final int SELLOS_POR_PREMIO = 5;
    private static final LocalTime LIMITE_MADRUGADOR = LocalTime.of(10, 0);

    public record Insignia(String id, String nombre, String descripcion, boolean ganada) {
    }

    public record Pasaporte(String email, int sellos, String nivel, int sellosEnCiclo, int premiosGanados, int premiosCanjeados,
                            int premiosDisponibles, List<Visita> visitas, List<Insignia> insignias) {
    }

    private final PasaporteDAO dao = new PasaporteDAO();

    public Pasaporte obtener(String email) throws SQLException {
        return calcular(email, dao.visitas(email), dao.contarCanjes(email));
    }

    public void canjear(String email) throws SQLException, com.blossom.util.AgendaException {
        dao.canjear(email, SELLOS_POR_PREMIO);
    }

    /* Lógica pura (sin base de datos), por eso se puede probar sola. */
    static Pasaporte calcular(String email, List<Visita> visitas, int canjes) {
        int sellos = visitas.size();
        int ganados = sellos / SELLOS_POR_PREMIO;
        int canjeados = Math.min(canjes, ganados);

        long eventos = visitas.stream().filter(v -> "evento".equals(v.tipo())).count();
        boolean madrugador = visitas.stream().anyMatch(v -> "mesa".equals(v.tipo()) && v.hora().isBefore(LIMITE_MADRUGADOR));
        boolean mesaGrande = visitas.stream().anyMatch(v -> "mesa".equals(v.tipo()) && v.personas() >= 6);

        List<Insignia> insignias = new ArrayList<>();
        insignias.add(new Insignia("primer-sello", "Primer sello", "Tu primera visita registrada.", sellos >= 1));
        insignias.add(new Insignia("madrugador", "Madrugador", "Una reserva de mesa antes de las 10:00.", madrugador));
        insignias.add(new Insignia("alma-social", "Alma de evento", "Asististe a un evento de Blossom.", eventos >= 1));
        insignias.add(new Insignia("mesa-grande", "Mesa grande", "Viniste con un grupo de 6 o más.", mesaGrande));
        insignias.add(new Insignia("habitue", "Habitué", "Reuniste 5 sellos.", sellos >= 5));
        insignias.add(new Insignia("de-la-casa", "De la casa", "Reuniste 10 sellos.", sellos >= 10));

        return new Pasaporte(email, sellos, nivel(sellos), sellos % SELLOS_POR_PREMIO, ganados, canjeados,
                ganados - canjeados, visitas, insignias);
    }

    static String nivel(int sellos) {
        if (sellos >= 10) {
            return "Jardín";
        }
        if (sellos >= 5) {
            return "Flor";
        }
        return sellos >= 1 ? "Brote" : "Semilla";
    }
}
