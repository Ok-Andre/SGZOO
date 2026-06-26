package com.zoologico.servlet;

import com.zoologico.db.DatabaseConnection;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/ficha")
public class FichaTecnicaServlet extends HttpServlet {
    
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        
        PrintWriter out = response.getWriter();
        String idParam = request.getParameter("id");
        
        if (idParam == null || idParam.isEmpty()) {
            response.setStatus(400);
            out.print("{\"success\": false, \"error\": \"ID de animal requerido\"}");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                response.setStatus(500);
                out.print("{\"success\": false, \"error\": \"No se pudo conectar a la base de datos\"}");
                return;
            }
            
            int id = Integer.parseInt(idParam);
            
            // Usar la VISTA creada en la base de datos
            String sql = "SELECT * FROM vista_fichas_tecnicas WHERE id_animal = ?";
            
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    Map<String, Object> ficha = new HashMap<>();
                    ficha.put("id_animal", rs.getInt("id_animal"));
                    ficha.put("nombre_animal", rs.getString("nombre_animal"));
                    ficha.put("fecha_nacimiento", rs.getString("fecha_nacimiento"));
                    ficha.put("sexo", rs.getString("sexo"));
                    ficha.put("estado_salud", rs.getString("estado_salud"));
                    ficha.put("url_imagen", rs.getString("url_imagen"));
                    ficha.put("nombre_comun", rs.getString("nombre_comun"));
                    ficha.put("nombre_cientifico", rs.getString("nombre_cientifico"));
                    ficha.put("procedencia", rs.getString("procedencia"));
                    ficha.put("nombre_habitat", rs.getString("nombre_habitat"));
                    ficha.put("tipo_ecosistema", rs.getString("tipo_ecosistema"));
                    ficha.put("nombre_dieta", rs.getString("nombre_dieta"));
                    ficha.put("alimento_tipo", rs.getString("alimento_tipo"));
                    ficha.put("alimento_volumen", rs.getString("alimento_volumen"));
                    
                    out.print("{\"success\": true, \"data\": " + gson.toJson(ficha) + "}");
                } else {
                    response.setStatus(404);
                    out.print("{\"success\": false, \"error\": \"Animal no encontrado\"}");
                }
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(400);
            out.print("{\"success\": false, \"error\": \"ID inválido\"}");
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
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