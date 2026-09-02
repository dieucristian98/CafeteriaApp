package com.blossom.dao;

import com.blossom.model.Suscriptor;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Aca va el acceso a los datos para la tabla newsletter_suscriptores, Para la alta pública desde el footer, y listado/baja desde el panel admin
@ApplicationScoped
public class SuscriptorDAO {

    @Inject
    private DataSource dataSource;

    /* Aca se guarda el email y si ya existe no hace ninguna accion, así no metemos duplicados. */
    public void guardar(String email) throws SQLException {
        String sql = "INSERT INTO newsletter_suscriptores (email) VALUES (?) "
                + "ON CONFLICT (email) DO NOTHING";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.executeUpdate();
        }
    }

    public List<Suscriptor> listarTodos() throws SQLException {
        String sql = "SELECT id, email FROM newsletter_suscriptores ORDER BY creado_en DESC";
        List<Suscriptor> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Suscriptor s = new Suscriptor();
                s.setId(rs.getInt("id"));
                s.setEmail(rs.getString("email"));
                lista.add(s);
            }
        }
        return lista;
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM newsletter_suscriptores WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
