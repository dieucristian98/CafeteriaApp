package com.blossom.admin;

import com.blossom.dao.CierreDAO;
import com.blossom.util.AgendaConfig;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Días cerrados de la agenda (feriados, vacaciones). Mientras un día esté acá, la web no deja reservar mesa ese día.
@WebServlet("/admin/cierres")
public class AdminCierresServlet extends HttpServlet {

    @Inject
    private CierreDAO cierreDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("cierres", cierreDAO.listarDesde(AgendaConfig.hoy()));
        } catch (SQLException e) {
            request.setAttribute("error", "No se pudieron cargar los días cerrados.");
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/cierres.jsp");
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
            LocalDate fecha = LocalDate.parse(request.getParameter("fecha"));
            if ("eliminar".equals(request.getParameter("accion"))) {
                cierreDAO.eliminar(fecha);
            } else {
                String motivo = request.getParameter("motivo");
                if (motivo == null || motivo.isBlank()) {
                    motivo = "Cerrado";
                }
                cierreDAO.guardar(fecha, motivo.trim().length() > 120 ? motivo.trim().substring(0, 120) : motivo.trim());
            }
        } catch (DateTimeParseException | NullPointerException | SQLException e) {
            request.getSession().setAttribute("flashError", "No se pudo guardar el día cerrado. Revisá la fecha.");
        }

        response.sendRedirect(request.getContextPath() + "/admin/cierres");
    }
}
