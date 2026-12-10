/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.JuegoDAO;
import es.izquierdofp.tourneymanager.datos.TorneoDAO;
import es.izquierdofp.tourneymanager.modelo.Juego;
import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author Sergio
 */
public class DialogoTorneo extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DialogoTorneo.class.getName());

     private final TorneoDAO torneoDAO = new TorneoDAO();
    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final Torneo torneo;      
    private boolean guardado = false;

    public DialogoTorneo(java.awt.Frame parent, Torneo torneo) {
        super(parent, true);          
        this.torneo = torneo;
        initComponents();
        configurar();
        if (torneo != null) {
            cargarDatos();
        }
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void configurar() {
        setTitle(torneo == null ? "Nuevo torneo" : "Editar torneo");

        cmbJuego.setModel(new DefaultComboBoxModel<>(juegoDAO.listar().toArray(new Juego[0])));

        spnPremio.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000.0, 50.0));
        spnPremio.setEditor(new JSpinner.NumberEditor(spnPremio, "#,##0.00"));

        txtFecha.putClientProperty("JTextField.placeholderText", "AAAA-MM-DD");
        lblError.setForeground(new Color(220, 53, 69));
        lblError.setText(" ");

        getRootPane().setDefaultButton(btnGuardar); 
        getRootPane().registerKeyboardAction(e -> dispose(),   
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void cargarDatos() {
        txtNombre.setText(torneo.getNombre());
        for (int i = 0; i < cmbJuego.getItemCount(); i++) {
            if (cmbJuego.getItemAt(i).getId() == torneo.getJuegoId()) {
                cmbJuego.setSelectedIndex(i);
            }
        }
        txtFecha.setText(torneo.getFecha());
        spnPremio.setValue(torneo.getPremio());
        chkOnline.setSelected(torneo.isOnline());
    }

    private void guardar() {
        limpiarErrores();
        StringBuilder errores = new StringBuilder();

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            marcarError(txtNombre, errores, "El nombre es obligatorio.");
        }

        Juego juego = (Juego) cmbJuego.getSelectedItem();
        if (juego == null) {
            marcarError(cmbJuego, errores, "Elige un juego.");
        }

        String fecha = txtFecha.getText().trim();
        if (!fechaValida(fecha)) {
            marcarError(txtFecha, errores, "La fecha debe ser una fecha real con formato AAAA-MM-DD (p. ej. 2026-12-31).");
        }

        double premio = 0;
        try {
            spnPremio.commitEdit();   
            premio = ((Number) spnPremio.getValue()).doubleValue();
        } catch (ParseException e) {
            marcarError(spnPremio, errores, "El premio debe ser un número mayor o igual que 0.");
        }

        if (errores.length() > 0) {
            lblError.setText("<html>" + errores + "</html>");
            pack();
            return;
        }

        Torneo t = (torneo != null) ? torneo : new Torneo();
        t.setNombre(nombre);
        t.setJuegoId(juego.getId());
        t.setFecha(fecha);
        t.setPremio(premio);
        t.setOnline(chkOnline.isSelected());

        boolean ok = (torneo == null) ? torneoDAO.insertar(t) > 0 : torneoDAO.actualizar(t);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "No se ha podido guardar el torneo.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        guardado = true;
        dispose();
    }

    private boolean fechaValida(String texto) {
        if (!texto.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }
        try {
            LocalDate.parse(texto);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void marcarError(JComponent campo, StringBuilder errores, String mensaje) {
        campo.putClientProperty("JComponent.outline", "error");
        errores.append("• ").append(mensaje).append("<br>");
    }

    private void limpiarErrores() {
        for (JComponent c : new JComponent[]{txtNombre, cmbJuego, txtFecha, spnPremio}) {
            c.putClientProperty("JComponent.outline", null);
        }
        lblError.setText(" ");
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
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblJuego = new javax.swing.JLabel();
        cmbJuego = new javax.swing.JComboBox<>();
        lblFecha = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        lblPremio = new javax.swing.JLabel();
        spnPremio = new javax.swing.JSpinner();
        lblOnline = new javax.swing.JLabel();
        chkOnline = new javax.swing.JCheckBox();
        panelBotones = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().add(lblError, java.awt.BorderLayout.NORTH);

        panelCampos.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panelCampos.setLayout(new java.awt.GridLayout(5, 2, 10, 8));

        lblNombre.setText("Nombre:");
        panelCampos.add(lblNombre);

        txtNombre.setColumns(20);
        panelCampos.add(txtNombre);

        lblJuego.setText("Juego:");
        panelCampos.add(lblJuego);

        cmbJuego.setModel(new javax.swing.DefaultComboBoxModel<>());
        panelCampos.add(cmbJuego);
        panelCampos.add(lblFecha);

        txtFecha.setText("Fecha (AAAA-MM-DD):");
        panelCampos.add(txtFecha);

        lblPremio.setText("Premio (€):");
        panelCampos.add(lblPremio);
        panelCampos.add(spnPremio);

        lblOnline.setText("Online:");
        panelCampos.add(lblOnline);

        chkOnline.setText("Se juega online");
        panelCampos.add(chkOnline);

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
    private javax.swing.JCheckBox chkOnline;
    private javax.swing.JComboBox<Juego> cmbJuego;
    private javax.swing.JLabel lblError;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblJuego;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblOnline;
    private javax.swing.JLabel lblPremio;
    private javax.swing.JPanel panelBotones;
    private javax.swing.JPanel panelCampos;
    private javax.swing.JSpinner spnPremio;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}