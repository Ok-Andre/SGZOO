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

@WebServlet("/api/dietas")
public class DietaServlet extends HttpServlet {
    
    private Gson gson = new Gson();
    
    // GET - Obtener todas o una por ID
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
                String sql = "SELECT * FROM DIETA WHERE id_dieta = ?";
                
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ResultSet rs = ps.executeQuery();
                    
                    if (rs.next()) {
                        Map<String, Object> d = new HashMap<>();
                        d.put("idDieta", rs.getInt("id_dieta"));
                        d.put("nombreDieta", rs.getString("nombre_dieta"));
                        d.put("alimentoTipo", rs.getString("alimento_tipo"));
                        d.put("alimentoVolumen", rs.getString("alimento_volumen"));
                        d.put("frecuencia", rs.getString("frecuencia"));
                        d.put("requerimientosEspeciales", rs.getString("requerimientos_especiales"));
                        out.print("{\"success\": true, \"data\": " + gson.toJson(d) + "}");
                    } else {
                        out.print("{\"success\": false, \"error\": \"Dieta no encontrada\"}");
                    }
                }
            } else {
                String sql = "SELECT * FROM DIETA ORDER BY nombre_dieta";
                List<Map<String, Object>> dietas = new ArrayList<>();
                
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    
                    while (rs.next()) {
                        Map<String, Object> d = new HashMap<>();
                        d.put("idDieta", rs.getInt("id_dieta"));
                        d.put("nombreDieta", rs.getString("nombre_dieta"));
                        d.put("alimentoTipo", rs.getString("alimento_tipo"));
                        d.put("alimentoVolumen", rs.getString("alimento_volumen"));
                        d.put("frecuencia", rs.getString("frecuencia"));
                        d.put("requerimientosEspeciales", rs.getString("requerimientos_especiales"));
                        dietas.add(d);
                    }
                }
                out.print("{\"success\": true, \"data\": " + gson.toJson(dietas) + "}");
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    // POST - Crear nueva dieta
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
            
            String sql = "INSERT INTO DIETA (nombre_dieta, alimento_tipo, alimento_volumen, frecuencia, requerimientos_especiales) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, (String) data.get("nombreDieta"));
                ps.setString(2, (String) data.get("alimentoTipo"));
                ps.setString(3, (String) data.get("alimentoVolumen"));
                ps.setString(4, (String) data.get("frecuencia"));
                ps.setString(5, (String) data.get("requerimientosEspeciales"));
                
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    out.print("{\"success\": true, \"message\": \"Dieta creada exitosamente\"}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Error al crear dieta\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    // PUT - Actualizar dieta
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
            
            System.out.println("=== doPut Dieta ===");
            System.out.println("Body: " + sb.toString());
            
            Map<String, Object> data = gson.fromJson(sb.toString(), Map.class);
            
            int idDieta = ((Double) data.get("idDieta")).intValue();
            String nombreDieta = (String) data.get("nombreDieta");
            String alimentoTipo = (String) data.get("alimentoTipo");
            String alimentoVolumen = (String) data.get("alimentoVolumen");
            String frecuencia = (String) data.get("frecuencia");
            String requerimientosEspeciales = (String) data.get("requerimientosEspeciales");
            
            String sql = "UPDATE DIETA SET nombre_dieta = ?, alimento_tipo = ?, alimento_volumen = ?, frecuencia = ?, requerimientos_especiales = ? WHERE id_dieta = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nombreDieta);
                ps.setString(2, alimentoTipo);
                ps.setString(3, alimentoVolumen);
                ps.setString(4, frecuencia);
                ps.setString(5, requerimientosEspeciales);
                ps.setInt(6, idDieta);
                
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    out.print("{\"success\": true, \"message\": \"Dieta actualizada exitosamente\"}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Error al actualizar dieta\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }
    
    // DELETE - Eliminar dieta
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
            
            String sql = "DELETE FROM DIETA WHERE id_dieta = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int affected = ps.executeUpdate();
                
                if (affected > 0) {
                    out.print("{\"success\": true, \"message\": \"Dieta eliminada exitosamente\"}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Error al eliminar dieta\"}");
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