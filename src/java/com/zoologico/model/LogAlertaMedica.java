package com.zoologico.model;

import java.sql.Timestamp;

public class LogAlertaMedica {
    private int idLog;
    private int idAnimal;
    private Timestamp fechaAlerta;
    private String detalle;
    private String nombreAnimal;
    private String nombreEspecie;
    
    public LogAlertaMedica() {}
    
    public LogAlertaMedica(int idAnimal, String detalle) {
        this.idAnimal = idAnimal;
        this.detalle = detalle;
    }
    
    public int getIdLog() { return idLog; }
    public void setIdLog(int idLog) { this.idLog = idLog; }
    
    public int getIdAnimal() { return idAnimal; }
    public void setIdAnimal(int idAnimal) { this.idAnimal = idAnimal; }
    
    public Timestamp getFechaAlerta() { return fechaAlerta; }
    public void setFechaAlerta(Timestamp fechaAlerta) { this.fechaAlerta = fechaAlerta; }
    
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    
    public String getNombreAnimal() { return nombreAnimal; }
    public void setNombreAnimal(String nombreAnimal) { this.nombreAnimal = nombreAnimal; }
    
    public String getNombreEspecie() { return nombreEspecie; }
    public void setNombreEspecie(String nombreEspecie) { this.nombreEspecie = nombreEspecie; }
}