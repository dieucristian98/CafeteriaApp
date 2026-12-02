package com.blossom.rest;

import com.blossom.dao.EventoDAO;
import com.blossom.dao.InscripcionDAO;
import com.blossom.model.Evento;
import com.blossom.model.Inscripcion;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;
import com.blossom.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* API del calendario de eventos:
   GET  /api/eventos?desde=AAAA-MM-DD&hasta=AAAA-MM-DD   eventos del rango, con cupos
   POST /api/eventos/{id}/inscripciones                  inscripción (o lista de espera si está completo) */
@WebServlet("/api/eventos/*")
public class EventosApiServlet extends ApiServlet {

    private static final int MAX_LUGARES_POR_INSCRIPCION = 6;
    private static final Pattern RUTA_INSCRIPCION = Pattern.compile("^/(\\d{1,9})/inscripciones$");

    private final EventoDAO eventoDAO = new EventoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String ruta = subruta(request);
        if (!ruta.isEmpty() && !ruta.equals("/")) {
            error(response, HttpServletResponse.SC_NOT_FOUND, "Recurso no encontrado.");
            return;
        }

        LocalDate desde;
        LocalDate hasta;
        try {
            desde = LocalDate.parse(request.getParameter("desde"));
            hasta = LocalDate.parse(request.getParameter("hasta"));
        } catch (DateTimeParseException | NullPointerException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Los parámetros desde y hasta deben tener el formato AAAA-MM-DD.");
            return;
        }
        if (hasta.isBefore(desde) || desde.plusDays(100).isBefore(hasta)) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El rango de fechas no es válido.");
            return;
        }

        try {
            List<Object> lista = Json.lista();
            for (Evento e : eventoDAO.listarEntre(desde, hasta)) {
                lista.add(Json.obj()
                        .add("id", e.getId())
                        .add("titulo", e.getTitulo())
                        .add("descripcion", e.getDescripcion() == null ? "" : e.getDescripcion())
                        .add("fecha", e.getFecha().toString())
                        .add("hora", e.getHoraTexto())
                        .add("imagen", e.getImagen())
                        .add("cupos", e.getCupos())
                        .add("disponibles", e.getDisponibles())
                        .add("enEspera", e.getEnEspera()));
            }
            responder(response, HttpServletResponse.SC_OK,
                    Json.obj().add("hoy", AgendaConfig.hoy().toString()).add("eventos", lista));
        } catch (SQLException ex) {
            log("Error listando eventos", ex);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No pudimos cargar los eventos en este momento.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Matcher m = RUTA_INSCRIPCION.matcher(subruta(request));
        if (!m.matches()) {
            error(response, HttpServletResponse.SC_NOT_FOUND, "Recurso no encontrado.");
            return;
        }
        int eventoId = Integer.parseInt(m.group(1));

        Map<String, Object> body = leerJson(request);
        String nombre = body == null ? null : texto(body, "nombre");
        String email = body == null ? null : texto(body, "email");
        int lugares = body == null ? 0 : entero(body, "lugares", 0);

        if (nombre == null || nombre.length() > 150 || email == null || !EMAIL_REGEX.matcher(email).matches()
                || lugares < 1 || lugares > MAX_LUGARES_POR_INSCRIPCION) {
            error(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Revisá los datos: nombre, email y entre 1 y " + MAX_LUGARES_POR_INSCRIPCION + " lugares.");
            return;
        }
        String telefono = texto(body, "telefono");
        if (telefono != null && telefono.length() > 50) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El teléfono es demasiado largo.");
            return;
        }

        try {
            Inscripcion i = inscripcionDAO.inscribir(eventoId, nombre, email, telefono, lugares);
            boolean enEspera = Inscripcion.ESPERA.equals(i.getEstado());
            responder(response, HttpServletResponse.SC_CREATED, Json.obj()
                    .add("ok", true)
                    .add("estado", i.getEstado())
                    .add("codigo", i.getCodigo())
                    .add("mensaje", enEspera
                            ? "El evento está completo, pero te anotamos en la lista de espera. Si se libera un lugar te confirmamos automáticamente."
                            : "¡Lugar reservado, " + i.getNombre() + "! Te esperamos."));
        } catch (AgendaException e) {
            error(response, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (SQLException e) {
            log("Error registrando la inscripción", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No pudimos registrar tu inscripción. Intentá nuevamente más tarde.");
        }
    }
}
