package com.blossom.admin;

import com.blossom.dao.AdminUsuarioDAO;
import com.blossom.model.AdminUsuario;
import com.blossom.security.PasswordUtil;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    @Inject
    private AdminUsuarioDAO adminUsuarioDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(AdminAuthFilter.SESSION_ATTR) != null) {
            response.sendRedirect(request.getContextPath() + "/admin");
            return;
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/login.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String usuario = request.getParameter("usuario");
        String password = request.getParameter("password");

        try {
            AdminUsuario admin = (usuario == null) ? null : adminUsuarioDAO.buscarPorUsuario(usuario.trim());
            if (admin != null && PasswordUtil.coincide(password, admin.getPasswordHash())) {
                HttpSession session = request.getSession(true);
                session.setAttribute(AdminAuthFilter.SESSION_ATTR, admin.getUsuario());
                response.sendRedirect(request.getContextPath() + "/admin");
                return;
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Ocurrió un error al validar tus credenciales. Probá de nuevo.");
            RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/login.jsp");
            rd.forward(request, response);
            return;
        }

        request.setAttribute("error", "Usuario o contraseña incorrectos.");
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/login.jsp");
        rd.forward(request, response);
    }
}