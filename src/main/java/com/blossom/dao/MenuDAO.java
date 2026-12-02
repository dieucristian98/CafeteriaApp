package com.blossom.dao;

import com.blossom.model.MenuCategoria;
import com.blossom.model.MenuItem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Acá va la conexión a la BD con JDBC puro para el menú digital: lectura pública agrupada por categoría, y ABM completo (alta, baja, modificación) usado por el panel admin.
@ApplicationScoped
public class MenuDAO {

    @Inject
    private DataSource dataSource;

    public Map<String, List<MenuItem>> listarPorCategoria() throws SQLException {
        String sql = "SELECT c.nombre AS categoria, i.id, i.nombre, i.descripcion, i.precio, i.imagen "
                + "FROM menu_items i "
                + "JOIN menu_categorias c ON c.id = i.categoria_id "
                + "ORDER BY c.orden, i.orden";

        Map<String, List<MenuItem>> resultado = new LinkedHashMap<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String categoria = rs.getString("categoria");
                MenuItem item = new MenuItem();
                item.setId(rs.getInt("id"));
                item.setNombre(rs.getString("nombre"));
                item.setDescripcion(rs.getString("descripcion"));
                item.setPrecio(rs.getBigDecimal("precio"));
                item.setImagen(rs.getString("imagen"));
                resultado.computeIfAbsent(categoria, k -> new ArrayList<>()).add(item);
            }
        }
        return resultado;
    }

    public MenuItem obtenerPorId(int id) throws SQLException {
        String sql = "SELECT i.id, i.nombre, i.descripcion, i.precio, i.imagen, i.categoria_id, c.nombre AS categoria "
                + "FROM menu_items i JOIN menu_categorias c ON c.id = i.categoria_id WHERE i.id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearItem(rs, true);
                }
            }
        }
        return null;
    }

    /* Otros productos de la misma categoría, para la sección "También te puede gustar" del detalle. */
    public List<MenuItem> listarRelacionados(int categoriaId, int excluirId, int limite) throws SQLException {
        String sql = "SELECT i.id, i.nombre, i.descripcion, i.precio, i.imagen, i.categoria_id, c.nombre AS categoria "
                + "FROM menu_items i JOIN menu_categorias c ON c.id = i.categoria_id "
                + "WHERE i.categoria_id = ? AND i.id <> ? ORDER BY i.orden, i.id LIMIT ?";
        List<MenuItem> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoriaId);
            ps.setInt(2, excluirId);
            ps.setInt(3, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearItem(rs, true));
                }
            }
        }
        return lista;
    }

    public List<MenuItem> listarTodos() throws SQLException {
        String sql = "SELECT i.id, i.nombre, i.descripcion, i.precio, i.imagen, i.categoria_id, c.nombre AS categoria "
                + "FROM menu_items i JOIN menu_categorias c ON c.id = i.categoria_id "
                + "ORDER BY c.orden, i.orden";
        List<MenuItem> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearItem(rs, true));
            }
        }
        return lista;
    }

    public List<MenuCategoria> listarCategorias() throws SQLException {
        String sql = "SELECT id, nombre, orden FROM menu_categorias ORDER BY orden";
        List<MenuCategoria> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MenuCategoria c = new MenuCategoria();
                c.setId(rs.getInt("id"));
                c.setNombre(rs.getString("nombre"));
                c.setOrden(rs.getInt("orden"));
                lista.add(c);
            }
        }
        return lista;
    }

    public int crear(MenuItem item) throws SQLException {
        String sql = "INSERT INTO menu_items (categoria_id, nombre, descripcion, precio, imagen, orden) "
                + "VALUES (?, ?, ?, ?, ?, 0)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getCategoriaId());
            ps.setString(2, item.getNombre());
            ps.setString(3, item.getDescripcion());
            ps.setBigDecimal(4, item.getPrecio());
            ps.setString(5, item.getImagen());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public void actualizar(MenuItem item) throws SQLException {
        String sql = "UPDATE menu_items SET categoria_id = ?, nombre = ?, descripcion = ?, precio = ?, imagen = ? "
                + "WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.getCategoriaId());
            ps.setString(2, item.getNombre());
            ps.setString(3, item.getDescripcion());
            ps.setBigDecimal(4, item.getPrecio());
            ps.setString(5, item.getImagen());
            ps.setInt(6, item.getId());
            ps.executeUpdate();
        }
    }

    public String eliminar(int id) throws SQLException {
        String imagenPrevia = null;
        MenuItem existente = obtenerPorId(id);
        if (existente != null) {
            imagenPrevia = existente.getImagen();
        }
        String sql = "DELETE FROM menu_items WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        return imagenPrevia;
    }

    private MenuItem mapearItem(ResultSet rs, boolean conCategoria) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setNombre(rs.getString("nombre"));
        item.setDescripcion(rs.getString("descripcion"));
        item.setPrecio(rs.getBigDecimal("precio"));
        item.setImagen(rs.getString("imagen"));
        if (conCategoria) {
            item.setCategoriaId(rs.getInt("categoria_id"));
            item.setCategoriaNombre(rs.getString("categoria"));
        }
        return item;
    }
}