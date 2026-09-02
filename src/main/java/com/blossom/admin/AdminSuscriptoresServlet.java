package com.blossom.admin;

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

@WebServlet("/admin/suscriptores")
public class AdminSuscriptoresServlet extends HttpServlet {

    @Inject
    private SuscriptorDAO suscriptorDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("suscriptores", suscriptorDAO.listarTodos());
        } catch (SQLException e) {
            request.setAttribute("error", "No se pudieron cargar los suscriptores.");
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/suscriptores.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AdminCsrf.esValido(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token de seguridad inválido.");
            return;
        }
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            suscriptorDAO.eliminar(id);
        } catch (NumberFormatException | SQLException e) {
            request.getSession().setAttribute("flashError", "No se pudo dar de baja al suscriptor.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/suscriptores");
    }
}