/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Inscripcion;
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
public class InscripcionTableModel extends AbstractTableModel {

    public static final int COL_POSICION = 3;

    private final String[] columnas = {"Torneo", "Fecha", "Equipo", "Posición"};
    private final Class<?>[] tipos = {String.class, String.class, String.class, Integer.class};

    private List<Inscripcion> inscripciones = new ArrayList<>();
    private Map<Integer, Torneo> torneos = new HashMap<>();
    private Map<Integer, String> nombresEquipos = new HashMap<>();

    public void setDatos(List<Inscripcion> inscripciones, Map<Integer, Torneo> torneos,
            Map<Integer, String> nombresEquipos) {
        this.inscripciones = inscripciones;
        this.torneos = torneos;
        this.nombresEquipos = nombresEquipos;
        fireTableDataChanged();
    }

    public Inscripcion getInscripcion(int filaModelo) {
        return inscripciones.get(filaModelo);
    }

    @Override
    public int getRowCount() {
        return inscripciones.size();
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
        Inscripcion i = inscripciones.get(fila);
        Torneo t = torneos.get(i.getTorneoId());
        return switch (columna) {
            case 0 ->
                t != null ? t.getNombre() : "?";
            case 1 ->
                t != null ? t.getFecha() : "";
            case 2 ->
                nombresEquipos.getOrDefault(i.getEquipoId(), "?");
            case 3 ->
                i.getPosicion();
            default ->
                null;
        };
    }
}
