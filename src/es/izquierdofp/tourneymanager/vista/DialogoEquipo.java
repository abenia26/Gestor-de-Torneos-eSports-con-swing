/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.EquipoDAO;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.text.ParseException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Diálogo modal para dar de alta o editar un equipo. Guarda directamente en
 * la base de datos con EquipoDAO.
 *
 * @author Abenia
 */
public class DialogoEquipo extends JDialog {

    private static final int TAM_LOGO = 96;

    private JTextField txtNombre;
    private JTextField txtCiudad;
    private JSpinner spnFundacion;
    private JLabel lblLogo;
    private JButton btnElegirLogo;
    private JButton btnQuitarLogo;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private final EquipoDAO equipoDAO = new EquipoDAO();
    private Equipo equipo;
    private String rutaLogo;
    private boolean esNuevo;
    private boolean guardado = false;

    public DialogoEquipo(Frame parent, Equipo equipoAEditar) {
        super(parent, true);
        initUI();

        if (equipoAEditar != null) {
            equipo = equipoAEditar;
            esNuevo = false;
            setTitle("Editar equipo");
            rellenarCampos();
        } else {
            equipo = new Equipo();
            esNuevo = true;
            setTitle("Nuevo equipo");
        }
        pack();
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        JPanel pCampos = new JPanel(new GridLayout(3, 2, 8, 8));

        txtNombre = new JTextField(22);
        pCampos.add(new JLabel("Nombre *:"));
        pCampos.add(txtNombre);

        txtCiudad = new JTextField(22);
        pCampos.add(new JLabel("Ciudad *:"));
        pCampos.add(txtCiudad);

        spnFundacion = new JSpinner(new SpinnerNumberModel(2020, 1990, 2100, 1));
        // Sin separador de miles (que no salga "2.020")
        spnFundacion.setEditor(new JSpinner.NumberEditor(spnFundacion, "#"));
        pCampos.add(new JLabel("Fundación:"));
        pCampos.add(spnFundacion);

        // Zona del logo: vista previa + botones
        lblLogo = new JLabel("Sin logo", SwingConstants.CENTER);
        lblLogo.setPreferredSize(new Dimension(TAM_LOGO + 10, TAM_LOGO + 10));
        lblLogo.setBorder(BorderFactory.createEtchedBorder());

        btnElegirLogo = new JButton("Elegir logo...");
        btnQuitarLogo = new JButton("Quitar logo");
        JPanel pBotonesLogo = new JPanel(new GridLayout(2, 1, 4, 4));
        pBotonesLogo.add(btnElegirLogo);
        pBotonesLogo.add(btnQuitarLogo);

        JPanel pLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pLogo.setBorder(BorderFactory.createTitledBorder("Logo"));
        pLogo.add(lblLogo);
        pLogo.add(pBotonesLogo);

        JPanel pCentro = new JPanel(new BorderLayout(0, 10));
        pCentro.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        pCentro.add(pCampos, BorderLayout.NORTH);
        pCentro.add(pLogo, BorderLayout.CENTER);

        btnGuardar = new JButton("Guardar");
        btnCancelar = new JButton("Cancelar");
        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pBotones.add(btnCancelar);
        pBotones.add(btnGuardar);

        btnElegirLogo.addActionListener(e -> elegirLogo());
        btnQuitarLogo.addActionListener(e -> mostrarLogo(null));
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnGuardar);

        add(pCentro, BorderLayout.CENTER);
        add(pBotones, BorderLayout.SOUTH);
        setResizable(false);
    }

    private void rellenarCampos() {
        txtNombre.setText(equipo.getNombre());
        txtCiudad.setText(equipo.getCiudad());
        spnFundacion.setValue(equipo.getFundacion());
        mostrarLogo(equipo.getLogo());
    }

    private void elegirLogo() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elegir logo del equipo");
        selector.setFileFilter(new FileNameExtensionFilter(
                "Imágenes (png, jpg, gif)", "png", "jpg", "jpeg", "gif"));
        selector.setAcceptAllFileFilterUsed(false);
        if (rutaLogo != null) {
            selector.setCurrentDirectory(new File(rutaLogo).getParentFile());
        }
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            mostrarLogo(selector.getSelectedFile().getAbsolutePath());
        }
    }

    // Guarda la ruta y pinta la imagen escalada en el JLabel
    private void mostrarLogo(String ruta) {
        rutaLogo = ruta;
        if (ruta == null || ruta.isEmpty() || !new File(ruta).exists()) {
            lblLogo.setIcon(null);
            lblLogo.setText(ruta == null || ruta.isEmpty() ? "Sin logo" : "No encontrado");
            return;
        }
        ImageIcon original = new ImageIcon(ruta);
        int ancho = original.getIconWidth();
        int alto = original.getIconHeight();
        if (ancho <= 0 || alto <= 0) {
            lblLogo.setIcon(null);
            lblLogo.setText("No válido");
            return;
        }
        // Escalamos manteniendo la proporción para que quepa en TAM_LOGO
        double escala = Math.min((double) TAM_LOGO / ancho, (double) TAM_LOGO / alto);
        int nuevoAncho = (int) (ancho * escala);
        int nuevoAlto = (int) (alto * escala);
        Image escalada = original.getImage().getScaledInstance(nuevoAncho, nuevoAlto, Image.SCALE_SMOOTH);
        lblLogo.setText(null);
        lblLogo.setIcon(new ImageIcon(escalada));
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String ciudad = txtCiudad.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El nombre del equipo es obligatorio.", "Falta un dato", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }
        if (ciudad.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La ciudad es obligatoria.", "Falta un dato", JOptionPane.WARNING_MESSAGE);
            txtCiudad.requestFocus();
            return;
        }
        // Si se ha escrito a mano un año fuera de rango, commitEdit lanza ParseException
        try {
            spnFundacion.commitEdit();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "El año de fundación debe ser un número entre 1990 y 2100.", "Dato no válido", JOptionPane.WARNING_MESSAGE);
            spnFundacion.requestFocus();
            return;
        }

        equipo.setNombre(nombre);
        equipo.setCiudad(ciudad);
        equipo.setFundacion((Integer) spnFundacion.getValue());
        equipo.setLogo(rutaLogo);

        if (esNuevo) {
            if (equipoDAO.insertar(equipo) == -1) {
                JOptionPane.showMessageDialog(this,
                        "No se ha podido crear el equipo.\n¿Ya existe un equipo llamado \"" + nombre + "\"?",
                        "Error al guardar", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            if (!equipoDAO.actualizar(equipo)) {
                JOptionPane.showMessageDialog(this,
                        "No se han podido guardar los cambios.\n¿Ya existe otro equipo llamado \"" + nombre + "\"?",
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

    public Equipo getEquipo() {
        return equipo;
    }
}
