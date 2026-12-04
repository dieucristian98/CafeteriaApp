package com.blossom.dao;

import com.blossom.datasource.DataSourceProvider;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Productos del menú con sus etiquetas (momento, sabor, intensidad, porte), que usa el recomendador.
public class PlatoDAO {

    public record Plato(int id, String nombre, String descripcion, BigDecimal precio, String imagen, String tipo,
                        String momento, String perfil, int intensidad, int porte, boolean compartir) {
    }

    private final DataSource dataSource = DataSourceProvider.get();

    public List<Plato> listar() throws SQLException {
        String sql = "SELECT i.id, i.nombre, i.descripcion, i.precio, i.imagen, i.tipo, i.momento, i.perfil, i.intensidad, i.porte, i.compartir "
                + "FROM menu_items i JOIN menu_categorias c ON c.id = i.categoria_id ORDER BY c.orden, i.orden, i.id";
        List<Plato> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Plato(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("descripcion") == null ? "" : rs.getString("descripcion"),
                        rs.getBigDecimal("precio"), rs.getString("imagen"), rs.getString("tipo"), rs.getString("momento"),
                        rs.getString("perfil"), rs.getInt("intensidad"), rs.getInt("porte"), rs.getBoolean("compartir")));
            }
        }
        return lista;
    }
}
