/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.modelo;

/**
 *
 * @author Abenia
 */
public class Jugador {
    private int id;
    private int equipoId;
    private int rolId;
    private String nick;
    private String nombre;
    private int edad;

    public Jugador() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEquipoId() {
        return equipoId;
    }

    public void setEquipoId(int v) {
        this.equipoId = v;
    }

    public int getRolId() {
        return rolId;
    }

    public void setRolId(int v) {
        this.rolId = v;
    }

    public String getNick() {
        return nick;
    }

    public void setNick(String v) {
        this.nick = v;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String v) {
        this.nombre = v;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int v) {
        this.edad = v;
    }

    @Override
    public String toString() {
        return nombre;
    }
    
    
    
}
