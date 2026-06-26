package com.zoologico.servlet;

import com.zoologico.db.DatabaseConnection;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/registrarAnimal")
public class RegistroAnimalServlet extends HttpServlet {
    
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
            String nombre = (String) data.get("nombre");
            String estadoSalud = (String) data.get("estadoSalud");
            String urlImagen = (String) data.get("urlImagen");
            String sexo = (String) data.get("sexo");
            
            Date fechaNacimiento = null;
            if (data.get("fechaNacimiento") != null && !((String) data.get("fechaNacimiento")).isEmpty()) {
                fechaNacimiento = Date.valueOf((String) data.get("fechaNacimiento"));
            }
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                if (conn == null) {
                    response.setStatus(500);
                    out.print("{\"success\": false, \"error\": \"No se pudo conectar a la base de datos\"}");
                    return;
                }
                
                try (CallableStatement cs = conn.prepareCall("{CALL sp_RegistrarAnimal(?, ?, ?, ?, ?, ?)}")) {
                    cs.setInt(1, idEspecie);
                    cs.setString(2, nombre);
                    
                    if (fechaNacimiento != null) {
                        cs.setDate(3, fechaNacimiento);
                    } else {
                        cs.setNull(3, Types.DATE);
                    }
                    
                    cs.setString(4, sexo);
                    cs.setString(5, estadoSalud);
                    cs.setString(6, urlImagen);
                    
                    boolean hadResults = cs.execute();
                    
                    if (hadResults) {
                        ResultSet rs = cs.getResultSet();
                        if (rs.next()) {
                            out.print("{\"success\": true, \"message\": \"" + rs.getString("Mensaje") + "\"}");
                        } else {
                            out.print("{\"success\": true, \"message\": \"Animal registrado exitosamente\"}");
                        }
                        rs.close();
                    } else {
                        out.print("{\"success\": true, \"message\": \"Animal registrado exitosamente\"}");
                    }
                }
            }
            
        } catch (Exception e) {
            response.setStatus(500);
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("Límite de capacidad")) {
                out.print("{\"success\": false, \"error\": \"" + errorMsg + "\"}");
            } else {
                out.print("{\"success\": false, \"error\": \"Error al registrar animal: " + (errorMsg != null ? errorMsg : "Error desconocido") + "\"}");
            }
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