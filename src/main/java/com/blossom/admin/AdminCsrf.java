package com.blossom.admin;

import com.blossom.security.CsrfTokenFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

// Acá reutilizamos el mismo token de sesión, pero lo leemos de un campo hidden del formulario.
public final class AdminCsrf {

    private AdminCsrf() {
    }

    public static boolean esValido(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String tokenSesion = (String) session.getAttribute(CsrfTokenFilter.SESSION_ATTR);
        String tokenForm = request.getParameter("csrfToken");
        return tokenSesion != null && tokenSesion.equals(tokenForm);
    }
}