package com.blossom.rest;

import com.blossom.model.Reserva;
import com.blossom.service.AgendaService;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;
import com.blossom.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/* API de la agenda de reservas de mesa:
   GET  /api/reservas/config          parámetros de la agenda
   GET  /api/reservas/disponibilidad  estado de cada día de un mes
   GET  /api/reservas/horarios        franjas libres de un día
   POST /api/reservas                 alta de la reserva */
@WebServlet("/api/reservas/*")
public class ReservasApiServlet extends ApiServlet {

    private final AgendaService agenda = new AgendaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        switch (subruta(request)) {
            case "/config" -> config(response);
            case "/disponibilidad" -> disponibilidad(request, response);
            case "/horarios" -> horarios(request, response);
            default -> error(response, HttpServletResponse.SC_NOT_FOUND, "Recurso no encontrado.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String ruta = subruta(request);
        if (!ruta.isEmpty() && !ruta.equals("/")) {
            error(response, HttpServletResponse.SC_NOT_FOUND, "Recurso no encontrado.");
            return;
        }
        crear(request, response);
    }

    private void config(HttpServletResponse response) throws IOException {
        responder(response, HttpServletResponse.SC_OK, Json.obj()
                .add("maxPersonas", AgendaConfig.MAX_PERSONAS_RESERVA)
                .add("capacidadPorFranja", AgendaConfig.CAPACIDAD_POR_FRANJA)
                .add("diasAdelante", AgendaConfig.DIAS_ADELANTE)
                .add("hoy", AgendaConfig.hoy().toString())
                .add("apertura", AgendaConfig.APERTURA.toString())
                .add("cierre", AgendaConfig.CIERRE.toString()));
    }

    private void disponibilidad(HttpServletRequest request, HttpServletResponse response) throws IOException {
        YearMonth ym;
        try {
            ym = YearMonth.parse(request.getParameter("mes"));
        } catch (DateTimeParseException | NullPointerException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El mes debe tener el formato AAAA-MM.");
            return;
        }
        int personas = parametroEntero(request, "personas", 1);

        try {
            List<Object> dias = Json.lista();
            for (AgendaService.Dia d : agenda.diasDelMes(ym, personas)) {
                Json.Obj o = Json.obj().add("fecha", d.fecha().toString()).add("estado", d.estado());
                if (d.motivo() != null) {
                    o.add("motivo", d.motivo());
                }
                dias.add(o);
            }
            responder(response, HttpServletResponse.SC_OK, Json.obj().add("mes", ym.toString()).add("dias", dias));
        } catch (SQLException e) {
            log("Error consultando la disponibilidad", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No pudimos consultar la agenda. Intentá de nuevo en un momento.");
        }
    }

    private void horarios(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(request.getParameter("fecha"));
        } catch (DateTimeParseException | NullPointerException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "La fecha no es válida.");
            return;
        }
        int personas = parametroEntero(request, "personas", 1);

        try {
            AgendaService.HorariosDia h = agenda.horariosDelDia(fecha, personas);
            List<Object> franjas = Json.lista();
            for (AgendaService.Franja f : h.franjas()) {
                franjas.add(Json.obj().add("hora", f.hora().toString()).add("libres", f.libres()).add("estado", f.estado()));
            }
            Json.Obj o = Json.obj().add("fecha", h.fecha().toString()).add("estado", h.estadoDia()).add("franjas", franjas);
            if (h.motivo() != null) {
                o.add("motivo", h.motivo());
            }
            responder(response, HttpServletResponse.SC_OK, o);
        } catch (SQLException e) {
            log("Error consultando los horarios", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No pudimos consultar los horarios. Intentá de nuevo en un momento.");
        }
    }

    private void crear(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> body = leerJson(request);
        String nombre = body == null ? null : texto(body, "nombre");
        String email = body == null ? null : texto(body, "email");
        String fechaTxt = body == null ? null : texto(body, "fecha");
        String horaTxt = body == null ? null : texto(body, "hora");
        int personas = body == null ? 0 : entero(body, "personas", 0);

        if (nombre == null || nombre.length() > 150 || email == null || !EMAIL_REGEX.matcher(email).matches()
                || fechaTxt == null || horaTxt == null || personas < 1) {
            error(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Revisá los datos: nombre, email, día, horario y cantidad de personas son obligatorios.");
            return;
        }

        LocalDate fecha;
        LocalTime hora;
        try {
            fecha = LocalDate.parse(fechaTxt);
            hora = LocalTime.parse(horaTxt);
        } catch (DateTimeParseException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El día o el horario elegido no es válido.");
            return;
        }

        String telefono = texto(body, "telefono");
        String mensaje = texto(body, "mensaje");
        if ((telefono != null && telefono.length() > 50) || (mensaje != null && mensaje.length() > 500)) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El teléfono o el mensaje son demasiado largos.");
            return;
        }

        try {
            Reserva r = agenda.reservar(nombre, email, telefono, fecha, hora, personas, mensaje);
            responder(response, HttpServletResponse.SC_CREATED, Json.obj()
                    .add("ok", true)
                    .add("mensaje", "¡Listo, " + r.getNombre() + "! Tu mesa está reservada.")
                    .add("codigo", r.getCodigo())
                    .add("fecha", r.getFecha().toString())
                    .add("hora", r.getHora().toString())
                    .add("personas", r.getPersonas()));
        } catch (AgendaException e) {
            error(response, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (SQLException e) {
            log("Error guardando la reserva", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrió un error al guardar tu reserva. Intentá nuevamente más tarde.");
        }
    }
}
