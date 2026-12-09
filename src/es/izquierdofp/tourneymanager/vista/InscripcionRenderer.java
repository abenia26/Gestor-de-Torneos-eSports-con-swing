/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Sergio
 */
public class InscripcionRenderer extends DefaultTableCellRenderer {

    public static final Color ORO = new Color(255, 215, 0);
    public static final Color PLATA = new Color(192, 192, 192);
    public static final Color BRONCE = new Color(205, 127, 50);

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
            boolean foco, int fila, int columna) {

        int filaModelo = tabla.convertRowIndexToModel(fila);
        Object posicion = tabla.getModel().getValueAt(filaModelo, InscripcionTableModel.COL_POSICION);
        boolean esColPosicion = tabla.convertColumnIndexToModel(columna) == InscripcionTableModel.COL_POSICION;

        Object mostrar = valor;
        if (esColPosicion && valor == null) {
            mostrar = "Sin jugar";
        } else if (esColPosicion) {
            mostrar = valor + "º";
        }
        super.getTableCellRendererComponent(tabla, mostrar, seleccionada, foco, fila, columna);
        setHorizontalAlignment(esColPosicion ? SwingConstants.CENTER : SwingConstants.LEFT);
        setFont(getFont().deriveFont(esColPosicion && valor == null ? Font.ITALIC : Font.PLAIN));

        if (!seleccionada) {
            Color fondo = colorMedalla(posicion);
            if (fondo != null) {
                setBackground(fondo);
                setForeground(Color.BLACK);
            } else {
                setBackground(tabla.getBackground());
                setForeground(posicion == null ? TorneoRenderer.GRIS : tabla.getForeground());
            }
        }
        return this;
    }

    public static Color colorMedalla(Object posicion) {
        if (posicion instanceof Integer p) {
            return switch (p) {
                case 1 -> ORO;
                case 2 -> PLATA;
                case 3 -> BRONCE;
                default -> null;
            };
        }
        return null;
    }
}
