package com.blossom.rest;

import com.blossom.util.Json;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

/* Base de los endpoints JSON de /api/*: lectura del cuerpo, respuestas con el mismo formato y utilidades para validar. */
public abstract class ApiServlet extends HttpServlet {

    protected static final Pattern EMAIL_REGEX = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final int MAX_CUERPO = 16 * 1024;

    /* Lee el cuerpo como objeto JSON (máximo 16 KB). Devuelve null si no es un JSON válido. */
    protected Map<String, Object> leerJson(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[2048];
        try (BufferedReader r = request.getReader()) {
            int n;
            while ((n = r.read(buf)) != -1) {
                sb.append(buf, 0, n);
                if (sb.length() > MAX_CUERPO) {
                    return null;
                }
            }
        }
        try {
            return Json.leerObjeto(sb.toString());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    protected void responder(HttpServletResponse response, int status, Object cuerpo) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(Json.escribir(cuerpo));
    }

    protected void error(HttpServletResponse response, int status, String mensaje) throws IOException {
        responder(response, status, Json.obj().add("ok", false).add("mensaje", mensaje));
    }

    /* Texto recortado, o null si falta o está vacío. */
    protected static String texto(Map<String, Object> m, String clave) {
        Object v = m.get(clave);
        if (v == null) {
            return null;
        }
        String t = v.toString().trim();
        return t.isEmpty() ? null : t;
    }

    protected static int entero(Map<String, Object> m, String clave, int defecto) {
        Object v = m.get(clave);
        if (v instanceof Number n) {
            return n.intValue();
        }
        if (v instanceof String s) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException e) {
                return defecto;
            }
        }
        return defecto;
    }

    /* Parámetro de la URL como entero; si falta o no es número, devuelve el valor por defecto. */
    protected static int parametroEntero(HttpServletRequest request, String nombre, int defecto) {
        String v = request.getParameter(nombre);
        if (v == null) {
            return defecto;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    /* Subruta después del patrón del servlet ("/config", "/5/inscripciones"...). Siempre empieza con "/" o es "". */
    protected static String subruta(HttpServletRequest request) {
        String p = request.getPathInfo();
        return p == null ? "" : p;
    }
}
