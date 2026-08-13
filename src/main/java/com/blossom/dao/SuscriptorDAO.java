package com.blossom.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Acceso a datos (JDBC puro) para la tabla newsletter_suscriptores. */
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
}