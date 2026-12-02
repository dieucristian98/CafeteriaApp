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
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;
import com.blossom.util.AgendaConfig;

// Controlador que maneja la URL de eventos y novedades.
@WebServlet("/eventos")
public class EventosServlet extends HttpServlet {

    @Inject
    private EventoDAO eventoDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            /* La grilla del calendario pide sus eventos por la API; acá solo se arma el listado de los próximos. */
            LocalDate hoy = AgendaConfig.hoy();
            List<Evento> proximos = eventoDAO.listarTodos().stream()
                    .filter(e -> !e.getFecha().toLocalDate().isBefore(hoy))
                    .collect(Collectors.toList());
            request.setAttribute("eventos", proximos);
        } catch (SQLException e) {
            request.setAttribute("errorEventos", "No se pudieron cargar los eventos en este momento.");
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/eventos.jsp");
        rd.forward(request, response);
    }
}