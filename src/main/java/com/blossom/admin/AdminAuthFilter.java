package com.blossom.admin;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

// Con el fin de proteger todo el panel admin.
@WebFilter("/admin/*")
public class AdminAuthFilter extends HttpFilter {

    public static final String SESSION_ATTR = "adminUsuario";

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean esLogin = path.equals("/admin/login");

        HttpSession session = request.getSession(false);
        boolean logueado = session != null && session.getAttribute(SESSION_ATTR) != null;

        if (esLogin || logueado) {
            chain.doFilter(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/login");
        }
    }
}
