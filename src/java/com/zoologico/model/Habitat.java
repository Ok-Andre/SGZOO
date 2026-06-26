package com.zoologico.model;

public class Habitat {
    private int idHabitat;
    private String nombreHabitat;
    private String tipoEcosistema;
    private String paisOrigen;
    private String clima;
    private int capacidadMaxima;
    
    public Habitat() {}
    
    public Habitat(int idHabitat, String nombreHabitat, String tipoEcosistema, 
                   String paisOrigen, String clima, int capacidadMaxima) {
        this.idHabitat = idHabitat;
        this.nombreHabitat = nombreHabitat;
        this.tipoEcosistema = tipoEcosistema;
        this.paisOrigen = paisOrigen;
        this.clima = clima;
        this.capacidadMaxima = capacidadMaxima;
    }
    
    public int getIdHabitat() {
        return idHabitat;
    }
    
    public void setIdHabitat(int idHabitat) {
        this.idHabitat = idHabitat;
    }
    
    public String getNombreHabitat() {
        return nombreHabitat;
    }
    
    public void setNombreHabitat(String nombreHabitat) {
        this.nombreHabitat = nombreHabitat;
    }
    
    public String getTipoEcosistema() {
        return tipoEcosistema;
    }
    
    public void setTipoEcosistema(String tipoEcosistema) {
        this.tipoEcosistema = tipoEcosistema;
    }
    
    public String getPaisOrigen() {
        return paisOrigen;
    }
    
    public void setPaisOrigen(String paisOrigen) {
        this.paisOrigen = paisOrigen;
    }
    
    public String getClima() {
        return clima;
    }
    
    public void setClima(String clima) {
        this.clima = clima;
    }
    
    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }
    
    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }
}