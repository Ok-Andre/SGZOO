package com.zoologico.model;

public class FamiliaTaxonomica {
    private int idFamiliaTaxonomica;
    private int idClaseTaxonomica;
    private String nombreFamilia;
    private String nombreClase; // Para JOIN
    
    public FamiliaTaxonomica() {}
    
    public FamiliaTaxonomica(int idFamiliaTaxonomica, int idClaseTaxonomica, String nombreFamilia) {
        this.idFamiliaTaxonomica = idFamiliaTaxonomica;
        this.idClaseTaxonomica = idClaseTaxonomica;
        this.nombreFamilia = nombreFamilia;
    }
    
    public int getIdFamiliaTaxonomica() {
        return idFamiliaTaxonomica;
    }
    
    public void setIdFamiliaTaxonomica(int idFamiliaTaxonomica) {
        this.idFamiliaTaxonomica = idFamiliaTaxonomica;
    }
    
    public int getIdClaseTaxonomica() {
        return idClaseTaxonomica;
    }
    
    public void setIdClaseTaxonomica(int idClaseTaxonomica) {
        this.idClaseTaxonomica = idClaseTaxonomica;
    }
    
    public String getNombreFamilia() {
        return nombreFamilia;
    }
    
    public void setNombreFamilia(String nombreFamilia) {
        this.nombreFamilia = nombreFamilia;
    }
    
    public String getNombreClase() {
        return nombreClase;
    }
    
    public void setNombreClase(String nombreClase) {
        this.nombreClase = nombreClase;
    }
}