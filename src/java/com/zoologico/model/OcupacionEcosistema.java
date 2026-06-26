package com.zoologico.model;

public class OcupacionEcosistema {
    private String tipoEcosistema;
    private int totalAnimales;
    private int capacidadMaxima;
    private int disponibilidad;
    
    public OcupacionEcosistema() {}
    
    public String getTipoEcosistema() {
        return tipoEcosistema;
    }
    
    public void setTipoEcosistema(String tipoEcosistema) {
        this.tipoEcosistema = tipoEcosistema;
    }
    
    public int getTotalAnimales() {
        return totalAnimales;
    }
    
    public void setTotalAnimales(int totalAnimales) {
        this.totalAnimales = totalAnimales;
    }
    
    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }
    
    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }
    
    public int getDisponibilidad() {
        return capacidadMaxima - totalAnimales;
    }
    
    public double getPorcentajeOcupacion() {
        if (capacidadMaxima == 0) return 0;
        return (totalAnimales * 100.0) / capacidadMaxima;
    }
}