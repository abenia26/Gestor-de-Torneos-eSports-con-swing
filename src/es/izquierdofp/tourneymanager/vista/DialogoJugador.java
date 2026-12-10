/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.JugadorDAO;
import es.izquierdofp.tourneymanager.datos.RolDAO;
import es.izquierdofp.tourneymanager.modelo.Jugador;
import es.izquierdofp.tourneymanager.modelo.Rol;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.text.ParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Diálogo modal para añadir o editar un jugador de un equipo. Guarda
 * directamente en la base de datos con JugadorDAO.
 *
 * @author Abenia
 */
public class DialogoJugador extends JDialog {

    private static final int MAX_JUGADORES = 7;

    private JTextField txtNick;
    private JTextField txtNombre;
    private JSpinner spnEdad;
    private JComboBox<Rol> cmbRol;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private final JugadorDAO jugadorDAO = new JugadorDAO();
    private final RolDAO rolDAO = new RolDAO();
    private Jugador jugador;
    private boolean esNuevo;
    private boolean guardado = false;

    /**
     * @param parent ventana padre
     * @param equipoId equipo al que pertenece el jugador
     * @param jugadorAEditar null para un jugador nuevo
     */
    public DialogoJugador(Frame parent, int equipoId, Jugador jugadorAEditar) {
        super(parent, true);
        initUI();

        if (jugadorAEditar != null) {
            jugador = jugadorAEditar;
            esNuevo = false;
            setTitle("Editar jugador");
            rellenarCampos();
        } else {
            jugador = new Jugador();
            jugador.setEquipoId(equipoId);
            esNuevo = true;
            setTitle("Nuevo jugador");
        }
        pack();
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        JPanel pCampos = new JPanel(new GridLayout(4, 2, 8, 8));
        pCampos.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        txtNick = new JTextField(20);
        pCampos.add(new JLabel("Nick *:"));
        pCampos.add(txtNick);

        txtNombre = new JTextField(20);
        pCampos.add(new JLabel("Nombre *:"));
        pCampos.add(txtNombre);

        spnEdad = new JSpinner(new SpinnerNumberModel(18, 14, 60, 1));
        pCampos.add(new JLabel("Edad:"));
        pCampos.add(spnEdad);

        // Roles cargados desde la BD (Rol.toString() devuelve el nombre)
        cmbRol = new JComboBox<>();
        for (Rol r : rolDAO.listar()) {
            cmbRol.addItem(r);
        }
        pCampos.add(new JLabel("Rol *:"));
        pCampos.add(cmbRol);

        btnGuardar = new JButton("Guardar");
        btnCancelar = new JButton("Cancelar");
        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pBotones.add(btnCancelar);
        pBotones.add(btnGuardar);

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnGuardar);

        add(pCampos, BorderLayout.CENTER);
        add(pBotones, BorderLayout.SOUTH);
        setResizable(false);
    }

    private void rellenarCampos() {
        txtNick.setText(jugador.getNick());
        txtNombre.setText(jugador.getNombre());
        spnEdad.setValue(jugador.getEdad());
        // Seleccionamos en el combo el rol que tiene el jugador
        for (int i = 0; i < cmbRol.getItemCount(); i++) {
            if (cmbRol.getItemAt(i).getId() == jugador.getRolId()) {
                cmbRol.setSelectedIndex(i);
                break;
            }
        }
    }

    private void guardar() {
        String nick = txtNick.getText().trim();
        String nombre = txtNombre.getText().trim();
        Rol rol = (Rol) cmbRol.getSelectedItem();

        if (nick.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El nick es obligatorio.", "Falta un dato", JOptionPane.WARNING_MESSAGE);
            txtNick.requestFocus();
            return;
        }
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El nombre es obligatorio.", "Falta un dato", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }
        // Si se ha escrito a mano una edad fuera de rango, commitEdit lanza ParseException
        try {
            spnEdad.commitEdit();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "La edad debe ser un número entre 14 y 60.", "Dato no válido", JOptionPane.WARNING_MESSAGE);
            spnEdad.requestFocus();
            return;
        }
        if (rol == null) {
            JOptionPane.showMessageDialog(this,
                    "No hay roles creados. Añade uno en Edición > Catálogos.",
                    "Falta un dato", JOptionPane.WARNING_MESSAGE);
            return;
        }

        jugador.setNick(nick);
        jugador.setNombre(nombre);
        jugador.setEdad((Integer) spnEdad.getValue());
        jugador.setRolId(rol.getId());

        if (esNuevo) {
            if (jugadorDAO.insertar(jugador) == -1) {
                // Miramos cuál de las dos causas ha sido para dar un mensaje claro
                int enEquipo = jugadorDAO.listarPorEquipo(jugador.getEquipoId()).size();
                String motivo;
                if (enEquipo >= MAX_JUGADORES) {
                    motivo = "El equipo ya tiene " + MAX_JUGADORES + " jugadores, que es el máximo.";
                } else {
                    motivo = "Ya existe un jugador con el nick \"" + nick + "\".";
                }
                JOptionPane.showMessageDialog(this,
                        "No se ha podido añadir el jugador.\n" + motivo,
                        "Error al guardar", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            if (!jugadorDAO.actualizar(jugador)) {
                JOptionPane.showMessageDialog(this,
                        "No se han podido guardar los cambios.\n¿Ya existe otro jugador con el nick \"" + nick + "\"?",
                        "Error al guardar", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        guardado = true;
        dispose();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Jugador getJugador() {
        return jugador;
    }
}
