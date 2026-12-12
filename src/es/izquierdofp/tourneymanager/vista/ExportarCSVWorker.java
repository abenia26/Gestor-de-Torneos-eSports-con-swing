/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import java.awt.Component;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
/**
 *
 * @author Sergio
 */

//  Escribe una tabla en un archivo .csv en segundo plano copiando los datos

public class ExportarCSVWorker extends SwingWorker<Integer, Void> {

    private final Component padre;
    private final File archivo;
    private final List<String[]> lineas = new ArrayList<>();

    public ExportarCSVWorker(Component padre, JTable tabla, File archivo) {
        this.padre = padre;
        this.archivo = archivo;

        int numCols = tabla.getColumnCount();
        String[] cabecera = new String[numCols];
        for (int c = 0; c < numCols; c++) {
            cabecera[c] = tabla.getColumnName(c);
        }
        lineas.add(cabecera);

        for (int f = 0; f < tabla.getRowCount(); f++) {
            String[] fila = new String[numCols];
            for (int c = 0; c < numCols; c++) {
                fila[c] = aTexto(tabla.getValueAt(f, c));
            }
            lineas.add(fila);
        }
    }

    @Override
    protected Integer doInBackground() throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(archivo.toPath(), StandardCharsets.UTF_8)) {
            w.write('\uFEFF'); 
            for (String[] fila : lineas) {
                for (int c = 0; c < fila.length; c++) {
                    if (c > 0) {
                        w.write(';');
                    }
                    w.write(escapar(fila[c]));
                }
                w.newLine();
            }
        }
        return lineas.size() - 1;
    }

    @Override
    protected void done() {
        try {
            int filas = get();
            JOptionPane.showMessageDialog(padre,
                    "Se han exportado " + filas + " filas a:\n" + archivo.getAbsolutePath(),
                    "Exportar CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (InterruptedException | ExecutionException e) {
            JOptionPane.showMessageDialog(padre,
                    "No se ha podido exportar el archivo:\n" + e.getCause().getMessage(),
                    "Exportar CSV", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String aTexto(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof javax.swing.Icon) {
            return "";
        }
        if (valor instanceof Boolean b) {
            return b ? "Sí" : "No";
        }
        return valor.toString();
    }

    private static String escapar(String texto) {
        if (texto.contains(";") || texto.contains("\"") || texto.contains("\n")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
