package com.zoologico.validaciones;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class Validador {
    
    // Expresiones regulares
    private static final Pattern SOLO_LETRAS = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{2,100}$");
    private static final Pattern LETRAS_NUMEROS = Pattern.compile("^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s\\.,\\-]{2,150}$");
    private static final Pattern URL_PATTERN = Pattern.compile("^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([/\\w \\.-]*)*/?$");
    private static final Pattern FECHA_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Pattern NUMERO_PATTERN = Pattern.compile("^\\d+$");
    
    // Estados de salud válidos
    private static final String[] ESTADOS_SALUD = {"Excelente", "Bueno", "Regular", "En observación", "Crítico"};
    
    // Validar Especie
    public static Map<String, Object> validarEspecie(Map<String, Object> datos) {
        List<Map<String, String>> errores = new ArrayList<>();
        
        String nombreComun = (String) datos.get("nombreComun");
        if (nombreComun == null || nombreComun.trim().isEmpty()) {
            agregarError(errores, "nombreComun", "El nombre común es requerido");
        } else if (!SOLO_LETRAS.matcher(nombreComun).matches()) {
            agregarError(errores, "nombreComun", "Solo se permiten letras y espacios");
        } else if (nombreComun.length() > 100) {
            agregarError(errores, "nombreComun", "No puede exceder 100 caracteres");
        }
        
        String nombreCientifico = (String) datos.get("nombreCientifico");
        if (nombreCientifico == null || nombreCientifico.trim().isEmpty()) {
            agregarError(errores, "nombreCientifico", "El nombre científico es requerido");
        } else if (!LETRAS_NUMEROS.matcher(nombreCientifico).matches()) {
            agregarError(errores, "nombreCientifico", "Formato inválido para nombre científico");
        } else if (nombreCientifico.length() > 150) {
            agregarError(errores, "nombreCientifico", "No puede exceder 150 caracteres");
        }
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("valido", errores.isEmpty());
        resultado.put("errores", errores);
        return resultado;
    }
    
    // Validar Animal
    public static Map<String, Object> validarAnimal(Map<String, Object> datos) {
        List<Map<String, String>> errores = new ArrayList<>();
        
        String nombre = (String) datos.get("nombre");
        if (nombre == null || nombre.trim().isEmpty()) {
            agregarError(errores, "nombre", "El nombre del animal es requerido");
        } else if (!SOLO_LETRAS.matcher(nombre).matches()) {
            agregarError(errores, "nombre", "Solo se permiten letras y espacios");
        } else if (nombre.length() > 50) {
            agregarError(errores, "nombre", "No puede exceder 50 caracteres");
        }
        
        Object idEspecieObj = datos.get("idEspecie");
        if (idEspecieObj == null) {
            agregarError(errores, "idEspecie", "Debe seleccionar una especie");
        } else {
            int idEspecie = 0;
            if (idEspecieObj instanceof Integer) {
                idEspecie = (Integer) idEspecieObj;
            } else if (idEspecieObj instanceof Double) {
                idEspecie = ((Double) idEspecieObj).intValue();
            }
            if (idEspecie <= 0) {
                agregarError(errores, "idEspecie", "Especie inválida");
            }
        }
        
        String sexo = (String) datos.get("sexo");
        if (sexo == null || (!sexo.equals("M") && !sexo.equals("F"))) {
            agregarError(errores, "sexo", "El sexo debe ser M (Macho) o F (Hembra)");
        }
        
        String fechaNacimiento = (String) datos.get("fechaNacimiento");
        if (fechaNacimiento != null && !fechaNacimiento.isEmpty()) {
            if (!FECHA_PATTERN.matcher(fechaNacimiento).matches()) {
                agregarError(errores, "fechaNacimiento", "Formato de fecha inválido (YYYY-MM-DD)");
            }
        }
        
        String estadoSalud = (String) datos.get("estadoSalud");
        if (estadoSalud == null || estadoSalud.isEmpty()) {
            agregarError(errores, "estadoSalud", "El estado de salud es requerido");
        } else {
            boolean valido = false;
            for (String estado : ESTADOS_SALUD) {
                if (estado.equals(estadoSalud)) {
                    valido = true;
                    break;
                }
            }
            if (!valido) {
                agregarError(errores, "estadoSalud", "Estado de salud inválido");
            }
        }
        
        String urlImagen = (String) datos.get("urlImagen");
        if (urlImagen != null && !urlImagen.isEmpty()) {
            if (!URL_PATTERN.matcher(urlImagen).matches()) {
                agregarError(errores, "urlImagen", "URL inválida");
            }
        }
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("valido", errores.isEmpty());
        resultado.put("errores", errores);
        return resultado;
    }
    
    // Validar Hábitat
    public static Map<String, Object> validarHabitat(Map<String, Object> datos) {
        List<Map<String, String>> errores = new ArrayList<>();
        
        String nombreHabitat = (String) datos.get("nombreHabitat");
        if (nombreHabitat == null || nombreHabitat.trim().isEmpty()) {
            agregarError(errores, "nombreHabitat", "El nombre del hábitat es requerido");
        } else if (!SOLO_LETRAS.matcher(nombreHabitat).matches()) {
            agregarError(errores, "nombreHabitat", "Solo se permiten letras y espacios");
        } else if (nombreHabitat.length() > 50) {
            agregarError(errores, "nombreHabitat", "No puede exceder 50 caracteres");
        }
        
        String tipoEcosistema = (String) datos.get("tipoEcosistema");
        if (tipoEcosistema == null || tipoEcosistema.trim().isEmpty()) {
            agregarError(errores, "tipoEcosistema", "El tipo de ecosistema es requerido");
        } else if (tipoEcosistema.length() > 50) {
            agregarError(errores, "tipoEcosistema", "No puede exceder 50 caracteres");
        }
        
        String paisOrigen = (String) datos.get("paisOrigen");
        if (paisOrigen == null || paisOrigen.trim().isEmpty()) {
            agregarError(errores, "paisOrigen", "El país de origen es requerido");
        } else if (!SOLO_LETRAS.matcher(paisOrigen).matches()) {
            agregarError(errores, "paisOrigen", "Solo se permiten letras y espacios");
        } else if (paisOrigen.length() > 60) {
            agregarError(errores, "paisOrigen", "No puede exceder 60 caracteres");
        }
        
        String clima = (String) datos.get("clima");
        if (clima == null || clima.trim().isEmpty()) {
            agregarError(errores, "clima", "El clima es requerido");
        } else if (clima.length() > 40) {
            agregarError(errores, "clima", "No puede exceder 40 caracteres");
        }
        
        Object capacidadObj = datos.get("capacidadMaxima");
        if (capacidadObj == null) {
            agregarError(errores, "capacidadMaxima", "La capacidad máxima es requerida");
        } else {
            int capacidad = 0;
            if (capacidadObj instanceof Integer) {
                capacidad = (Integer) capacidadObj;
            } else if (capacidadObj instanceof Double) {
                capacidad = ((Double) capacidadObj).intValue();
            }
            if (capacidad <= 0) {
                agregarError(errores, "capacidadMaxima", "La capacidad debe ser mayor a 0");
            } else if (capacidad > 500) {
                agregarError(errores, "capacidadMaxima", "La capacidad no puede exceder 500");
            }
        }
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("valido", errores.isEmpty());
        resultado.put("errores", errores);
        return resultado;
    }
    
    // Validar Dieta
    public static Map<String, Object> validarDieta(Map<String, Object> datos) {
        List<Map<String, String>> errores = new ArrayList<>();
        
        String nombreDieta = (String) datos.get("nombreDieta");
        if (nombreDieta == null || nombreDieta.trim().isEmpty()) {
            agregarError(errores, "nombreDieta", "El nombre de la dieta es requerido");
        } else if (!SOLO_LETRAS.matcher(nombreDieta).matches()) {
            agregarError(errores, "nombreDieta", "Solo se permiten letras y espacios");
        } else if (nombreDieta.length() > 50) {
            agregarError(errores, "nombreDieta", "No puede exceder 50 caracteres");
        }
        
        String alimentoTipo = (String) datos.get("alimentoTipo");
        if (alimentoTipo == null || alimentoTipo.trim().isEmpty()) {
            agregarError(errores, "alimentoTipo", "El tipo de alimento es requerido");
        } else if (alimentoTipo.length() > 100) {
            agregarError(errores, "alimentoTipo", "No puede exceder 100 caracteres");
        }
        
        String alimentoVolumen = (String) datos.get("alimentoVolumen");
        if (alimentoVolumen == null || alimentoVolumen.trim().isEmpty()) {
            agregarError(errores, "alimentoVolumen", "El volumen de alimento es requerido");
        } else if (alimentoVolumen.length() > 50) {
            agregarError(errores, "alimentoVolumen", "No puede exceder 50 caracteres");
        }
        
        String frecuencia = (String) datos.get("frecuencia");
        if (frecuencia == null || frecuencia.trim().isEmpty()) {
            agregarError(errores, "frecuencia", "La frecuencia es requerida");
        } else if (frecuencia.length() > 30) {
            agregarError(errores, "frecuencia", "No puede exceder 30 caracteres");
        }
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("valido", errores.isEmpty());
        resultado.put("errores", errores);
        return resultado;
    }
    
    private static void agregarError(List<Map<String, String>> errores, String campo, String mensaje) {
        Map<String, String> error = new HashMap<>();
        error.put("campo", campo);
        error.put("mensaje", mensaje);
        errores.add(error);
    }
}