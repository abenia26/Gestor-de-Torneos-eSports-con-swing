/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.RolDAO;
import es.izquierdofp.tourneymanager.modelo.Jugador;
import es.izquierdofp.tourneymanager.modelo.Rol;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de la tabla de jugadores (detalle de un equipo). La columna Rol
 * muestra el nombre del rol, no su id.
 *
 * @author Abenia
 */
public class JugadorTableModel extends AbstractTableModel {

    private final String[] columnas = {"Nick", "Nombre", "Rol", "Edad"};
    private final Class<?>[] tipos = {String.class, String.class, String.class, Integer.class};

    private final RolDAO rolDAO = new RolDAO();
    private List<Jugador> jugadores = new ArrayList<>();
    private Map<Integer, String> nombresRoles = new HashMap<>();

    public JugadorTableModel() {
        cargarRoles();
    }

    // Lee los roles de la BD y guarda id -> nombre
    public void cargarRoles() {
        nombresRoles = new HashMap<>();
        for (Rol r : rolDAO.listar()) {
            nombresRoles.put(r.getId(), r.getNombre());
        }
    }

    public void setJugadores(List<Jugador> jugadores) {
        this.jugadores = jugadores;
        fireTableDataChanged();
    }

    public Jugador getJugador(int filaModelo) {
        return jugadores.get(filaModelo);
    }

    @Override
    public int getRowCount() {
        return jugadores.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {
        return columnas[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return tipos[columna];
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Jugador j = jugadores.get(fila);
        return switch (columna) {
            case 0 ->
                j.getNick();
            case 1 ->
                j.getNombre();
            case 2 ->
                nombresRoles.getOrDefault(j.getRolId(), "?");
            case 3 ->
                j.getEdad();
            default ->
                null;
        };
    }
}
