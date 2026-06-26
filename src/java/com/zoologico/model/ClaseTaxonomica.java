package com.zoologico.model;

public class ClaseTaxonomica {
    private int idClaseTaxonomica;
    private String nombreClase;
    
    public ClaseTaxonomica() {}
    
    public ClaseTaxonomica(int idClaseTaxonomica, String nombreClase) {
        this.idClaseTaxonomica = idClaseTaxonomica;
        this.nombreClase = nombreClase;
    }
    
    public int getIdClaseTaxonomica() {
        return idClaseTaxonomica;
    }
    
    public void setIdClaseTaxonomica(int idClaseTaxonomica) {
        this.idClaseTaxonomica = idClaseTaxonomica;
    }
    
    public String getNombreClase() {
        return nombreClase;
    }
    
    public void setNombreClase(String nombreClase) {
        this.nombreClase = nombreClase;
    }
}