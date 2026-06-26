package com.zoologico.dao;

import com.zoologico.db.DatabaseConnection;
import com.zoologico.model.Especie;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EspecieDAO {
    
    public List<Especie> obtenerTodos() {
        List<Especie> lista = new ArrayList<>();
        String sql = """
            SELECT e.*, 
                   f.nombre_familia, c.nombre_clase,
                   h.nombre_habitat, h.tipo_ecosistema, h.pais_origen, h.clima,
                   d.nombre_dieta, d.alimento_tipo, d.alimento_volumen, d.frecuencia, d.requerimientos_especiales
            FROM ESPECIE e
            JOIN FAMILIA_TAXONOMICA f ON e.id_familia_taxonomica = f.id_familia_taxonomica
            JOIN CLASE_TAXONOMICA c ON f.id_clase_taxonomica = c.id_clase_taxonomica
            JOIN HABITAT h ON e.id_habitat_principal = h.id_habitat
            JOIN DIETA d ON e.id_dieta_principal = d.id_dieta
            ORDER BY e.nombre_comun
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Especie e = new Especie();
                e.setIdEspecie(rs.getInt("id_especie"));
                e.setIdFamiliaTaxonomica(rs.getInt("id_familia_taxonomica"));
                e.setIdHabitatPrincipal(rs.getInt("id_habitat_principal"));
                e.setIdDietaPrincipal(rs.getInt("id_dieta_principal"));
                e.setNombreCientifico(rs.getString("nombre_cientifico"));
                e.setNombreComun(rs.getString("nombre_comun"));
                e.setProcedencia(rs.getString("procedencia"));
                e.setNombreFamilia(rs.getString("nombre_familia"));
                e.setNombreClase(rs.getString("nombre_clase"));
                e.setNombreHabitat(rs.getString("nombre_habitat"));
                e.setTipoEcosistema(rs.getString("tipo_ecosistema"));
                e.setPaisOrigen(rs.getString("pais_origen"));
                e.setClima(rs.getString("clima"));
                e.setNombreDieta(rs.getString("nombre_dieta"));
                e.setAlimentoTipo(rs.getString("alimento_tipo"));
                e.setAlimentoVolumen(rs.getString("alimento_volumen"));
                e.setFrecuencia(rs.getString("frecuencia"));
                e.setRequerimientosEspeciales(rs.getString("requerimientos_especiales"));
                lista.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return lista;
    }
    
    public Especie obtenerPorId(int id) {
        String sql = """
            SELECT e.*, 
                   f.nombre_familia, c.nombre_clase,
                   h.nombre_habitat, h.tipo_ecosistema, h.pais_origen, h.clima,
                   d.nombre_dieta, d.alimento_tipo, d.alimento_volumen, d.frecuencia, d.requerimientos_especiales
            FROM ESPECIE e
            JOIN FAMILIA_TAXONOMICA f ON e.id_familia_taxonomica = f.id_familia_taxonomica
            JOIN CLASE_TAXONOMICA c ON f.id_clase_taxonomica = c.id_clase_taxonomica
            JOIN HABITAT h ON e.id_habitat_principal = h.id_habitat
            JOIN DIETA d ON e.id_dieta_principal = d.id_dieta
            WHERE e.id_especie = ?
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Especie e = new Especie();
                e.setIdEspecie(rs.getInt("id_especie"));
                e.setIdFamiliaTaxonomica(rs.getInt("id_familia_taxonomica"));
                e.setIdHabitatPrincipal(rs.getInt("id_habitat_principal"));
                e.setIdDietaPrincipal(rs.getInt("id_dieta_principal"));
                e.setNombreCientifico(rs.getString("nombre_cientifico"));
                e.setNombreComun(rs.getString("nombre_comun"));
                e.setProcedencia(rs.getString("procedencia"));
                e.setNombreFamilia(rs.getString("nombre_familia"));
                e.setNombreClase(rs.getString("nombre_clase"));
                e.setNombreHabitat(rs.getString("nombre_habitat"));
                e.setTipoEcosistema(rs.getString("tipo_ecosistema"));
                e.setPaisOrigen(rs.getString("pais_origen"));
                e.setClima(rs.getString("clima"));
                e.setNombreDieta(rs.getString("nombre_dieta"));
                e.setAlimentoTipo(rs.getString("alimento_tipo"));
                e.setAlimentoVolumen(rs.getString("alimento_volumen"));
                e.setFrecuencia(rs.getString("frecuencia"));
                e.setRequerimientosEspeciales(rs.getString("requerimientos_especiales"));
                return e;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
    public boolean insertar(Especie e) {
        String sql = "INSERT INTO ESPECIE (id_familia_taxonomica, id_habitat_principal, id_dieta_principal, nombre_cientifico, nombre_comun, procedencia) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getIdFamiliaTaxonomica());
            ps.setInt(2, e.getIdHabitatPrincipal());
            ps.setInt(3, e.getIdDietaPrincipal());
            ps.setString(4, e.getNombreCientifico());
            ps.setString(5, e.getNombreComun());
            ps.setString(6, e.getProcedencia());
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    e.setIdEspecie(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
   public boolean actualizar(Especie e) {
    String sql = "UPDATE ESPECIE SET nombre_cientifico = ?, nombre_comun = ?, procedencia = ? WHERE id_especie = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, e.getNombreCientifico());
        ps.setString(2, e.getNombreComun());
        ps.setString(3, e.getProcedencia());
        ps.setInt(4, e.getIdEspecie());
        return ps.executeUpdate() > 0;
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
    return false;
}
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM ESPECIE WHERE id_especie = ?";
        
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