package com.blossom.rest;

import com.blossom.dao.SuscriptorDAO;
import com.blossom.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/* POST /api/newsletter: suscripción al newsletter. */
@WebServlet("/api/newsletter")
public class NewsletterApiServlet extends ApiServlet {

    private final SuscriptorDAO suscriptorDAO = new SuscriptorDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> body = leerJson(request);
        String email = body == null ? null : texto(body, "email");
        if (email == null || email.length() > 150 || !EMAIL_REGEX.matcher(email).matches()) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Ingresá un email válido para suscribirte.");
            return;
        }

        try {
            suscriptorDAO.guardar(email);
        } catch (SQLException e) {
            log("Error guardando el suscriptor", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No pudimos completar la suscripción. Probá de nuevo más tarde.");
            return;
        }
        responder(response, HttpServletResponse.SC_OK,
                Json.obj().add("ok", true).add("mensaje", "¡Listo! Ya estás suscripto a las novedades de Blossom."));
    }
}
