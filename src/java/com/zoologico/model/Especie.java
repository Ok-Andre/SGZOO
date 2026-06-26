package com.zoologico.model;

public class Especie {
    private int idEspecie;
    private int idFamiliaTaxonomica;
    private int idHabitatPrincipal;
    private int idDietaPrincipal;
    private String nombreCientifico;
    private String nombreComun;
    private String procedencia;
    
    // Datos JOIN
    private String nombreFamilia;
    private String nombreClase;
    private String nombreHabitat;
    private String nombreDieta;
    private String tipoEcosistema;
    private String paisOrigen;
    private String clima;
    private String alimentoTipo;
    private String alimentoVolumen;
    private String frecuencia;
    private String requerimientosEspeciales;
    
    public Especie() {}
    
    // Getters y Setters
    public int getIdEspecie() { return idEspecie; }
    public void setIdEspecie(int idEspecie) { this.idEspecie = idEspecie; }
    
    public int getIdFamiliaTaxonomica() { return idFamiliaTaxonomica; }
    public void setIdFamiliaTaxonomica(int idFamiliaTaxonomica) { this.idFamiliaTaxonomica = idFamiliaTaxonomica; }
    
    public int getIdHabitatPrincipal() { return idHabitatPrincipal; }
    public void setIdHabitatPrincipal(int idHabitatPrincipal) { this.idHabitatPrincipal = idHabitatPrincipal; }
    
    public int getIdDietaPrincipal() { return idDietaPrincipal; }
    public void setIdDietaPrincipal(int idDietaPrincipal) { this.idDietaPrincipal = idDietaPrincipal; }
    
    public String getNombreCientifico() { return nombreCientifico; }
    public void setNombreCientifico(String nombreCientifico) { this.nombreCientifico = nombreCientifico; }
    
    public String getNombreComun() { return nombreComun; }
    public void setNombreComun(String nombreComun) { this.nombreComun = nombreComun; }
    
    public String getProcedencia() { return procedencia; }
    public void setProcedencia(String procedencia) { this.procedencia = procedencia; }
    
    public String getNombreFamilia() { return nombreFamilia; }
    public void setNombreFamilia(String nombreFamilia) { this.nombreFamilia = nombreFamilia; }
    
    public String getNombreClase() { return nombreClase; }
    public void setNombreClase(String nombreClase) { this.nombreClase = nombreClase; }
    
    public String getNombreHabitat() { return nombreHabitat; }
    public void setNombreHabitat(String nombreHabitat) { this.nombreHabitat = nombreHabitat; }
    
    public String getNombreDieta() { return nombreDieta; }
    public void setNombreDieta(String nombreDieta) { this.nombreDieta = nombreDieta; }
    
    public String getTipoEcosistema() { return tipoEcosistema; }
    public void setTipoEcosistema(String tipoEcosistema) { this.tipoEcosistema = tipoEcosistema; }
    
    public String getPaisOrigen() { return paisOrigen; }
    public void setPaisOrigen(String paisOrigen) { this.paisOrigen = paisOrigen; }
    
    public String getClima() { return clima; }
    public void setClima(String clima) { this.clima = clima; }
    
    public String getAlimentoTipo() { return alimentoTipo; }
    public void setAlimentoTipo(String alimentoTipo) { this.alimentoTipo = alimentoTipo; }
    
    public String getAlimentoVolumen() { return alimentoVolumen; }
    public void setAlimentoVolumen(String alimentoVolumen) { this.alimentoVolumen = alimentoVolumen; }
    
    public String getFrecuencia() { return frecuencia; }
    public void setFrecuencia(String frecuencia) { this.frecuencia = frecuencia; }
    
    public String getRequerimientosEspeciales() { return requerimientosEspeciales; }
    public void setRequerimientosEspeciales(String requerimientosEspeciales) { this.requerimientosEspeciales = requerimientosEspeciales; }
}