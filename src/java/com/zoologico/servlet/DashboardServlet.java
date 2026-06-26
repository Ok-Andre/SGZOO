package com.zoologico.servlet;

import com.zoologico.db.DatabaseConnection;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {
    
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                response.setStatus(500);
                out.print("{\"success\": false, \"error\": \"No se pudo conectar\"}");
                return;
            }
            
            Map<String, Object> dashboard = new HashMap<>();
            
            List<Map<String, Object>> animalesObservacion = new ArrayList<>();
            try (CallableStatement cs = conn.prepareCall("{CALL sp_AnimalesEnObservacion()}")) {
                ResultSet rs = cs.executeQuery();
                while (rs.next()) {
                    Map<String, Object> animal = new HashMap<>();
                    animal.put("id_animal", rs.getInt("id_animal"));
                    animal.put("nombre", rs.getString("nombre"));
                    animal.put("estado_salud", rs.getString("estado_salud"));
                    animal.put("url_imagen", rs.getString("url_imagen"));
                    animalesObservacion.add(animal);
                }
            }
            dashboard.put("animales_observacion", animalesObservacion);
            
            List<Map<String, Object>> ocupacionEcosistemas = new ArrayList<>();
            String sqlEcosistemas = "SELECT * FROM vista_ocupacion_ecosistemas";
            try (PreparedStatement ps = conn.prepareStatement(sqlEcosistemas);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> ecosistema = new HashMap<>();
                    ecosistema.put("tipo_ecosistema", rs.getString("tipo_ecosistema"));
                    ecosistema.put("total_animales", rs.getInt("total_animales"));
                    ecosistema.put("capacidad_maxima", rs.getInt("capacidad_maxima"));
                    ocupacionEcosistemas.add(ecosistema);
                }
            }
            dashboard.put("ocupacion_ecosistemas", ocupacionEcosistemas);
            
            List<Map<String, Object>> arbolTaxonomico = new ArrayList<>();
            String sqlArbol = "SELECT * FROM vista_arbol_taxonomico ORDER BY Clase, Familia, Especie";
            try (PreparedStatement ps = conn.prepareStatement(sqlArbol);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("Clase", rs.getString("Clase"));
                    item.put("Familia", rs.getString("Familia"));
                    item.put("Especie", rs.getString("Especie"));
                    arbolTaxonomico.add(item);
                }
            }
            dashboard.put("arbol_taxonomico", arbolTaxonomico);
            
            out.print("{\"success\": true, \"data\": " + gson.toJson(dashboard) + "}");
            
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
}