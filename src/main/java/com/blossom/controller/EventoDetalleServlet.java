package com.blossom.controller;

import com.blossom.dao.EventoDAO;
import com.blossom.model.Evento;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

// Controlador de la página de detalle de un evento en especifico
@WebServlet("/eventos/*")
public class EventoDetalleServlet extends HttpServlet {

    @Inject
    private EventoDAO eventoDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Evento evento = eventoDAO.obtenerPorId(id);
            if (evento == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("evento", evento);
        } catch (SQLException e) {
            request.setAttribute("errorEventos", "No se pudo cargar el evento en este momento.");
        }

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/evento-detalle.jsp");
        rd.forward(request, response);
    }

    private Integer extraerId(String pathInfo) {
        if (pathInfo == null || pathInfo.length() < 2) {
            return null;
        }
        try {
            return Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}