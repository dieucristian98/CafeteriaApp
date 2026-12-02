package com.blossom.dao;

import com.blossom.datasource.DataSourceProvider;
import com.blossom.model.AdminUsuario;


import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Acceso a datos para los usuarios del panel administrativo
public class AdminUsuarioDAO {

    private final DataSource dataSource = DataSourceProvider.get();

    public AdminUsuario buscarPorUsuario(String usuario) throws SQLException {
        String sql = "SELECT id, usuario, password_hash FROM admin_usuarios WHERE usuario = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AdminUsuario u = new AdminUsuario();
                    u.setId(rs.getInt("id"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    return u;
                }
            }
        }
        return null;
    }
}
