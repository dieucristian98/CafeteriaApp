package com.blossom.admin;

import com.blossom.dao.MenuDAO;
import com.blossom.model.MenuItem;
import com.blossom.util.FileStorage;

import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/* ABM de productos del menú desde el panel admin.
   
   GET /admin/menu                         -> listado
   GET /admin/menu?accion=nuevo            -> formulario de alta
   GET /admin/menu?accion=editar&id=NN     -> formulario de edición
   POST /admin/menu (accion=guardar|eliminar) -> procesa el formulario
   
*/
@WebServlet("/admin/menu")
@MultipartConfig(maxFileSize = 1024 * 1024 * 5) // 5 MB por imagen
public class AdminMenuServlet extends HttpServlet {

    @Inject
    private MenuDAO menuDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        try {
            if ("nuevo".equals(accion) || "editar".equals(accion)) {
                request.setAttribute("categorias", menuDAO.listarCategorias());
                if ("editar".equals(accion)) {
                    int id = Integer.parseInt(request.getParameter("id"));
                    MenuItem item = menuDAO.obtenerPorId(id);
                    if (item == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                    request.setAttribute("item", item);
                }
                RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/menu-form.jsp");
                rd.forward(request, response);
                return;
            }

            request.setAttribute("items", menuDAO.listarTodos());
        } catch (SQLException | NumberFormatException e) {
            request.setAttribute("error", "No se pudo cargar el menú.");
        }

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/admin/menu.jsp");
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
        try {
            if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String imagenBorrada = menuDAO.eliminar(id);
                FileStorage.eliminarSiEsSubida(imagenBorrada);
            } else if ("guardar".equals(accion)) {
                guardarItem(request);
            }
        } catch (SQLException | NumberFormatException e) {
            request.getSession().setAttribute("flashError", "No se pudo guardar el producto. Revisá los datos.");
        }

        response.sendRedirect(request.getContextPath() + "/admin/menu");
    }

    private void guardarItem(HttpServletRequest request) throws SQLException, IOException, ServletException {
        String idParam = request.getParameter("id");
        MenuItem item = new MenuItem();
        if (idParam != null && !idParam.isBlank()) {
            item.setId(Integer.parseInt(idParam));
        }
        item.setNombre(request.getParameter("nombre"));
        item.setDescripcion(request.getParameter("descripcion"));
        item.setPrecio(new BigDecimal(request.getParameter("precio")));
        item.setCategoriaId(Integer.parseInt(request.getParameter("categoriaId")));

        Part imagenPart = request.getPart("imagen");
        String nuevaImagen = FileStorage.guardar(imagenPart);

        if (item.getId() == null) {
            item.setImagen(nuevaImagen != null ? nuevaImagen : "img/logo.svg");
            menuDAO.crear(item);
        } else {
            MenuItem existente = menuDAO.obtenerPorId(item.getId());
            String imagenFinal = nuevaImagen != null ? nuevaImagen
                    : (existente != null ? existente.getImagen() : "img/logo.svg");
            item.setImagen(imagenFinal);
            menuDAO.actualizar(item);
            if (nuevaImagen != null && existente != null) {
                FileStorage.eliminarSiEsSubida(existente.getImagen());
            }
        }
    }
}