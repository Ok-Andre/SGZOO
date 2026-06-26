package com.zoologico.model;

public class ArbolTaxonomico {
    private String clase;
    private String familia;
    private String especie;
    
    public ArbolTaxonomico() {}
    
    public String getClase() {
        return clase;
    }
    
    public void setClase(String clase) {
        this.clase = clase;
    }
    
    public String getFamilia() {
        return familia;
    }
    
    public void setFamilia(String familia) {
        this.familia = familia;
    }
    
    public String getEspecie() {
        return especie;
    }
    
    public void setEspecie(String especie) {
        this.especie = especie;
    }
}