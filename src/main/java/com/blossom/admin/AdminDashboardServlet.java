package com.blossom.admin;

import com.blossom.dao.EventoDAO;
import com.blossom.dao.MenuDAO;
import com.blossom.dao.ReservaDAO;
import com.blossom.dao.SuscriptorDAO;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin")
public class AdminDashboardServlet extends HttpServlet {

    @Inject
    private ReservaDAO reservaDAO;
    @Inject
    private SuscriptorDAO suscriptorDAO;
    @Inject
    private MenuDAO menuDAO;
    @Inject
    private EventoDAO eventoDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long pendientes = reservaDAO.listarTodas().stream()
                    .filter(r -> "pendiente".equals(r.getEstado())).count();
            request.setAttribute("totalReservasPendientes", pendientes);
            request.setAttribute("totalSuscriptores", suscriptorDAO.listarTodos().size());
            request.setAttribute("totalMenuItems", menuDAO.listarTodos().size());
            request.setAttribute("totalEventos", eventoDAO.listarTodos().size());
        } catch (SQLException e) {
            request.setAttribute("errorPanel", "No se pudieron cargar las estadísticas.");
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp");
        rd.forward(request, response);
    }
}