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
import java.util.List;
import java.util.Map;

/* Controlador que maneja la URL del Menu. */
@WebServlet("/menu")
public class MenuServlet extends HttpServlet {

    @Inject
    private MenuDAO menuDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Map<String, List<MenuItem>> menuPorCategoria = menuDAO.listarPorCategoria();
            request.setAttribute("menuPorCategoria", menuPorCategoria);
        } catch (SQLException e) {
            request.setAttribute("errorMenu", "No se pudo cargar el menú en este momento.");
        }
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/menu.jsp");
        rd.forward(request, response);
    }
}