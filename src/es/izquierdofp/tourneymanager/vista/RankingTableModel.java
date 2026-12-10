package es.izquierdofp.tourneymanager.vista;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Abenia
 */
public class RankingTableModel extends AbstractTableModel {

    private final String[] columnas = {"Posición", "Equipo", "Puntos"};
    private final Class<?>[] tipos = {Integer.class, String.class, Integer.class};

    private List<String> equipos = new ArrayList<>();
    private List<Integer> puntos = new ArrayList<>();

    public void setRanking(Map<String, Integer> ranking) {
        equipos = new ArrayList<>();
        puntos = new ArrayList<>();
        for (Map.Entry<String, Integer> fila : ranking.entrySet()) {
            equipos.add(fila.getKey());
            puntos.add(fila.getValue());
        }
        fireTableDataChanged();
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
        return switch (columna) {
            case 0 ->
                fila + 1;
            case 1 ->
                equipos.get(fila);
            case 2 ->
                puntos.get(fila);
            default ->
                null;
        };
    }
}
