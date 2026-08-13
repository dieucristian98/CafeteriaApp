package com.blossom.dao;

import com.blossom.model.MenuItem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/* Acá va la conexión a la BD con JDBC puro para el menú digital, agrupado por categoría. */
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
}