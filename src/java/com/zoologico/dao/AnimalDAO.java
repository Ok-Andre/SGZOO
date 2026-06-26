package com.zoologico.dao;

import com.zoologico.db.DatabaseConnection;
import com.zoologico.model.Animal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnimalDAO {
    
    public List<Animal> obtenerTodos() {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT * FROM ANIMAL ORDER BY id_animal";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Animal a = new Animal();
                a.setIdAnimal(rs.getInt("id_animal"));
                a.setIdEspecie(rs.getInt("id_especie"));
                a.setNombre(rs.getString("nombre"));
                a.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
                String sexo = rs.getString("sexo");
                if (sexo != null && !sexo.isEmpty()) {
                    a.setSexo(sexo.charAt(0));
                }
                a.setEstadoSalud(rs.getString("estado_salud"));
                a.setUrlImagen(rs.getString("url_imagen"));
                a.setNotes(rs.getString("notes"));
                lista.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public List<Animal> obtenerPorEspecie(int idEspecie) {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT * FROM ANIMAL WHERE id_especie = ? ORDER BY nombre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEspecie);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Animal a = new Animal();
                a.setIdAnimal(rs.getInt("id_animal"));
                a.setIdEspecie(rs.getInt("id_especie"));
                a.setNombre(rs.getString("nombre"));
                a.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
                String sexo = rs.getString("sexo");
                if (sexo != null && !sexo.isEmpty()) {
                    a.setSexo(sexo.charAt(0));
                }
                a.setEstadoSalud(rs.getString("estado_salud"));
                a.setUrlImagen(rs.getString("url_imagen"));
                a.setNotes(rs.getString("notes"));
                lista.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public Animal obtenerPorId(int id) {
        String sql = "SELECT * FROM ANIMAL WHERE id_animal = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Animal a = new Animal();
                a.setIdAnimal(rs.getInt("id_animal"));
                a.setIdEspecie(rs.getInt("id_especie"));
                a.setNombre(rs.getString("nombre"));
                a.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
                String sexo = rs.getString("sexo");
                if (sexo != null && !sexo.isEmpty()) {
                    a.setSexo(sexo.charAt(0));
                }
                a.setEstadoSalud(rs.getString("estado_salud"));
                a.setUrlImagen(rs.getString("url_imagen"));
                a.setNotes(rs.getString("notes"));
                return a;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insertar(Animal a) {
        String sql = "INSERT INTO ANIMAL (id_especie, nombre, fecha_nacimiento, sexo, estado_salud, url_imagen, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getIdEspecie());
            ps.setString(2, a.getNombre());
            
            if (a.getFechaNacimiento() != null) {
                ps.setDate(3, a.getFechaNacimiento());
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            ps.setString(4, String.valueOf(a.getSexo()));
            ps.setString(5, a.getEstadoSalud());
            ps.setString(6, a.getUrlImagen());
            ps.setString(7, a.getNotes());
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    a.setIdAnimal(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean actualizar(Animal a) {
        String sql = "UPDATE ANIMAL SET id_especie = ?, nombre = ?, fecha_nacimiento = ?, sexo = ?, estado_salud = ?, url_imagen = ?, notes = ? WHERE id_animal = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getIdEspecie());
            ps.setString(2, a.getNombre());
            
            if (a.getFechaNacimiento() != null) {
                ps.setDate(3, a.getFechaNacimiento());
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            ps.setString(4, String.valueOf(a.getSexo()));
            ps.setString(5, a.getEstadoSalud());
            ps.setString(6, a.getUrlImagen());
            ps.setString(7, a.getNotes());
            ps.setInt(8, a.getIdAnimal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM ANIMAL WHERE id_animal = ?";
        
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