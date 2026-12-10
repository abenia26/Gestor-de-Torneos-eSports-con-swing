/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.EquipoDAO;
import es.izquierdofp.tourneymanager.datos.EstadisticasDAO;
import es.izquierdofp.tourneymanager.datos.InscripcionDAO;
import es.izquierdofp.tourneymanager.datos.TorneoDAO;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author Sergio
 */
public class DialogoInscripcion extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DialogoInscripcion.class.getName());
    
    private static final int MAX_EQUIPOS = 16;

    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final TorneoDAO torneoDAO = new TorneoDAO();
    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();
    private final Inscripcion inscripcion;
    private boolean guardado = false;

    public DialogoInscripcion(java.awt.Frame parent, Inscripcion inscripcion) {
        super(parent, true);
        this.inscripcion = inscripcion;
        initComponents();
        configurar();
        if (inscripcion != null) {
            cargarDatos();
        }
        actualizarPlazas();
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void configurar() {
        setTitle(inscripcion == null ? "Inscribir equipo en torneo" : "Editar posición");

        cmbEquipo.setModel(new DefaultComboBoxModel<>(equipoDAO.listar().toArray(new Equipo[0])));
        cmbTorneo.setModel(new DefaultComboBoxModel<>(torneoDAO.listar().toArray(new Torneo[0])));

        spnPosicion.setModel(new SpinnerNumberModel(1, 1, MAX_EQUIPOS, 1));
        chkSinJugar.setSelected(true);
        spnPosicion.setEnabled(false);
        chkSinJugar.addActionListener(e -> spnPosicion.setEnabled(!chkSinJugar.isSelected()));

        cmbTorneo.addActionListener(e -> actualizarPlazas());

        lblError.setForeground(new Color(220, 53, 69));
        lblError.setText(" ");
        getRootPane().setDefaultButton(btnGuardar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void cargarDatos() {
        seleccionarPorId(cmbEquipo, inscripcion.getEquipoId());
        seleccionarPorId(cmbTorneo, inscripcion.getTorneoId());
  
        cmbEquipo.setEnabled(false);
        cmbTorneo.setEnabled(false);
        if (inscripcion.getPosicion() != null) {
            chkSinJugar.setSelected(false);
            spnPosicion.setEnabled(true);
            spnPosicion.setValue(inscripcion.getPosicion());
        }
    }

    private void seleccionarPorId(javax.swing.JComboBox<?> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            int idItem = (item instanceof Equipo e) ? e.getId() : ((Torneo) item).getId();
            if (idItem == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void actualizarPlazas() {
        Torneo t = (Torneo) cmbTorneo.getSelectedItem();
        if (t == null) {
            lblPlazas.setText("-");
            return;
        }
        int inscritos = estadisticasDAO.equiposInscritos(t.getId());
        lblPlazas.setText(inscritos + " / " + MAX_EQUIPOS + (inscritos >= MAX_EQUIPOS ? "  (lleno)" : ""));
        lblPlazas.setForeground(inscritos >= MAX_EQUIPOS ? new Color(220, 53, 69) : lblEquipo.getForeground());
    }

    private void guardar() {
        lblError.setText(" ");
        Equipo equipo = (Equipo) cmbEquipo.getSelectedItem();
        Torneo torneo = (Torneo) cmbTorneo.getSelectedItem();
        if (equipo == null || torneo == null) {
            lblError.setText("Elige un equipo y un torneo.");
            return;
        }

        Integer posicion = null;
        if (!chkSinJugar.isSelected()) {
            try {
                spnPosicion.commitEdit();
                posicion = (Integer) spnPosicion.getValue();
            } catch (ParseException e) {
                lblError.setText("La posición debe ser un número entre 1 y " + MAX_EQUIPOS + ".");
                return;
            }
        }

        Inscripcion i = (inscripcion != null) ? inscripcion : new Inscripcion();
        i.setEquipoId(equipo.getId());
        i.setTorneoId(torneo.getId());
        i.setPosicion(posicion);

        boolean ok = (inscripcion == null) ? inscripcionDAO.insertar(i) > 0 : inscripcionDAO.actualizar(i);
        if (!ok) {
            String motivo = explicarRechazo(i, equipo, torneo);
            lblError.setText("<html>" + motivo + "</html>");
            JOptionPane.showMessageDialog(this, motivo, "No se puede guardar", JOptionPane.WARNING_MESSAGE);
            pack();
            return;
        }
        guardado = true;
        dispose();
    }

    private String explicarRechazo(Inscripcion i, Equipo equipo, Torneo torneo) {
        List<Inscripcion> delTorneo = inscripcionDAO.listarPorTorneo(torneo.getId());
        for (Inscripcion otra : delTorneo) {
            if (otra.getId() != i.getId() && otra.getEquipoId() == equipo.getId()) {
                return equipo.getNombre() + " ya está inscrito en " + torneo.getNombre() + ".";
            }
        }
        if (inscripcion == null && delTorneo.size() >= MAX_EQUIPOS) {
            return "El torneo " + torneo.getNombre() + " ya tiene " + MAX_EQUIPOS + " equipos (es el máximo).";
        }
        if (i.getPosicion() != null) {
            for (Inscripcion otra : delTorneo) {
                if (otra.getId() != i.getId() && i.getPosicion().equals(otra.getPosicion())) {
                    Equipo e = equipoDAO.obtener(otra.getEquipoId());
                    return "La posición " + i.getPosicion() + " ya la tiene " + (e != null ? e.getNombre() : "otro equipo")
                            + ". En un torneo no puede haber dos equipos con la misma posición.";
                }
            }
        }
        return "No se ha podido guardar la inscripción.";
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblError = new javax.swing.JLabel();
        panelCampos = new javax.swing.JPanel();
        lblEquipo = new javax.swing.JLabel();
        cmbEquipo = new javax.swing.JComboBox<>();
        lblTorneo = new javax.swing.JLabel();
        cmbTorneo = new javax.swing.JComboBox<>();
        lblInscritos = new javax.swing.JLabel();
        lblPlazas = new javax.swing.JLabel();
        lblPosicion = new javax.swing.JLabel();
        spnPosicion = new javax.swing.JSpinner();
        lblVacio = new javax.swing.JLabel();
        chkSinJugar = new javax.swing.JCheckBox();
        panelBotones = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().add(lblError, java.awt.BorderLayout.NORTH);

        panelCampos.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panelCampos.setLayout(new java.awt.GridLayout(5, 2, 10, 8));

        lblEquipo.setText("Equipo:");
        panelCampos.add(lblEquipo);

        cmbEquipo.setModel(new javax.swing.DefaultComboBoxModel<>());
        panelCampos.add(cmbEquipo);

        lblTorneo.setText("Torneo:");
        panelCampos.add(lblTorneo);

        cmbTorneo.setModel(new javax.swing.DefaultComboBoxModel<>());
        panelCampos.add(cmbTorneo);

        lblInscritos.setText("Inscritos:");
        panelCampos.add(lblInscritos);
        panelCampos.add(lblPlazas);

        lblPosicion.setText("Posición:");
        panelCampos.add(lblPosicion);
        panelCampos.add(spnPosicion);
        panelCampos.add(lblVacio);

        chkSinJugar.setText("Sin jugar");
        panelCampos.add(chkSinJugar);

        getContentPane().add(panelCampos, java.awt.BorderLayout.CENTER);

        panelBotones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);
        panelBotones.add(btnGuardar);

        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);
        panelBotones.add(btnCancelar);

        getContentPane().add(panelBotones, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JCheckBox chkSinJugar;
    private javax.swing.JComboBox<Equipo> cmbEquipo;
    private javax.swing.JComboBox<Torneo> cmbTorneo;
    private javax.swing.JLabel lblEquipo;
    private javax.swing.JLabel lblError;
    private javax.swing.JLabel lblInscritos;
    private javax.swing.JLabel lblPlazas;
    private javax.swing.JLabel lblPosicion;
    private javax.swing.JLabel lblTorneo;
    private javax.swing.JLabel lblVacio;
    private javax.swing.JPanel panelBotones;
    private javax.swing.JPanel panelCampos;
    private javax.swing.JSpinner spnPosicion;
    // End of variables declaration//GEN-END:variables
}
