/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.modelo;

/**
 *
 * @author 2DAM
 */
public class Torneo {
   
    private int id;
    private String nombre;
    private int juegoId;
    private String fecha;
    private double premio;
    private boolean online;

    public Torneo() {
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getJuegoId() {
        return juegoId;
    }

    public String getFecha() {
        return fecha;
    }

    public double getPremio() {
        return premio;
    }

    public boolean isOnline() {
        return online;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setJuegoId(int juegoId) {
        this.juegoId = juegoId;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public void setPremio(double premio) {
        this.premio = premio;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    @Override
    public String toString() {
        return "Torneo{" + "nombre=" + nombre + '}';
    }

    
    
    
}
