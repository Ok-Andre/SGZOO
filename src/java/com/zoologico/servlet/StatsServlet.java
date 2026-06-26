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

@WebServlet("/api/stats")
public class StatsServlet extends HttpServlet {
    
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
                out.print("{\"success\": false, \"error\": \"No se pudo conectar a la base de datos\"}");
                return;
            }
            
            Map<String, Object> stats = new HashMap<>();
            
            String sqlEspecies = "SELECT COUNT(*) as total FROM ESPECIE";
            try (PreparedStatement ps = conn.prepareStatement(sqlEspecies);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("total_especies", rs.getInt("total"));
            }
            
            String sqlAnimales = "SELECT COUNT(*) as total FROM ANIMAL";
            try (PreparedStatement ps = conn.prepareStatement(sqlAnimales);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("total_animales", rs.getInt("total"));
            }
            
            String sqlClases = """
                SELECT c.nombre_clase, COUNT(*) as total
                FROM ESPECIE e
                JOIN FAMILIA_TAXONOMICA f ON e.id_familia_taxonomica = f.id_familia_taxonomica
                JOIN CLASE_TAXONOMICA c ON f.id_clase_taxonomica = c.id_clase_taxonomica
                GROUP BY c.nombre_clase
            """;
            Map<String, Integer> especiesPorClase = new HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlClases);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    especiesPorClase.put(rs.getString("nombre_clase"), rs.getInt("total"));
                }
            }
            stats.put("especies_por_clase", especiesPorClase);
            
            out.print("{\"success\": true, \"data\": " + gson.toJson(stats) + "}");
            
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
}