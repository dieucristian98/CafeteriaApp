package com.blossom.rest;

import com.blossom.dao.InscripcionDAO;
import com.blossom.dao.ReservaDAO;
import com.blossom.model.Inscripcion;
import com.blossom.model.Reserva;
import com.blossom.util.AgendaException;
import com.blossom.util.Codigos;
import com.blossom.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/* Autogestión: cualquier persona puede consultar o cancelar su reserva de mesa (código BLS-...) o su inscripción a un evento
(código EVT-...) con el código y el email con que la hizo. Se usa POST para que el email no viaje en la URL.
   POST /api/mi-reserva/buscar
   POST /api/mi-reserva/cancelar */
@WebServlet("/api/mi-reserva/*")
public class MiReservaApiServlet extends ApiServlet {

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String ruta = subruta(request);
        if (!ruta.equals("/buscar") && !ruta.equals("/cancelar")) {
            error(response, HttpServletResponse.SC_NOT_FOUND, "Recurso no encontrado.");
            return;
        }

        Map<String, Object> body = leerJson(request);
        String codigo = body == null ? null : texto(body, "codigo");
        String email = body == null ? null : texto(body, "email");
        if (codigo == null || email == null) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Ingresá el código y el email de tu reserva.");
            return;
        }
        codigo = Codigos.normalizar(codigo);

        if (ruta.equals("/buscar")) {
            buscar(response, codigo, email);
        } else {
            cancelar(response, codigo, email);
        }
    }

    private void buscar(HttpServletResponse response, String codigo, String email) throws IOException {
        try {
            if (codigo.startsWith("EVT-")) {
                Inscripcion i = inscripcionDAO.buscarPorCodigoYEmail(codigo, email);
                if (i != null) {
                    responder(response, HttpServletResponse.SC_OK, Json.obj()
                            .add("ok", true)
                            .add("tipo", "evento")
                            .add("codigo", i.getCodigo())
                            .add("titulo", i.getEventoTitulo())
                            .add("nombre", i.getNombre())
                            .add("lugares", i.getLugares())
                            .add("estado", i.getEstado()));
                    return;
                }
            } else {
                Reserva r = reservaDAO.buscarPorCodigoYEmail(codigo, email);
                if (r != null) {
                    responder(response, HttpServletResponse.SC_OK, Json.obj()
                            .add("ok", true)
                            .add("tipo", "mesa")
                            .add("codigo", r.getCodigo())
                            .add("nombre", r.getNombre())
                            .add("fecha", r.getFecha().toString())
                            .add("hora", r.getHora().toString())
                            .add("personas", r.getPersonas())
                            .add("estado", r.getEstado()));
                    return;
                }
            }
            error(response, HttpServletResponse.SC_NOT_FOUND, "No encontramos ninguna reserva con ese código y email.");
        } catch (SQLException e) {
            log("Error buscando la reserva", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No pudimos consultar tu reserva. Intentá de nuevo en un momento.");
        }
    }

    private void cancelar(HttpServletResponse response, String codigo, String email) throws IOException {
        try {
            if (codigo.startsWith("EVT-")) {
                inscripcionDAO.cancelarPorCliente(codigo, email);
            } else {
                reservaDAO.cancelarPorCliente(codigo, email);
            }
            responder(response, HttpServletResponse.SC_OK,
                    Json.obj().add("ok", true).add("mensaje", "Tu reserva fue cancelada. ¡Gracias por avisarnos!"));
        } catch (AgendaException e) {
            error(response, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (SQLException e) {
            log("Error cancelando la reserva", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No pudimos cancelar tu reserva. Intentá de nuevo en un momento.");
        }
    }
}
