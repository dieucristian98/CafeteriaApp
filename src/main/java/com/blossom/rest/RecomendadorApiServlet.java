package com.blossom.rest;

import com.blossom.dao.PlatoDAO.Plato;
import com.blossom.service.RecomendadorService;
import com.blossom.service.RecomendadorService.Preferencias;
import com.blossom.service.RecomendadorService.Resultado;
import com.blossom.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

/* GET /api/recomendar?momento=&sabor=&energia=&hambre=&compania=  → combos sugeridos según las respuestas del quiz. */
@WebServlet("/api/recomendar")
public class RecomendadorApiServlet extends ApiServlet {

    private final RecomendadorService servicio = new RecomendadorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String momento = request.getParameter("momento");
        String sabor = request.getParameter("sabor");
        String compania = request.getParameter("compania");
        int energia = parametroEntero(request, "energia", -1);
        int hambre = parametroEntero(request, "hambre", -1);

        if (!Set.of("manana", "tarde", "todo").contains(String.valueOf(momento))
                || !Set.of("dulce", "salado", "sorpresa").contains(String.valueOf(sabor))
                || !Set.of("solo", "pareja", "grupo").contains(String.valueOf(compania))
                || energia < 0 || energia > 3 || hambre < 1 || hambre > 3) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Respondé todas las preguntas para ver tu combo.");
            return;
        }

        try {
            Resultado r = servicio.recomendar(new Preferencias(momento, sabor, energia, hambre, compania));
            responder(response, HttpServletResponse.SC_OK, Json.obj()
                    .add("titulo", r.titulo())
                    .add("bebidas", platos(r.bebidas()))
                    .add("comidas", platos(r.comidas()))
                    .add("compartir", platos(r.compartir())));
        } catch (SQLException e) {
            log("Error armando la recomendación", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No pudimos armar tu combo ahora. Probá de nuevo en un momento.");
        }
    }

    private static List<Object> platos(List<Plato> lista) {
        List<Object> salida = Json.lista();
        for (Plato p : lista) {
            salida.add(Json.obj()
                    .add("id", p.id())
                    .add("nombre", p.nombre())
                    .add("descripcion", p.descripcion())
                    .add("precio", p.precio())
                    .add("imagen", p.imagen()));
        }
        return salida;
    }
}
