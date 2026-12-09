/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Sergio
 */
public class TorneoTableModel extends AbstractTableModel {

    private final String[] columnas = {"Nombre", "Juego", "Fecha", "Premio", "Online"};
    private final Class<?>[] tipos = {String.class, String.class, String.class, Double.class, Boolean.class};

    private List<Torneo> torneos = new ArrayList<>();
    private Map<Integer, String> nombresJuegos = new HashMap<>();

    public void setDatos(List<Torneo> torneos, Map<Integer, String> nombresJuegos) {
        this.torneos = torneos;
        this.nombresJuegos = nombresJuegos;
        fireTableDataChanged();
    }

    public Torneo getTorneo(int filaModelo) {
        return torneos.get(filaModelo);
    }

    @Override
    public int getRowCount() {
        return torneos.size();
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
    public Object getValueAt(int fila, int columna) {
        Torneo t = torneos.get(fila);
        return switch (columna) {
            case 0 ->
                t.getNombre();
            case 1 ->
                nombresJuegos.getOrDefault(t.getJuegoId(), "?");
            case 2 ->
                t.getFecha();
            case 3 ->
                t.getPremio();
            case 4 ->
                t.isOnline();
            default ->
                null;
        };
    }
}
