package com.blossom.admin;

import com.blossom.dao.EventoDAO;
import com.blossom.dao.MenuDAO;
import com.blossom.dao.ReservaDAO;
import com.blossom.dao.SuscriptorDAO;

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

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final SuscriptorDAO suscriptorDAO = new SuscriptorDAO();
    private final MenuDAO menuDAO = new MenuDAO();
    private final EventoDAO eventoDAO = new EventoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("totalReservasProximas", reservaDAO.contarProximasConfirmadas());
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