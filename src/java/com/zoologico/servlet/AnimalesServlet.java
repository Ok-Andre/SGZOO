package com.zoologico.servlet;

import com.zoologico.dao.AnimalDAO;
import com.zoologico.model.Animal;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/animales")
public class AnimalesServlet extends HttpServlet {
    
    private AnimalDAO animalDAO = new AnimalDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = response.getWriter();
        String especieIdParam = request.getParameter("especieId");
        String idParam = request.getParameter("id");
        
        try {
            if (idParam != null && !idParam.isEmpty()) {
                int id = Integer.parseInt(idParam);
                Animal animal = animalDAO.obtenerPorId(id);
                if (animal != null) {
                    out.print("{\"success\": true, \"data\": " + gson.toJson(animal) + "}");
                } else {
                    out.print("{\"success\": false, \"error\": \"Animal no encontrado\"}");
                }
            } else if (especieIdParam != null && !especieIdParam.isEmpty()) {
                int especieId = Integer.parseInt(especieIdParam);
                List<Animal> animales = animalDAO.obtenerPorEspecie(especieId);
                out.print("{\"success\": true, \"data\": " + gson.toJson(animales) + "}");
            } else {
                List<Animal> animales = animalDAO.obtenerTodos();
                out.print("{\"success\": true, \"data\": " + gson.toJson(animales) + "}");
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
            
            Animal animal = new Animal();
            animal.setIdAnimal(((Double) data.get("idAnimal")).intValue());
            animal.setNombre((String) data.get("nombre"));
            animal.setIdEspecie(((Double) data.get("idEspecie")).intValue());
            animal.setSexo(((String) data.get("sexo")).charAt(0));
            animal.setEstadoSalud((String) data.get("estadoSalud"));
            animal.setUrlImagen((String) data.get("urlImagen"));
            
            if (data.get("fechaNacimiento") != null && !((String) data.get("fechaNacimiento")).isEmpty()) {
                animal.setFechaNacimiento(Date.valueOf((String) data.get("fechaNacimiento")));
            }
            
            boolean success = animalDAO.actualizar(animal);
            
            if (success) {
                out.print("{\"success\": true, \"message\": \"Animal actualizado exitosamente\"}");
            } else {
                response.setStatus(500);
                out.print("{\"success\": false, \"error\": \"Error al actualizar animal\"}");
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
            boolean success = animalDAO.eliminar(id);
            
            if (success) {
                out.print("{\"success\": true, \"message\": \"Animal eliminado exitosamente\"}");
            } else {
                response.setStatus(500);
                out.print("{\"success\": false, \"error\": \"Error al eliminar animal\"}");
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