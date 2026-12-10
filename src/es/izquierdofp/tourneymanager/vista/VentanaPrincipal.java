/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.EquipoDAO;
import es.izquierdofp.tourneymanager.datos.EstadisticasDAO;
import es.izquierdofp.tourneymanager.datos.InscripcionDAO;
import es.izquierdofp.tourneymanager.datos.JuegoDAO;
import es.izquierdofp.tourneymanager.datos.TorneoDAO;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import es.izquierdofp.tourneymanager.modelo.Juego;
import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author Abenia
 */
public class VentanaPrincipal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());

    /**
     * Creates new form VentanaPrincipal
     */
    private final TorneoDAO torneoDAO = new TorneoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();

    private final TorneoTableModel modeloTorneos = new TorneoTableModel();
    private final InscripcionTableModel modeloInscripciones = new InscripcionTableModel();
    private TableRowSorter<TorneoTableModel> sorterTorneos;
    private TableRowSorter<InscripcionTableModel> sorterInscripciones;

    private final NumberFormat formatoEuros = NumberFormat.getCurrencyInstance(Locale.of("es", "ES"));

    public VentanaPrincipal() {
        initComponents();
        configurarVentana();
        configurarTablaTorneos();
        configurarTablaInscripciones();
        configurarBuscadores();
        refrescarTodo();
    }
    
    private void configurarVentana() {
        setTitle("TourneyManager · Aragón eSports Club");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        lblLeyendaTorneos.setText("<html>&nbsp;&nbsp;<font color='#8c8c8c'>● Pasado</font>" 
                + "&nbsp;&nbsp;<font color='#e67e22'>● Próximos 7 días</font>" 
                + "&nbsp;&nbsp;<font color='#27ae60'>● Más adelante</font></html>");
    }
    
    private void configurarTablaTorneos() {
        tablaTorneos.setModel(modeloTorneos);
        sorterTorneos = new TableRowSorter<>(modeloTorneos);
        tablaTorneos.setRowSorter(sorterTorneos);

        TorneoRenderer renderer = new TorneoRenderer();
        tablaTorneos.setDefaultRenderer(Object.class, renderer);
        tablaTorneos.setDefaultRenderer(String.class, renderer);
        tablaTorneos.setDefaultRenderer(Double.class, renderer);
        prepararTabla(tablaTorneos);
    }
    
    private void configurarTablaInscripciones() {
        tablaInscripciones.setModel(modeloInscripciones);
        sorterInscripciones = new TableRowSorter<>(modeloInscripciones);
        tablaInscripciones.setRowSorter(sorterInscripciones);

        InscripcionRenderer renderer = new InscripcionRenderer();
        tablaInscripciones.setDefaultRenderer(Object.class, renderer);
        tablaInscripciones.setDefaultRenderer(String.class, renderer);
        tablaInscripciones.setDefaultRenderer(Integer.class, renderer);
        prepararTabla(tablaInscripciones);
    }
    
     private void prepararTabla(JTable tabla) {
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);
    }
    
    private void configurarBuscadores() {
        alEscribir(txtBuscarTorneos,() -> filtrar(sorterTorneos, txtBuscarTorneos.getText(), 0, 1));
        alEscribir(txtBuscarInscripciones,() -> filtrar(sorterInscripciones, txtBuscarInscripciones.getText(), 0, 2));
    }
    
    private void alEscribir(JTextField campo, Runnable accion) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                accion.run();
            }
        });
    }
    
    private <M extends TableModel> void filtrar(TableRowSorter<M> sorter, String texto, int... columnas) {
        if (texto.isBlank()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto.trim()), columnas));
        }
    }
    
    private void refrescarTodo() {
        cargarTorneos();
        cargarInscripciones();
        actualizarEstado();
    }
    
    private void cargarTorneos() {
        Map<Integer, String> nombresJuegos = new HashMap<>();
        for (Juego j : juegoDAO.listar()) {
            nombresJuegos.put(j.getId(), j.getNombre());
        }
        modeloTorneos.setDatos(torneoDAO.listar(), nombresJuegos);
    }

    private void cargarInscripciones() {
        Map<Integer, Torneo> torneos = new HashMap<>();
        for (Torneo t : torneoDAO.listar()) {
            torneos.put(t.getId(), t);
        }
        Map<Integer, String> nombresEquipos = new HashMap<>();
        for (Equipo e : equipoDAO.listar()) {
            nombresEquipos.put(e.getId(), e.getNombre());
        }
        modeloInscripciones.setDatos(inscripcionDAO.listar(), torneos, nombresEquipos);
    }

    public void actualizarEstado() {
        lblEstado1.setText("Equipos: " + equipoDAO.contar());
        lblEstado2.setText("Torneos: " + torneoDAO.contar());
        lblEstado3.setText("Premio total: " + formatoEuros.format(estadisticasDAO.premioTotal()));
        lblEstado4.setText("Inscripciones: " + inscripcionDAO.contar());
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabbedPane = new javax.swing.JTabbedPane();
        panelEquipos = new javax.swing.JPanel();
        panelTorneos = new javax.swing.JPanel();
        panelBarraTorneos = new javax.swing.JPanel();
        lblBuscarTorneos = new javax.swing.JLabel();
        txtBuscarTorneos = new javax.swing.JTextField();
        btnNuevoTorneo = new javax.swing.JButton();
        btnEditarTorneo = new javax.swing.JButton();
        btnEliminarTorneo = new javax.swing.JButton();
        btnClasificacion = new javax.swing.JButton();
        lblLeyendaTorneos = new javax.swing.JLabel();
        scrollTorneos = new javax.swing.JScrollPane();
        tablaTorneos = new javax.swing.JTable();
        panelInscripciones = new javax.swing.JPanel();
        panelBarraInscripciones = new javax.swing.JPanel();
        lblBuscarInscripciones = new javax.swing.JLabel();
        txtBuscarInscripciones = new javax.swing.JTextField();
        btnNuevaInscripcion = new javax.swing.JButton();
        btnEditarInscripcion = new javax.swing.JButton();
        btnEliminarInscripcion = new javax.swing.JButton();
        scrollInscripciones = new javax.swing.JScrollPane();
        tablaInscripciones = new javax.swing.JTable();
        panelEstado = new javax.swing.JPanel();
        lblEstado1 = new javax.swing.JLabel();
        lblEstado2 = new javax.swing.JLabel();
        lblEstado3 = new javax.swing.JLabel();
        lblEstado4 = new javax.swing.JLabel();
        menuBar = new javax.swing.JMenuBar();
        menuArchivo = new javax.swing.JMenu();
        menuEdicion = new javax.swing.JMenu();
        menuVer = new javax.swing.JMenu();
        menuAyuda = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        panelEquipos.setName(""); // NOI18N

        javax.swing.GroupLayout panelEquiposLayout = new javax.swing.GroupLayout(panelEquipos);
        panelEquipos.setLayout(panelEquiposLayout);
        panelEquiposLayout.setHorizontalGroup(
            panelEquiposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        panelEquiposLayout.setVerticalGroup(
            panelEquiposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        tabbedPane.addTab("Equipos", panelEquipos);

        panelTorneos.setLayout(new java.awt.BorderLayout());

        panelBarraTorneos.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblBuscarTorneos.setText("Buscar:");
        panelBarraTorneos.add(lblBuscarTorneos);

        txtBuscarTorneos.setColumns(20);
        panelBarraTorneos.add(txtBuscarTorneos);

        btnNuevoTorneo.setText("Nuevo");
        panelBarraTorneos.add(btnNuevoTorneo);

        btnEditarTorneo.setText("Editar");
        panelBarraTorneos.add(btnEditarTorneo);

        btnEliminarTorneo.setText("Eliminar");
        panelBarraTorneos.add(btnEliminarTorneo);

        btnClasificacion.setText("Clasificación");
        panelBarraTorneos.add(btnClasificacion);
        panelBarraTorneos.add(lblLeyendaTorneos);

        panelTorneos.add(panelBarraTorneos, java.awt.BorderLayout.NORTH);

        tablaTorneos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        scrollTorneos.setViewportView(tablaTorneos);

        panelTorneos.add(scrollTorneos, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Torneos", panelTorneos);

        panelInscripciones.setLayout(new java.awt.BorderLayout());

        panelBarraInscripciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblBuscarInscripciones.setText("Buscar:");
        panelBarraInscripciones.add(lblBuscarInscripciones);

        txtBuscarInscripciones.setColumns(20);
        panelBarraInscripciones.add(txtBuscarInscripciones);

        btnNuevaInscripcion.setText("Inscribir equipo");
        panelBarraInscripciones.add(btnNuevaInscripcion);

        btnEditarInscripcion.setText("Editar posición");
        panelBarraInscripciones.add(btnEditarInscripcion);

        btnEliminarInscripcion.setText("Eliminar");
        panelBarraInscripciones.add(btnEliminarInscripcion);

        panelInscripciones.add(panelBarraInscripciones, java.awt.BorderLayout.CENTER);

        tablaInscripciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        scrollInscripciones.setViewportView(tablaInscripciones);

        panelInscripciones.add(scrollInscripciones, java.awt.BorderLayout.PAGE_START);

        tabbedPane.addTab("Inscripciones", panelInscripciones);

        getContentPane().add(tabbedPane, java.awt.BorderLayout.CENTER);

        panelEstado.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 20, 5));

        lblEstado1.setText("Equipos: 0");
        panelEstado.add(lblEstado1);

        lblEstado2.setText("Torneos: 0");
        panelEstado.add(lblEstado2);

        lblEstado3.setText("Premio total: 0€");
        panelEstado.add(lblEstado3);

        lblEstado4.setText("Inscripciones: 0");
        panelEstado.add(lblEstado4);

        getContentPane().add(panelEstado, java.awt.BorderLayout.PAGE_END);

        menuArchivo.setText("Archivo");
        menuBar.add(menuArchivo);

        menuEdicion.setText("Edicion");
        menuBar.add(menuEdicion);

        menuVer.setText("Ver");
        menuBar.add(menuVer);

        menuAyuda.setText("Ayuda");
        menuBar.add(menuAyuda);

        setJMenuBar(menuBar);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClasificacion;
    private javax.swing.JButton btnEditarInscripcion;
    private javax.swing.JButton btnEditarTorneo;
    private javax.swing.JButton btnEliminarInscripcion;
    private javax.swing.JButton btnEliminarTorneo;
    private javax.swing.JButton btnNuevaInscripcion;
    private javax.swing.JButton btnNuevoTorneo;
    private javax.swing.JLabel lblBuscarInscripciones;
    private javax.swing.JLabel lblBuscarTorneos;
    private javax.swing.JLabel lblEstado1;
    private javax.swing.JLabel lblEstado2;
    private javax.swing.JLabel lblEstado3;
    private javax.swing.JLabel lblEstado4;
    private javax.swing.JLabel lblLeyendaTorneos;
    private javax.swing.JMenu menuArchivo;
    private javax.swing.JMenu menuAyuda;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuEdicion;
    private javax.swing.JMenu menuVer;
    private javax.swing.JPanel panelBarraInscripciones;
    private javax.swing.JPanel panelBarraTorneos;
    private javax.swing.JPanel panelEquipos;
    private javax.swing.JPanel panelEstado;
    private javax.swing.JPanel panelInscripciones;
    private javax.swing.JPanel panelTorneos;
    private javax.swing.JScrollPane scrollInscripciones;
    private javax.swing.JScrollPane scrollTorneos;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tablaInscripciones;
    private javax.swing.JTable tablaTorneos;
    private javax.swing.JTextField txtBuscarInscripciones;
    private javax.swing.JTextField txtBuscarTorneos;
    // End of variables declaration//GEN-END:variables
}
    
