/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.modelo;

/**
 *
 * @author Abenia
 */
public class Equipo {
    private int id;
    private String nombre;
    private String ciudad;
    private int fundacion;
    private String logo;

      public Equipo() {
    }
      
      
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String v) {
        this.nombre = v;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String v) {
        this.ciudad = v;
    }

    public int getFundacion() {
        return fundacion;
    }

    public void setFundacion(int v) {
        this.fundacion = v;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String v) {
        this.logo = v;
    }

    @Override
    public String toString() {
        return nombre;
    }

  
    
    
}
