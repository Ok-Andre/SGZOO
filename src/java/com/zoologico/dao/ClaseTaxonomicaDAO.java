package com.zoologico.dao;

import com.zoologico.db.DatabaseConnection;
import com.zoologico.model.ClaseTaxonomica;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClaseTaxonomicaDAO {
    
    public List<ClaseTaxonomica> obtenerTodos() {
        List<ClaseTaxonomica> lista = new ArrayList<>();
        String sql = "SELECT * FROM CLASE_TAXONOMICA ORDER BY nombre_clase";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                ClaseTaxonomica ct = new ClaseTaxonomica();
                ct.setIdClaseTaxonomica(rs.getInt("id_clase_taxonomica"));
                ct.setNombreClase(rs.getString("nombre_clase"));
                lista.add(ct);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public ClaseTaxonomica obtenerPorId(int id) {
        String sql = "SELECT * FROM CLASE_TAXONOMICA WHERE id_clase_taxonomica = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                ClaseTaxonomica ct = new ClaseTaxonomica();
                ct.setIdClaseTaxonomica(rs.getInt("id_clase_taxonomica"));
                ct.setNombreClase(rs.getString("nombre_clase"));
                return ct;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insertar(ClaseTaxonomica ct) {
        String sql = "INSERT INTO CLASE_TAXONOMICA (nombre_clase) VALUES (?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ct.getNombreClase());
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    ct.setIdClaseTaxonomica(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean actualizar(ClaseTaxonomica ct) {
        String sql = "UPDATE CLASE_TAXONOMICA SET nombre_clase = ? WHERE id_clase_taxonomica = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ct.getNombreClase());
            ps.setInt(2, ct.getIdClaseTaxonomica());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM CLASE_TAXONOMICA WHERE id_clase_taxonomica = ?";
        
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