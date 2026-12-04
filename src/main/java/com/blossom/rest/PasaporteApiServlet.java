package com.blossom.rest;

import com.blossom.dao.InscripcionDAO;
import com.blossom.dao.PasaporteDAO.Visita;
import com.blossom.dao.ReservaDAO;
import com.blossom.service.PasaporteService;
import com.blossom.service.PasaporteService.Insignia;
import com.blossom.service.PasaporteService.Pasaporte;
import com.blossom.util.Codigos;
import com.blossom.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/* POST /api/pasaporte {codigo, email}: devuelve el Pasaporte Blossom de esa persona. Para abrirlo hay que acreditar una reserva o
inscripción propia (código + email), igual que en "Mi reserva", así nadie curiosea el pasaporte de otro solo con adivinar un email. */
@WebServlet("/api/pasaporte")
public class PasaporteApiServlet extends ApiServlet {

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final PasaporteService pasaporteService = new PasaporteService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> body = leerJson(request);
        String codigo = body == null ? null : texto(body, "codigo");
        String email = body == null ? null : texto(body, "email");
        if (codigo == null || email == null || !EMAIL_REGEX.matcher(email).matches()) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Ingresá el código de alguna de tus reservas y tu email.");
            return;
        }
        codigo = Codigos.normalizar(codigo);

        try {
            String nombre;
            if (codigo.startsWith("EVT-")) {
                var i = inscripcionDAO.buscarPorCodigoYEmail(codigo, email);
                nombre = i == null ? null : i.getNombre();
            } else {
                var r = reservaDAO.buscarPorCodigoYEmail(codigo, email);
                nombre = r == null ? null : r.getNombre();
            }
            if (nombre == null) {
                error(response, HttpServletResponse.SC_NOT_FOUND, "No encontramos ninguna reserva con ese código y email.");
                return;
            }

            Pasaporte p = pasaporteService.obtener(email);
            List<Object> visitas = Json.lista();
            for (Visita v : p.visitas()) {
                visitas.add(Json.obj()
                        .add("tipo", v.tipo())
                        .add("titulo", v.titulo() == null ? "Mesa en Blossom" : v.titulo())
                        .add("fecha", v.fecha().toString())
                        .add("hora", v.hora().toString())
                        .add("personas", v.personas()));
            }
            List<Object> insignias = Json.lista();
            for (Insignia in : p.insignias()) {
                insignias.add(Json.obj().add("id", in.id()).add("nombre", in.nombre())
                        .add("descripcion", in.descripcion()).add("ganada", in.ganada()));
            }
            responder(response, HttpServletResponse.SC_OK, Json.obj()
                    .add("ok", true)
                    .add("nombre", nombre)
                    .add("sellos", p.sellos())
                    .add("nivel", p.nivel())
                    .add("sellosPorPremio", PasaporteService.SELLOS_POR_PREMIO)
                    .add("sellosEnCiclo", p.sellosEnCiclo())
                    .add("premiosDisponibles", p.premiosDisponibles())
                    .add("premiosCanjeados", p.premiosCanjeados())
                    .add("visitas", visitas)
                    .add("insignias", insignias));
        } catch (SQLException e) {
            log("Error armando el pasaporte", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No pudimos abrir tu pasaporte. Intentá de nuevo en un momento.");
        }
    }
}
