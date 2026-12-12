/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.table.AbstractTableModel;
/**
 *
 * @author Sergio
 */

// Modelo de la tabla de clasificacion de un torneo: medalla, posicion, equipos y puntos que suma para el ranking (1º = 10, 2º = 6, 3º = 4, resto = 1, sin jugar = 0)
 
public class ClasificacionTableModel extends AbstractTableModel {

    private final String[] columnas = {"", "Posición", "Equipo", "Puntos"};
    private final Class<?>[] tipos = {Icon.class, String.class, String.class, Integer.class};

    private List<Inscripcion> inscripciones = new ArrayList<>();
    private Map<Integer, String> nombresEquipos = new HashMap<>();

    public void setDatos(List<Inscripcion> inscripciones, Map<Integer, String> nombresEquipos) {
        this.inscripciones = inscripciones;
        this.nombresEquipos = nombresEquipos;
        fireTableDataChanged();
    }

    public static int puntos(Integer posicion) {
        if (posicion == null) {
            return 0;
        }
        return switch (posicion) {
            case 1 -> 10;
            case 2 -> 6;
            case 3 -> 4;
            default -> 1;
        };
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
        Integer pos = i.getPosicion();
        return switch (columna) {
            case 0 -> (pos != null && pos <= 3)
                    ? new MedallaIcon(pos, InscripcionRenderer.colorMedalla(pos), 22)
                    : null;
            case 1 -> pos != null ? pos + "º" : "Sin jugar";
            case 2 -> nombresEquipos.getOrDefault(i.getEquipoId(), "?");
            case 3 -> puntos(pos);
            default -> null;
        };
    }
}