/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.modelo;

/**
 *
 * @author 2DAM
 */
public class Inscripcion {
    
    private int id;
    private int equipoId;
    private int torneoId;
    private Integer posicion;

    public Inscripcion() {
    }

    public int getId() {
        return id;
    }

    public int getEquipoId() {
        return equipoId;
    }

    public int getTorneoId() {
        return torneoId;
    }

    public Integer getPosicion() {
        return posicion;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEquipoId(int equipoId) {
        this.equipoId = equipoId;
    }

    public void setTorneoId(int torneoId) {
        this.torneoId = torneoId;
    }

    public void setPosicion(Integer posicion) {
        this.posicion = posicion;
    }
    
}
