package com.zoologico.servlet;

import com.zoologico.db.DatabaseConnection;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

@WebServlet("/api/actualizarDieta")
public class ActualizarDietaServlet extends HttpServlet {
    
    private Gson gson = new Gson();
    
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
            int idEspecie = ((Double) data.get("idEspecie")).intValue();
            int idNuevaDieta = ((Double) data.get("idNuevaDieta")).intValue();
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                try (CallableStatement cs = conn.prepareCall("{CALL sp_ActualizarDietaEspecie(?, ?)}")) {
                    cs.setInt(1, idEspecie);
                    cs.setInt(2, idNuevaDieta);
                    cs.execute();
                    out.print("{\"success\": true, \"message\": \"Dieta actualizada exitosamente\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
}