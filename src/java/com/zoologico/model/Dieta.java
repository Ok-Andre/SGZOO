package com.zoologico.model;

public class Dieta {
    private int idDieta;
    private String nombreDieta;
    private String alimentoTipo;
    private String alimentoVolumen;
    private String frecuencia;
    private String requerimientosEspeciales;
    
    public Dieta() {}
    
    public Dieta(int idDieta, String nombreDieta, String alimentoTipo, 
                 String alimentoVolumen, String frecuencia, String requerimientosEspeciales) {
        this.idDieta = idDieta;
        this.nombreDieta = nombreDieta;
        this.alimentoTipo = alimentoTipo;
        this.alimentoVolumen = alimentoVolumen;
        this.frecuencia = frecuencia;
        this.requerimientosEspeciales = requerimientosEspeciales;
    }
    
    public int getIdDieta() {
        return idDieta;
    }
    
    public void setIdDieta(int idDieta) {
        this.idDieta = idDieta;
    }
    
    public String getNombreDieta() {
        return nombreDieta;
    }
    
    public void setNombreDieta(String nombreDieta) {
        this.nombreDieta = nombreDieta;
    }
    
    public String getAlimentoTipo() {
        return alimentoTipo;
    }
    
    public void setAlimentoTipo(String alimentoTipo) {
        this.alimentoTipo = alimentoTipo;
    }
    
    public String getAlimentoVolumen() {
        return alimentoVolumen;
    }
    
    public void setAlimentoVolumen(String alimentoVolumen) {
        this.alimentoVolumen = alimentoVolumen;
    }
    
    public String getFrecuencia() {
        return frecuencia;
    }
    
    public void setFrecuencia(String frecuencia) {
        this.frecuencia = frecuencia;
    }
    
    public String getRequerimientosEspeciales() {
        return requerimientosEspeciales;
    }
    
    public void setRequerimientosEspeciales(String requerimientosEspeciales) {
        this.requerimientosEspeciales = requerimientosEspeciales;
    }
}