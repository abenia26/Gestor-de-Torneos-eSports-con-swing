/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
/**
 *
 * @author Sergio
 */
public class TorneoRenderer extends DefaultTableCellRenderer {

    public static final Color GRIS = new Color(140, 140, 140);
    public static final Color NARANJA = new Color(230, 126, 34);
    public static final Color VERDE = new Color(39, 174, 96);

    private final NumberFormat formatoEuros = NumberFormat.getCurrencyInstance(Locale.of("es", "ES"));

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
            boolean foco, int fila, int columna) {

        Object mostrar = valor;
        if (valor instanceof Double premio) {
            mostrar = formatoEuros.format(premio);
        }
        super.getTableCellRendererComponent(tabla, mostrar, seleccionada, foco, fila, columna);
        setHorizontalAlignment(valor instanceof Double ? SwingConstants.RIGHT : SwingConstants.LEFT);

        if (!seleccionada) {
            int filaModelo = tabla.convertRowIndexToModel(fila);
            Object fecha = tabla.getModel().getValueAt(filaModelo, 2);
            setForeground(colorPorFecha(String.valueOf(fecha)));
        }
        setFont(getFont().deriveFont(columna == 2 ? Font.BOLD : Font.PLAIN));
        return this;
    }

    public static Color colorPorFecha(String texto) {
        try {
            LocalDate fecha = LocalDate.parse(texto);
            LocalDate hoy = LocalDate.now();
            if (fecha.isBefore(hoy)) {
                return GRIS;
            }
            if (!fecha.isAfter(hoy.plusDays(7))) {
                return NARANJA;
            }
            return VERDE;
        } catch (DateTimeParseException e) {
            return GRIS;
        }
    }
}