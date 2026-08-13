package com.blossom.security;

import jakarta.json.Json;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.UUID;

/* Protección CSRF con la técnica de token, es decir, se genera un token por sesión y lo pasa como atributo para que los
JSP lo manden en los formularios o los fetch(). Si entra un POST a /api/*, se revisa que el header X-CSRF-TOKEN sea igual al
de la sesión. Si no matchea, rebota la petición ahí nomás. */
@WebFilter("/*")
public class CsrfTokenFilter extends HttpFilter {

  public static final String SESSION_ATTR = "csrfToken";
  public static final String HEADER_NAME = "X-CSRF-TOKEN";

  @Override
  protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
          throws IOException, ServletException {

    HttpSession session = request.getSession(true);

    /* Hacemos que la codificación UTF-8 se aplique a todas las peticiones y respuestas, si no hacemos esto, van a haber problemas de acentuación. */

    request.setCharacterEncoding("UTF-8");
    response.setCharacterEncoding("UTF-8");

    String token = (String) session.getAttribute(SESSION_ATTR);
    if (token == null) {
      token = UUID.randomUUID().toString();
      session.setAttribute(SESSION_ATTR, token);
    }
    request.setAttribute(SESSION_ATTR, token);

    String path = request.getRequestURI().substring(request.getContextPath().length());
    boolean esLlamadaApi = path.startsWith("/api/");
    boolean esMutacion = "POST".equalsIgnoreCase(request.getMethod())
            || "PUT".equalsIgnoreCase(request.getMethod())
            || "DELETE".equalsIgnoreCase(request.getMethod());

    if (esLlamadaApi && esMutacion) {
      String headerToken = request.getHeader(HEADER_NAME);
      if (headerToken == null || !headerToken.equals(token)) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                Json.createObjectBuilder()
                        .add("ok", false)
                        .add("mensaje", "Token CSRF inválido o ausente. Recargá la página e intentá de nuevo.")
                        .build()
                        .toString());
        return;
      }
    }

    chain.doFilter(request, response);
  }
}