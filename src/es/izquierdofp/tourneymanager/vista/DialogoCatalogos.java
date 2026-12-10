/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.JuegoDAO;
import es.izquierdofp.tourneymanager.datos.RolDAO;
import es.izquierdofp.tourneymanager.modelo.Juego;
import es.izquierdofp.tourneymanager.modelo.Rol;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Diálogo modal (Edición > Catálogos) para gestionar las tablas auxiliares
 * juego y rol: añadir, renombrar y borrar.
 *
 * @author Abenia
 */
public class DialogoCatalogos extends JDialog {

    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final RolDAO rolDAO = new RolDAO();

    private final DefaultListModel<Juego> modeloJuegos = new DefaultListModel<>();
    private final DefaultListModel<Rol> modeloRoles = new DefaultListModel<>();
    private JList<Juego> listaJuegos;
    private JList<Rol> listaRoles;

    private boolean huboCambios = false;

    public DialogoCatalogos(Frame parent) {
        super(parent, "Catálogos", true);
        initUI();
        cargarJuegos();
        cargarRoles();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        listaJuegos = new JList<>(modeloJuegos);
        listaRoles = new JList<>(modeloRoles);

        JButton btnAnyadirJuego = new JButton("Añadir");
        JButton btnRenombrarJuego = new JButton("Renombrar");
        JButton btnBorrarJuego = new JButton("Borrar");
        btnAnyadirJuego.addActionListener(e -> anyadirJuego());
        btnRenombrarJuego.addActionListener(e -> renombrarJuego());
        btnBorrarJuego.addActionListener(e -> borrarJuego());

        JButton btnAnyadirRol = new JButton("Añadir");
        JButton btnRenombrarRol = new JButton("Renombrar");
        JButton btnBorrarRol = new JButton("Borrar");
        btnAnyadirRol.addActionListener(e -> anyadirRol());
        btnRenombrarRol.addActionListener(e -> renombrarRol());
        btnBorrarRol.addActionListener(e -> borrarRol());

        JPanel pListas = new JPanel(new GridLayout(1, 2, 12, 0));
        pListas.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        pListas.add(crearPanel("Juegos", listaJuegos, btnAnyadirJuego, btnRenombrarJuego, btnBorrarJuego));
        pListas.add(crearPanel("Roles", listaRoles, btnAnyadirRol, btnRenombrarRol, btnBorrarRol));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel pCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pCerrar.add(btnCerrar);

        add(pListas, BorderLayout.CENTER);
        add(pCerrar, BorderLayout.SOUTH);
    }

    // Panel con título, la lista y sus tres botones debajo
    private JPanel crearPanel(String titulo, JList<?> lista, JButton btnAnyadir, JButton btnRenombrar, JButton btnBorrar) {
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(220, 200));

        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        pBotones.add(btnAnyadir);
        pBotones.add(btnRenombrar);
        pBotones.add(btnBorrar);

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(pBotones, BorderLayout.SOUTH);
        return panel;
    }

    // Pide un nombre con JOptionPane. Devuelve null si se cancela o está vacío.
    private String pedirNombre(String mensaje, String valorInicial) {
        String texto = (String) JOptionPane.showInputDialog(this, mensaje, "Catálogos",
                JOptionPane.PLAIN_MESSAGE, null, null, valorInicial);
        if (texto == null) {
            return null;
        }
        texto = texto.trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío.",
                    "Falta un dato", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return texto;
    }

    private boolean confirmarBorrado(String nombre) {
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres borrar \"" + nombre + "\"?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return resp == JOptionPane.YES_OPTION;
    }

    // ---------- Juegos ----------
    private void cargarJuegos() {
        modeloJuegos.clear();
        for (Juego j : juegoDAO.listar()) {
            modeloJuegos.addElement(j);
        }
    }

    private void anyadirJuego() {
        String nombre = pedirNombre("Nombre del nuevo juego:", "");
        if (nombre == null) {
            return;
        }
        Juego j = new Juego();
        j.setNombre(nombre);
        if (juegoDAO.insertar(j) == -1) {
            JOptionPane.showMessageDialog(this, "No se ha podido añadir. ¿Ya existe el juego \"" + nombre + "\"?",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        huboCambios = true;
        cargarJuegos();
    }

    private void renombrarJuego() {
        Juego j = listaJuegos.getSelectedValue();
        if (j == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un juego de la lista.");
            return;
        }
        String nombre = pedirNombre("Nuevo nombre del juego:", j.getNombre());
        if (nombre == null) {
            return;
        }
        String anterior = j.getNombre();
        j.setNombre(nombre);
        if (!juegoDAO.actualizar(j)) {
            j.setNombre(anterior);
            JOptionPane.showMessageDialog(this, "No se ha podido renombrar. ¿Ya existe el juego \"" + nombre + "\"?",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        huboCambios = true;
        cargarJuegos();
    }

    private void borrarJuego() {
        Juego j = listaJuegos.getSelectedValue();
        if (j == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un juego de la lista.");
            return;
        }
        if (!confirmarBorrado(j.getNombre())) {
            return;
        }
        if (!juegoDAO.eliminar(j.getId())) {
            JOptionPane.showMessageDialog(this,
                    "No se puede borrar \"" + j.getNombre() + "\" porque está en uso por algún torneo.",
                    "Valor en uso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        huboCambios = true;
        cargarJuegos();
    }

    // ---------- Roles ----------
    private void cargarRoles() {
        modeloRoles.clear();
        for (Rol r : rolDAO.listar()) {
            modeloRoles.addElement(r);
        }
    }

    private void anyadirRol() {
        String nombre = pedirNombre("Nombre del nuevo rol:", "");
        if (nombre == null) {
            return;
        }
        Rol r = new Rol();
        r.setNombre(nombre);
        if (rolDAO.insertar(r) == -1) {
            JOptionPane.showMessageDialog(this, "No se ha podido añadir. ¿Ya existe el rol \"" + nombre + "\"?",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        huboCambios = true;
        cargarRoles();
    }

    private void renombrarRol() {
        Rol r = listaRoles.getSelectedValue();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un rol de la lista.");
            return;
        }
        String nombre = pedirNombre("Nuevo nombre del rol:", r.getNombre());
        if (nombre == null) {
            return;
        }
        String anterior = r.getNombre();
        r.setNombre(nombre);
        if (!rolDAO.actualizar(r)) {
            r.setNombre(anterior);
            JOptionPane.showMessageDialog(this, "No se ha podido renombrar. ¿Ya existe el rol \"" + nombre + "\"?",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        huboCambios = true;
        cargarRoles();
    }

    private void borrarRol() {
        Rol r = listaRoles.getSelectedValue();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un rol de la lista.");
            return;
        }
        if (!confirmarBorrado(r.getNombre())) {
            return;
        }
        if (!rolDAO.eliminar(r.getId())) {
            JOptionPane.showMessageDialog(this,
                    "No se puede borrar \"" + r.getNombre() + "\" porque lo tiene asignado algún jugador.",
                    "Valor en uso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        huboCambios = true;
        cargarRoles();
    }

    /** Para que la ventana principal sepa si tiene que recargar nombres. */
    public boolean isHuboCambios() {
        return huboCambios;
    }
}
