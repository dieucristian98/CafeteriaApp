package com.blossom.service;

import com.blossom.dao.PlatoDAO;
import com.blossom.dao.PlatoDAO.Plato;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

/* Recomendador de menú: puntúa cada producto según las respuestas del quiz y devuelve los mejores. No usa IA ni servicios externos:
son reglas simples sobre las etiquetas del menú, por eso es rápido y predecible. */
public class RecomendadorService {

    /* momento: manana | tarde | todo. sabor: dulce | salado | sorpresa. energia: 0 (sin cafeína) a 3 (bien cargado).
    hambre: 1 a 3. compania: solo | pareja | grupo. */
    public record Preferencias(String momento, String sabor, int energia, int hambre, String compania) {
    }

    public record Resultado(String titulo, List<Plato> bebidas, List<Plato> comidas, List<Plato> compartir) {
    }

    private static final int TOP = 4;

    private final PlatoDAO platoDAO = new PlatoDAO();

    public Resultado recomendar(Preferencias p) throws SQLException {
        return recomendar(p, platoDAO.listar());
    }

    /* Lógica pura, sin base de datos. */
    static Resultado recomendar(Preferencias p, List<Plato> menu) {
        List<Plato> bebidas = menu.stream().filter(x -> "bebida".equals(x.tipo()))
                .sorted(porPuntaje(x -> puntajeBebida(p, x))).limit(TOP).toList();
        List<Plato> comidas = menu.stream().filter(x -> !"bebida".equals(x.tipo()))
                .sorted(porPuntaje(x -> puntajeComida(p, x))).limit(TOP).toList();
        List<Plato> compartir = "solo".equals(p.compania()) ? List.of()
                : menu.stream().filter(x -> !"bebida".equals(x.tipo()) && x.compartir())
                .sorted(porPuntaje(x -> puntajeComida(p, x))).limit(TOP).toList();
        return new Resultado(titulo(p), bebidas, comidas, compartir);
    }

    private interface Puntaje {
        int de(Plato x);
    }

    private static Comparator<Plato> porPuntaje(Puntaje f) {
        return Comparator.comparingInt((Plato x) -> -f.de(x)).thenComparingInt(Plato::id);
    }

    private static int puntajeMomento(Preferencias p, Plato x, int acierto, int error) {
        if ("todo".equals(x.momento())) {
            return 1;
        }
        if ("todo".equals(p.momento())) {
            return 0;
        }
        return x.momento().equals(p.momento()) ? acierto : -error;
    }

    static int puntajeComida(Preferencias p, Plato x) {
        int puntos = puntajeMomento(p, x, 3, 4);
        if ("sorpresa".equals(p.sabor())) {
            puntos += 0;
        } else if (p.sabor().equals(x.perfil())) {
            puntos += 4;
        } else if ("neutro".equals(x.perfil())) {
            puntos += 1;
        } else {
            puntos -= 4;
        }
        puntos -= 2 * Math.abs(x.porte() - p.hambre());
        if (!"solo".equals(p.compania()) && x.compartir()) {
            puntos += 2;
        }
        return puntos;
    }

    static int puntajeBebida(Preferencias p, Plato x) {
        return puntajeMomento(p, x, 2, 3) - 3 * Math.abs(x.intensidad() - p.energia());
    }

    private static String titulo(Preferencias p) {
        String base = switch (p.momento()) {
            case "manana" -> "Combo Amanecer";
            case "tarde" -> "Combo Merienda";
            default -> "Combo Blossom";
        };
        String para = switch (p.compania()) {
            case "pareja" -> " para dos";
            case "grupo" -> " para la mesa";
            default -> "";
        };
        return base + para;
    }
}
