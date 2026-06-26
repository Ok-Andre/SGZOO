package com.zoologico.servlet;

import com.zoologico.dao.LogAlertaMedicaDAO;
import com.zoologico.model.LogAlertaMedica;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/alertas")
public class AlertasServlet extends HttpServlet {
    
    private LogAlertaMedicaDAO alertaDAO = new LogAlertaMedicaDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        String animalId = request.getParameter("animalId");
        
        try {
            if (animalId != null && !animalId.isEmpty()) {
                int id = Integer.parseInt(animalId);
                List<LogAlertaMedica> alertas = alertaDAO.obtenerPorAnimal(id);
                out.print("{\"success\": true, \"data\": " + gson.toJson(alertas) + "}");
            } else {
                List<LogAlertaMedica> alertas = alertaDAO.obtenerTodos();
                out.print("{\"success\": true, \"data\": " + gson.toJson(alertas) + "}");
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
            
            int idAnimal = ((Double) data.get("idAnimal")).intValue();
            String detalle = (String) data.get("detalle");
            
            LogAlertaMedica alerta = new LogAlertaMedica(idAnimal, detalle);
            boolean success = alertaDAO.insertar(alerta);
            
            if (success) {
                out.print("{\"success\": true, \"message\": \"Alerta registrada exitosamente\"}");
            } else {
                response.setStatus(500);
                out.print("{\"success\": false, \"error\": \"Error al registrar alerta\"}");
            }
            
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