package com.zoologico.dao;

import com.zoologico.db.DatabaseConnection;
import com.zoologico.model.LogAlertaMedica;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LogAlertaMedicaDAO {
    
    public List<LogAlertaMedica> obtenerTodos() {
        List<LogAlertaMedica> lista = new ArrayList<>();
        String sql = """
            SELECT l.*, a.nombre as nombre_animal
            FROM LOG_ALERTAS_MEDICAS l
            JOIN ANIMAL a ON l.id_animal = a.id_animal
            ORDER BY l.fecha_alerta DESC
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                LogAlertaMedica log = new LogAlertaMedica();
                log.setIdLog(rs.getInt("id_log"));
                log.setIdAnimal(rs.getInt("id_animal"));
                log.setFechaAlerta(rs.getTimestamp("fecha_alerta"));
                log.setDetalle(rs.getString("detalle"));
                log.setNombreAnimal(rs.getString("nombre_animal"));
                lista.add(log);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public List<LogAlertaMedica> obtenerPorAnimal(int idAnimal) {
        List<LogAlertaMedica> lista = new ArrayList<>();
        String sql = "SELECT * FROM LOG_ALERTAS_MEDICAS WHERE id_animal = ? ORDER BY fecha_alerta DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnimal);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                LogAlertaMedica log = new LogAlertaMedica();
                log.setIdLog(rs.getInt("id_log"));
                log.setIdAnimal(rs.getInt("id_animal"));
                log.setFechaAlerta(rs.getTimestamp("fecha_alerta"));
                log.setDetalle(rs.getString("detalle"));
                lista.add(log);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public boolean insertar(LogAlertaMedica log) {
        String sql = "INSERT INTO LOG_ALERTAS_MEDICAS (id_animal, detalle) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getIdAnimal());
            ps.setString(2, log.getDetalle());
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    log.setIdLog(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}