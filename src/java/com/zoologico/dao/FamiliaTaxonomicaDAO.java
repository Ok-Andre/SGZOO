package com.zoologico.dao;

import com.zoologico.db.DatabaseConnection;
import com.zoologico.model.FamiliaTaxonomica;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FamiliaTaxonomicaDAO {
    
    public List<FamiliaTaxonomica> obtenerTodos() {
        List<FamiliaTaxonomica> lista = new ArrayList<>();
        String sql = """
            SELECT f.*, c.nombre_clase 
            FROM FAMILIA_TAXONOMICA f
            JOIN CLASE_TAXONOMICA c ON f.id_clase_taxonomica = c.id_clase_taxonomica
            ORDER BY c.nombre_clase, f.nombre_familia
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                FamiliaTaxonomica ft = new FamiliaTaxonomica();
                ft.setIdFamiliaTaxonomica(rs.getInt("id_familia_taxonomica"));
                ft.setIdClaseTaxonomica(rs.getInt("id_clase_taxonomica"));
                ft.setNombreFamilia(rs.getString("nombre_familia"));
                ft.setNombreClase(rs.getString("nombre_clase"));
                lista.add(ft);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public List<FamiliaTaxonomica> obtenerPorClase(int idClase) {
        List<FamiliaTaxonomica> lista = new ArrayList<>();
        String sql = "SELECT * FROM FAMILIA_TAXONOMICA WHERE id_clase_taxonomica = ? ORDER BY nombre_familia";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClase);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                FamiliaTaxonomica ft = new FamiliaTaxonomica();
                ft.setIdFamiliaTaxonomica(rs.getInt("id_familia_taxonomica"));
                ft.setIdClaseTaxonomica(rs.getInt("id_clase_taxonomica"));
                ft.setNombreFamilia(rs.getString("nombre_familia"));
                lista.add(ft);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public FamiliaTaxonomica obtenerPorId(int id) {
        String sql = """
            SELECT f.*, c.nombre_clase 
            FROM FAMILIA_TAXONOMICA f
            JOIN CLASE_TAXONOMICA c ON f.id_clase_taxonomica = c.id_clase_taxonomica
            WHERE f.id_familia_taxonomica = ?
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                FamiliaTaxonomica ft = new FamiliaTaxonomica();
                ft.setIdFamiliaTaxonomica(rs.getInt("id_familia_taxonomica"));
                ft.setIdClaseTaxonomica(rs.getInt("id_clase_taxonomica"));
                ft.setNombreFamilia(rs.getString("nombre_familia"));
                ft.setNombreClase(rs.getString("nombre_clase"));
                return ft;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insertar(FamiliaTaxonomica ft) {
        String sql = "INSERT INTO FAMILIA_TAXONOMICA (id_clase_taxonomica, nombre_familia) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ft.getIdClaseTaxonomica());
            ps.setString(2, ft.getNombreFamilia());
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    ft.setIdFamiliaTaxonomica(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean actualizar(FamiliaTaxonomica ft) {
        String sql = "UPDATE FAMILIA_TAXONOMICA SET id_clase_taxonomica = ?, nombre_familia = ? WHERE id_familia_taxonomica = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ft.getIdClaseTaxonomica());
            ps.setString(2, ft.getNombreFamilia());
            ps.setInt(3, ft.getIdFamiliaTaxonomica());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM FAMILIA_TAXONOMICA WHERE id_familia_taxonomica = ?";
        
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