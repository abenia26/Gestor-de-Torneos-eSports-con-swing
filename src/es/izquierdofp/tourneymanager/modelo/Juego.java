package es.izquierdofp.tourneymanager.modelo;

/**
 *
 * @author Abenia
 */
public class Juego {
    private int id;
    private String nombre;
    
    public Juego(){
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

    public void setNombre(String v) {
        this.nombre = v;
    }

    @Override
    public String toString() {
        return nombre;
    }
    
    
}
