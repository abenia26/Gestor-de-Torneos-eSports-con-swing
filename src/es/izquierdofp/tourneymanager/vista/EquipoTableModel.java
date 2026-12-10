/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Equipo;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de la tabla de equipos (pestaña Equipos).
 *
 * @author Abenia
 */
public class EquipoTableModel extends AbstractTableModel {

    private final String[] columnas = {"Nombre", "Ciudad", "Fundación", "Logo"};
    private final Class<?>[] tipos = {String.class, String.class, Integer.class, String.class};

    private List<Equipo> equipos = new ArrayList<>();

    public void setEquipos(List<Equipo> equipos) {
        this.equipos = equipos;
        fireTableDataChanged();
    }

    public Equipo getEquipo(int filaModelo) {
        return equipos.get(filaModelo);
    }

    @Override
    public int getRowCount() {
        return equipos.size();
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
        Equipo e = equipos.get(fila);
        return switch (columna) {
            case 0 ->
                e.getNombre();
            case 1 ->
                e.getCiudad();
            case 2 ->
                e.getFundacion();
            case 3 ->
                (e.getLogo() == null || e.getLogo().isEmpty()) ? "No" : "Sí";
            default ->
                null;
        };
    }
}
