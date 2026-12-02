package com.blossom.admin;

import com.blossom.dao.EventoDAO;
import com.blossom.model.Evento;
import com.blossom.util.FileStorage;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;

@WebServlet("/admin/eventos")
@MultipartConfig(maxFileSize = 1024 * 1024 * 5)
public class AdminEventosServlet extends HttpServlet {

    @Inject
    private EventoDAO eventoDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        try {
            if ("nuevo".equals(accion) || "editar".equals(accion)) {
                if ("editar".equals(accion)) {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Evento evento = eventoDAO.obtenerPorId(id);
                    if (evento == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                    request.setAttribute("evento", evento);
                }
                RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/eventos-form.jsp");
                rd.forward(request, response);
                return;
            }

            request.setAttribute("eventos", eventoDAO.listarTodos());
        } catch (SQLException | NumberFormatException e) {
            request.setAttribute("error", "No se pudieron cargar los eventos.");
        }

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/eventos.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!AdminCsrf.esValido(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token de seguridad inválido.");
            return;
        }

        String accion = request.getParameter("accion");
        try {
            if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String imagenBorrada = eventoDAO.eliminar(id);
                FileStorage.eliminarSiEsSubida(imagenBorrada);
            } else if ("guardar".equals(accion)) {
                guardarEvento(request);
            }
        } catch (SQLException | IllegalArgumentException e) {
            request.getSession().setAttribute("flashError", "No se pudo guardar el evento. Revisá los datos.");
        }

        response.sendRedirect(request.getContextPath() + "/admin/eventos");
    }

    private void guardarEvento(HttpServletRequest request) throws SQLException, IOException, ServletException {
        String idParam = request.getParameter("id");
        Evento evento = new Evento();
        if (idParam != null && !idParam.isBlank()) {
            evento.setId(Integer.parseInt(idParam));
        }
        evento.setTitulo(request.getParameter("titulo"));
        evento.setDescripcion(request.getParameter("descripcion"));
        evento.setFecha(Date.valueOf(request.getParameter("fecha")));
        evento.setHora(Time.valueOf(request.getParameter("hora") + ":00"));
        int cupos = Integer.parseInt(request.getParameter("cupos"));
        if (cupos < 0) {
            throw new IllegalArgumentException("Los cupos no pueden ser negativos");
        }
        evento.setCupos(cupos);

        Part imagenPart = request.getPart("imagen");
        String nuevaImagen = FileStorage.guardar(imagenPart);

        if (evento.getId() == null) {
            evento.setImagen(nuevaImagen != null ? nuevaImagen : "img/evento-cata.svg");
            eventoDAO.crear(evento);
        } else {
            Evento existente = eventoDAO.obtenerPorId(evento.getId());
            String imagenFinal = nuevaImagen != null ? nuevaImagen
                    : (existente != null ? existente.getImagen() : "img/evento-cata.svg");
            evento.setImagen(imagenFinal);
            eventoDAO.actualizar(evento);
            if (nuevaImagen != null && existente != null) {
                FileStorage.eliminarSiEsSubida(existente.getImagen());
            }
        }
    }
}