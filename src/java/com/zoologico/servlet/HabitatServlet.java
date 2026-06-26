package com.zoologico.servlet;

import com.zoologico.db.DatabaseConnection;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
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

@WebServlet("/api/habitats")
public class HabitatServlet extends HttpServlet {
    
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        String idParam = request.getParameter("id");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (idParam != null && !idParam.isEmpty()) {
                int id = Integer.parseInt(idParam);
                String sql = "SELECT * FROM HABITAT WHERE id_habitat = ?";
                
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ResultSet rs = ps.executeQuery();
                    
                    if (rs.next()) {
                        Map<String, Object> h = new HashMap<>();
                        h.put("idHabitat", rs.getInt("id_habitat"));
                        h.put("nombreHabitat", rs.getString("nombre_habitat"));
                        h.put("tipoEcosistema", rs.getString("tipo_ecosistema"));
                        h.put("paisOrigen", rs.getString("pais_origen"));
                        h.put("clima", rs.getString("clima"));
                        h.put("capacidadMaxima", rs.getInt("capacidad_maxima"));
                        out.print("{\"success\": true, \"data\": " + gson.toJson(h) + "}");
                    } else {
                        out.print("{\"success\": false, \"error\": \"Hábitat no encontrado\"}");
                    }
                }
            } else {
                String sql = "SELECT * FROM HABITAT ORDER BY nombre_habitat";
                List<Map<String, Object>> habitats = new ArrayList<>();
                
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    
                    while (rs.next()) {
                        Map<String, Object> h = new HashMap<>();
                        h.put("idHabitat", rs.getInt("id_habitat"));
                        h.put("nombreHabitat", rs.getString("nombre_habitat"));
                        h.put("tipoEcosistema", rs.getString("tipo_ecosistema"));
                        h.put("paisOrigen", rs.getString("pais_origen"));
                        h.put("clima", rs.getString("clima"));
                        h.put("capacidadMaxima", rs.getInt("capacidad_maxima"));
                        habitats.add(h);
                    }
                }
                out.print("{\"success\": true, \"data\": " + gson.toJson(habitats) + "}");
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        
        try {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            Map<String, Object> data = gson.fromJson(sb.toString(), Map.class);
            
            String sql = "INSERT INTO HABITAT (nombre_habitat, tipo_ecosistema, pais_origen, clima, capacidad_maxima) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, (String) data.get("nombreHabitat"));
                ps.setString(2, (String) data.get("tipoEcosistema"));
                ps.setString(3, (String) data.get("paisOrigen"));
                ps.setString(4, (String) data.get("clima"));
                ps.setInt(5, ((Double) data.get("capacidadMaxima")).intValue());
                
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    out.print("{\"success\": true, \"message\": \"Hábitat creado exitosamente\"}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Error al crear hábitat\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        
        try {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            Map<String, Object> data = gson.fromJson(sb.toString(), Map.class);
            
            int idHabitat = ((Double) data.get("idHabitat")).intValue();
            String nombreHabitat = (String) data.get("nombreHabitat");
            String tipoEcosistema = (String) data.get("tipoEcosistema");
            String paisOrigen = (String) data.get("paisOrigen");
            String clima = (String) data.get("clima");
            int capacidadMaxima = ((Double) data.get("capacidadMaxima")).intValue();
            
            String sql = "UPDATE HABITAT SET nombre_habitat = ?, tipo_ecosistema = ?, pais_origen = ?, clima = ?, capacidad_maxima = ? WHERE id_habitat = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nombreHabitat);
                ps.setString(2, tipoEcosistema);
                ps.setString(3, paisOrigen);
                ps.setString(4, clima);
                ps.setInt(5, capacidadMaxima);
                ps.setInt(6, idHabitat);
                
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    out.print("{\"success\": true, \"message\": \"Hábitat actualizado exitosamente\"}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Error al actualizar hábitat\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        String idParam = request.getParameter("id");
        
        try {
            if (idParam == null || idParam.isEmpty()) {
                response.setStatus(400);
                out.print("{\"success\": false, \"error\": \"ID requerido\"}");
                return;
            }
            
            int id = Integer.parseInt(idParam);
            String sql = "DELETE FROM HABITAT WHERE id_habitat = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int affected = ps.executeUpdate();
                
                if (affected > 0) {
                    out.print("{\"success\": true, \"message\": \"Hábitat eliminado exitosamente\"}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Error al eliminar hábitat\"}");
                }
            }
        } catch (NumberFormatException e) {
            response.setStatus(400);
            out.print("{\"success\": false, \"error\": \"ID inválido\"}");
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setStatus(HttpServletResponse.SC_OK);
    }
}