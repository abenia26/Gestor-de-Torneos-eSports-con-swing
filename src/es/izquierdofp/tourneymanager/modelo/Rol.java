package es.izquierdofp.tourneymanager.modelo;

/**
 *
 * @author Sergio
 */
public class Rol {
    private int id;
    private String nombre;

    public Rol() {
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
    
}
