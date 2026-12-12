/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
/**
 *
 * @author Sergio 
 */

// Icono de medalla dibujado: un círculo del color de la medalla con el número de la posición dentro.
 
public class MedallaIcon implements Icon {

    private final int posicion;
    private final Color color;
    private final int tam;

    public MedallaIcon(int posicion, Color color, int tam) {
        this.posicion = posicion;
        this.color = color;
        this.tam = tam;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(color);
        g2.fillOval(x + 1, y + 1, tam - 2, tam - 2);
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x + 1, y + 1, tam - 3, tam - 3);

        String texto = String.valueOf(posicion);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tam / 2));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (tam - fm.stringWidth(texto)) / 2;
        int ty = y + (tam - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(Color.BLACK);
        g2.drawString(texto, tx, ty);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return tam;
    }

    @Override
    public int getIconHeight() {
        return tam;
    }
}
