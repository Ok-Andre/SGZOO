package com.zoologico.servlet;

import com.zoologico.dao.EspecieDAO;
import com.zoologico.model.Especie;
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

@WebServlet("/api/especies")
public class EspeciesServlet extends HttpServlet {
    
    private EspecieDAO especieDAO = new EspecieDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        String idParam = request.getParameter("id");
        
        try {
            if (idParam != null && !idParam.isEmpty()) {
                int id = Integer.parseInt(idParam);
                Especie especie = especieDAO.obtenerPorId(id);
                if (especie != null) {
                    out.print("{\"success\": true, \"data\": " + gson.toJson(especie) + "}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Especie no encontrada\"}");
                }
            } else {
                List<Especie> especies = especieDAO.obtenerTodos();
                out.print("{\"success\": true, \"data\": " + gson.toJson(especies) + "}");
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
            
            Especie especie = new Especie();
            especie.setNombreComun((String) data.get("nombreComun"));
            especie.setNombreCientifico((String) data.get("nombreCientifico"));
            especie.setProcedencia((String) data.get("procedencia"));
            especie.setIdFamiliaTaxonomica(1);
            especie.setIdHabitatPrincipal(1);
            especie.setIdDietaPrincipal(1);
            
            boolean success = especieDAO.insertar(especie);
            
            if (success) {
                out.print("{\"success\": true, \"message\": \"Especie creada exitosamente\"}");
            } else {
                response.setStatus(500);
                out.print("{\"success\": false, \"error\": \"Error al crear especie\"}");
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
        
        System.out.println("=== doPut Especie ===");
        System.out.println("Body: " + sb.toString());
        
        Map<String, Object> data = gson.fromJson(sb.toString(), Map.class);
        
        Especie especie = new Especie();
        
        // Manejar el ID venga como Double o Integer
        Object idObj = data.get("idEspecie");
        if (idObj instanceof Double) {
            especie.setIdEspecie(((Double) idObj).intValue());
        } else if (idObj instanceof Integer) {
            especie.setIdEspecie((Integer) idObj);
        } else if (idObj instanceof String) {
            especie.setIdEspecie(Integer.parseInt((String) idObj));
        }
        
        especie.setNombreComun((String) data.get("nombreComun"));
        especie.setNombreCientifico((String) data.get("nombreCientifico"));
        especie.setProcedencia((String) data.get("procedencia"));
        
        System.out.println("Actualizando especie ID: " + especie.getIdEspecie());
        System.out.println("Nombre: " + especie.getNombreComun());
        
        boolean success = especieDAO.actualizar(especie);
        
        if (success) {
            out.print("{\"success\": true, \"message\": \"Especie actualizada exitosamente\"}");
        } else {
            response.setStatus(500);
            out.print("{\"success\": false, \"error\": \"Error al actualizar especie\"}");
        }
        
    } catch (Exception e) {
        response.setStatus(500);
        out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        e.printStackTrace();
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
            boolean success = especieDAO.eliminar(id);
            
            if (success) {
                out.print("{\"success\": true, \"message\": \"Especie eliminada exitosamente\"}");
            } else {
                response.setStatus(500);
                out.print("{\"success\": false, \"error\": \"Error al eliminar especie\"}");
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