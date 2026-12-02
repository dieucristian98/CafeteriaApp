package com.blossom.dao;

import com.blossom.model.DiaCerrado;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Días en que el local no abre (feriados, vacaciones). La agenda de reservas los muestra como cerrados y no deja reservar.
@ApplicationScoped
public class CierreDAO {

    @Inject
    private DataSource dataSource;

    public Map<LocalDate, String> entre(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT fecha, motivo FROM agenda_cierres WHERE fecha BETWEEN ? AND ?";
        Map<LocalDate, String> mapa = new HashMap<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapa.put(rs.getDate("fecha").toLocalDate(), rs.getString("motivo"));
                }
            }
        }
        return mapa;
    }

    public List<DiaCerrado> listarDesde(LocalDate desde) throws SQLException {
        String sql = "SELECT fecha, motivo FROM agenda_cierres WHERE fecha >= ? ORDER BY fecha";
        List<DiaCerrado> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DiaCerrado(rs.getDate("fecha").toLocalDate(), rs.getString("motivo")));
                }
            }
        }
        return lista;
    }

    public void guardar(LocalDate fecha, String motivo) throws SQLException {
        String sql = "INSERT INTO agenda_cierres (fecha, motivo) VALUES (?, ?) "
                + "ON CONFLICT (fecha) DO UPDATE SET motivo = EXCLUDED.motivo";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setString(2, motivo);
            ps.executeUpdate();
        }
    }

    public void eliminar(LocalDate fecha) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM agenda_cierres WHERE fecha = ?")) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.executeUpdate();
        }
    }
}
