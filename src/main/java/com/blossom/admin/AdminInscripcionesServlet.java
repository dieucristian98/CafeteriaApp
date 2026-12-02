package com.blossom.admin;

import com.blossom.dao.EventoDAO;
import com.blossom.dao.InscripcionDAO;
import com.blossom.model.Evento;
import com.blossom.model.Inscripcion;
import com.blossom.util.AgendaException;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

// Inscripciones de un evento desde el panel admin: confirmar, pasar a espera, cancelar o eliminar. Al liberar lugar se promueve la lista de espera.
@WebServlet("/admin/inscripciones")
public class AdminInscripcionesServlet extends HttpServlet {

    private static final Set<String> ESTADOS_VALIDOS = Set.of(Inscripcion.CONFIRMADA, Inscripcion.ESPERA, Inscripcion.CANCELADA);

    @Inject
    private InscripcionDAO inscripcionDAO;
    @Inject
    private EventoDAO eventoDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int eventoId = Integer.parseInt(request.getParameter("evento"));
            Evento evento = eventoDAO.obtenerPorId(eventoId);
            if (evento == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("evento", evento);
            request.setAttribute("inscripciones", inscripcionDAO.listarPorEvento(eventoId));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        } catch (SQLException e) {
            request.setAttribute("error", "No se pudieron cargar las inscripciones.");
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/inscripciones.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!AdminCsrf.esValido(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token de seguridad inválido.");
            return;
        }

        String eventoParam = request.getParameter("evento");
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String accion = request.getParameter("accion");
            if ("eliminar".equals(accion)) {
                inscripcionDAO.eliminar(id);
            } else if ("cambiarEstado".equals(accion)) {
                String estado = request.getParameter("estado");
                if (ESTADOS_VALIDOS.contains(estado)) {
                    inscripcionDAO.cambiarEstado(id, estado);
                }
            }
        } catch (AgendaException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
        } catch (NumberFormatException | SQLException e) {
            request.getSession().setAttribute("flashError", "No se pudo completar la operación.");
        }

        String destino = eventoParam != null && eventoParam.matches("\\d+")
                ? "/admin/inscripciones?evento=" + eventoParam : "/admin/eventos";
        response.sendRedirect(request.getContextPath() + destino);
    }
}
