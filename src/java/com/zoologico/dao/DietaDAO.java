package com.zoologico.dao;

import com.zoologico.db.DatabaseConnection;
import com.zoologico.model.Dieta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DietaDAO {
    
    public List<Dieta> obtenerTodos() {
        List<Dieta> lista = new ArrayList<>();
        String sql = "SELECT * FROM DIETA ORDER BY nombre_dieta";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Dieta d = new Dieta();
                d.setIdDieta(rs.getInt("id_dieta"));
                d.setNombreDieta(rs.getString("nombre_dieta"));
                d.setAlimentoTipo(rs.getString("alimento_tipo"));
                d.setAlimentoVolumen(rs.getString("alimento_volumen"));
                d.setFrecuencia(rs.getString("frecuencia"));
                d.setRequerimientosEspeciales(rs.getString("requerimientos_especiales"));
                lista.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public Dieta obtenerPorId(int id) {
        String sql = "SELECT * FROM DIETA WHERE id_dieta = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Dieta d = new Dieta();
                d.setIdDieta(rs.getInt("id_dieta"));
                d.setNombreDieta(rs.getString("nombre_dieta"));
                d.setAlimentoTipo(rs.getString("alimento_tipo"));
                d.setAlimentoVolumen(rs.getString("alimento_volumen"));
                d.setFrecuencia(rs.getString("frecuencia"));
                d.setRequerimientosEspeciales(rs.getString("requerimientos_especiales"));
                return d;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insertar(Dieta d) {
        String sql = "INSERT INTO DIETA (nombre_dieta, alimento_tipo, alimento_volumen, frecuencia, requerimientos_especiales) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getNombreDieta());
            ps.setString(2, d.getAlimentoTipo());
            ps.setString(3, d.getAlimentoVolumen());
            ps.setString(4, d.getFrecuencia());
            ps.setString(5, d.getRequerimientosEspeciales());
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    d.setIdDieta(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean actualizar(Dieta d) {
        String sql = "UPDATE DIETA SET nombre_dieta = ?, alimento_tipo = ?, alimento_volumen = ?, frecuencia = ?, requerimientos_especiales = ? WHERE id_dieta = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNombreDieta());
            ps.setString(2, d.getAlimentoTipo());
            ps.setString(3, d.getAlimentoVolumen());
            ps.setString(4, d.getFrecuencia());
            ps.setString(5, d.getRequerimientosEspeciales());
            ps.setInt(6, d.getIdDieta());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM DIETA WHERE id_dieta = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}