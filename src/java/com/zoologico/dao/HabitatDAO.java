package com.zoologico.dao;

import com.zoologico.db.DatabaseConnection;
import com.zoologico.model.Habitat;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HabitatDAO {
    
    public List<Habitat> obtenerTodos() {
        List<Habitat> lista = new ArrayList<>();
        String sql = "SELECT * FROM HABITAT ORDER BY nombre_habitat";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Habitat h = new Habitat();
                h.setIdHabitat(rs.getInt("id_habitat"));
                h.setNombreHabitat(rs.getString("nombre_habitat"));
                h.setTipoEcosistema(rs.getString("tipo_ecosistema"));
                h.setPaisOrigen(rs.getString("pais_origen"));
                h.setClima(rs.getString("clima"));
                h.setCapacidadMaxima(rs.getInt("capacidad_maxima"));
                lista.add(h);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public Habitat obtenerPorId(int id) {
        String sql = "SELECT * FROM HABITAT WHERE id_habitat = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Habitat h = new Habitat();
                h.setIdHabitat(rs.getInt("id_habitat"));
                h.setNombreHabitat(rs.getString("nombre_habitat"));
                h.setTipoEcosistema(rs.getString("tipo_ecosistema"));
                h.setPaisOrigen(rs.getString("pais_origen"));
                h.setClima(rs.getString("clima"));
                h.setCapacidadMaxima(rs.getInt("capacidad_maxima"));
                return h;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insertar(Habitat h) {
        String sql = "INSERT INTO HABITAT (nombre_habitat, tipo_ecosistema, pais_origen, clima, capacidad_maxima) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, h.getNombreHabitat());
            ps.setString(2, h.getTipoEcosistema());
            ps.setString(3, h.getPaisOrigen());
            ps.setString(4, h.getClima());
            ps.setInt(5, h.getCapacidadMaxima());
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    h.setIdHabitat(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean actualizar(Habitat h) {
        String sql = "UPDATE HABITAT SET nombre_habitat = ?, tipo_ecosistema = ?, pais_origen = ?, clima = ?, capacidad_maxima = ? WHERE id_habitat = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getNombreHabitat());
            ps.setString(2, h.getTipoEcosistema());
            ps.setString(3, h.getPaisOrigen());
            ps.setString(4, h.getClima());
            ps.setInt(5, h.getCapacidadMaxima());
            ps.setInt(6, h.getIdHabitat());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM HABITAT WHERE id_habitat = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public int getCapacidadDisponible(int idHabitat) {
        String sql = """
            SELECT h.capacidad_maxima - COUNT(a.id_animal) as disponibles
            FROM HABITAT h
            LEFT JOIN ESPECIE e ON h.id_habitat = e.id_habitat_principal
            LEFT JOIN ANIMAL a ON e.id_especie = a.id_especie
            WHERE h.id_habitat = ?
            GROUP BY h.id_habitat
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idHabitat);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("disponibles");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}