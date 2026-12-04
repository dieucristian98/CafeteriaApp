package com.blossom.admin;

import com.blossom.dao.CheckinDAO;
import com.blossom.dao.CheckinDAO.Registro;
import com.blossom.service.PasaporteService;
import com.blossom.service.PasaporteService.Pasaporte;
import com.blossom.util.AgendaException;
import com.blossom.util.Codigos;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/* Check-in en el local. El QR de cada cliente abre esta página con el código ya cargado (/admin/checkin?codigo=BLS-XXXXXX): se ve
quién es y se confirma con un botón. También se puede escribir el código a mano o tocar a la persona en la lista de hoy.
GET nunca modifica nada; registrar asistencia y canjear premios son POST con token CSRF. */
@WebServlet("/admin/checkin")
public class AdminCheckinServlet extends HttpServlet {

    private final CheckinDAO checkinDAO = new CheckinDAO();
    private final PasaporteService pasaporteService = new PasaporteService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = Codigos.normalizar(request.getParameter("codigo"));
        try {
            if (!codigo.isEmpty()) {
                Registro r = checkinDAO.consultar(codigo);
                if (r == null) {
                    request.setAttribute("error", "No encontramos ninguna reserva ni inscripción con el código " + codigo + ".");
                } else {
                    request.setAttribute("consulta", r);
                    Pasaporte p = pasaporteService.obtener(r.email());
                    /* Un Map para que la página lo lea fácil (EL no lee los métodos de un record). */
                    request.setAttribute("pasaporteConsulta", Map.of("sellos", p.sellos(), "nivel", p.nivel(),
                            "premiosDisponibles", p.premiosDisponibles()));
                }
                request.setAttribute("codigo", codigo);
            }
            request.setAttribute("deHoy", checkinDAO.deHoy());
        } catch (SQLException e) {
            request.setAttribute("error", "No se pudo consultar la base de datos.");
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/checkin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AdminCsrf.esValido(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token de seguridad inválido.");
            return;
        }

        HttpSession session = request.getSession();
        String accion = request.getParameter("accion");
        String redireccion = request.getContextPath() + "/admin/checkin";

        try {
            if ("registrar".equals(accion)) {
                Registro antes = checkinDAO.consultar(request.getParameter("codigo"));
                boolean yaEstaba = antes != null && antes.asistioEn() != null;
                Registro r = checkinDAO.registrar(request.getParameter("codigo"));
                Pasaporte p = pasaporteService.obtener(r.email());
                if (yaEstaba) {
                    session.setAttribute("flashInfo", r.nombre() + " ya tenía la asistencia registrada a las " + r.getAsistioTexto() + ".");
                } else {
                    String premio = p.premiosDisponibles() > 0
                            ? " ¡Tiene " + p.premiosDisponibles() + (p.premiosDisponibles() == 1 ? " postre gratis" : " postres gratis") + " para canjear!"
                            : "";
                    session.setAttribute("flashOk", "Asistencia registrada: " + r.nombre() + " (" + r.detalle() + "). Lleva "
                            + p.sellos() + (p.sellos() == 1 ? " sello." : " sellos.") + premio);
                }
                if (p.premiosDisponibles() > 0) {
                    session.setAttribute("canjeEmail", r.email());
                    session.setAttribute("canjeNombre", r.nombre());
                } else {
                    session.removeAttribute("canjeEmail");
                }
            } else if ("canjear".equals(accion)) {
                String email = request.getParameter("email");
                if (email == null || email.isBlank()) {
                    throw new AgendaException("Falta el email de la persona.");
                }
                pasaporteService.canjear(email);
                session.removeAttribute("canjeEmail");
                session.setAttribute("flashOk", "Premio entregado. ¡Que lo disfrute!");
            }
        } catch (AgendaException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            session.setAttribute("flashError", "No se pudo completar la operación.");
        }
        response.sendRedirect(redireccion);
    }
}
