package com.blossom.admin;

import com.blossom.dao.ReservaDAO;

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

// ABM de reservas desde el panel admin
@WebServlet("/admin/reservas")
public class AdminReservasServlet extends HttpServlet {

    private static final Set<String> ESTADOS_VALIDOS = Set.of("pendiente", "confirmada", "cancelada");

    @Inject
    private ReservaDAO reservaDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("reservas", reservaDAO.listarTodas());
        } catch (SQLException e) {
            request.setAttribute("error", "No se pudieron cargar las reservas.");
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/reservas.jsp");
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
        String idParam = request.getParameter("id");

        try {
            int id = Integer.parseInt(idParam);
            if ("eliminar".equals(accion)) {
                reservaDAO.eliminar(id);
            } else if ("cambiarEstado".equals(accion)) {
                String estado = request.getParameter("estado");
                if (ESTADOS_VALIDOS.contains(estado)) {
                    reservaDAO.actualizarEstado(id, estado);
                }
            }
        } catch (NumberFormatException | SQLException e) {
            request.getSession().setAttribute("flashError", "No se pudo completar la operación.");
        }

        response.sendRedirect(request.getContextPath() + "/admin/reservas");
    }
}