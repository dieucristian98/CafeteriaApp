package com.blossom.controller;

import com.blossom.dao.MenuDAO;
import com.blossom.model.MenuItem;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

// Controlador de la página de detalle de un producto del menú. Cada producto tiene su propia URL y renderiza su propio contenido leído desde la BD.
@WebServlet("/menu/*")
public class MenuDetalleServlet extends HttpServlet {

    @Inject
    private MenuDAO menuDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            MenuItem item = menuDAO.obtenerPorId(id);
            if (item == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("item", item);
            request.setAttribute("relacionados", menuDAO.listarRelacionados(item.getCategoriaId(), item.getId(), 3));
        } catch (SQLException e) {
            request.setAttribute("errorMenu", "No se pudo cargar el producto en este momento.");
        }

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/menu-detalle.jsp");
        rd.forward(request, response);
    }

    private Integer extraerId(String pathInfo) {
        if (pathInfo == null || pathInfo.length() < 2) {
            return null;
        }
        try {
            return Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
