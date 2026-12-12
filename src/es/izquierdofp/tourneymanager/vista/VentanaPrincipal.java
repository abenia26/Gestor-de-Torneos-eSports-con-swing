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
// Imports de la parte de Equipos/Jugadores, menús, tema y reloj (Abenia)
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import es.izquierdofp.tourneymanager.datos.JugadorDAO;
import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import es.izquierdofp.tourneymanager.modelo.Jugador;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author Abenia
 */
public class VentanaPrincipal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());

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

    // ---- Pestaña Equipos (maestro-detalle), menús propios y reloj (Abenia) ----
    private final JugadorDAO jugadorDAO = new JugadorDAO();
    private final EquipoTableModel modeloEquipos = new EquipoTableModel();
    private final JugadorTableModel modeloJugadores = new JugadorTableModel();

    private JTextField txtBuscarEquipos;
    private JTable tablaEquipos;
    private JTable tablaJugadores;
    private JPanel panelDetalle;
    private CardLayout cartasDetalle;
    private JPopupMenu popupEquipos;
    private JPopupMenu popupJugadores;
    private JLabel lblReloj;
    private Timer timerReloj;

    public VentanaPrincipal() {
        initComponents();
        configurarVentana();
        configurarTablaTorneos();
        configurarTablaInscripciones();
        configurarBuscadores();
        refrescarTodo();
        // Parte de Abenia
        construirPestanaEquipos();
        configurarMenusPropios();
        configurarMenuArchivo();
        iniciarReloj();
        cargarEquipos();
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
        configurarMenuTorneos();
                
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
        configurarMenuInscripciones();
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


    //  PESTAÑA EQUIPOS (maestro-detalle) · Abenia

    private void construirPestanaEquipos() {
        txtBuscarEquipos = new JTextField(20);
        txtBuscarEquipos.setToolTipText("Busca por nombre o ciudad");
        txtBuscarEquipos.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                cargarEquipos();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cargarEquipos();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cargarEquipos();
            }
        });

        JButton btnNuevoEquipo = new JButton("Nuevo equipo");
        JButton btnEditarEquipo = new JButton("Editar");
        JButton btnEliminarEquipo = new JButton("Eliminar");
        btnNuevoEquipo.addActionListener(e -> nuevoEquipo());
        btnEditarEquipo.addActionListener(e -> editarEquipo());
        btnEliminarEquipo.addActionListener(e -> eliminarEquipo());

        JPanel barraEquipos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraEquipos.add(new JLabel("Buscar:"));
        barraEquipos.add(txtBuscarEquipos);
        barraEquipos.add(btnNuevoEquipo);
        barraEquipos.add(btnEditarEquipo);
        barraEquipos.add(btnEliminarEquipo);

        tablaEquipos = new JTable(modeloEquipos);
        tablaEquipos.setAutoCreateRowSorter(true);
        tablaEquipos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEquipos.setRowHeight(24);
        tablaEquipos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarJugadoresDelEquipo();
            }
        });

        JPanel panelMaestro = new JPanel(new BorderLayout());
        panelMaestro.add(barraEquipos, BorderLayout.NORTH);
        panelMaestro.add(new JScrollPane(tablaEquipos), BorderLayout.CENTER);

        tablaJugadores = new JTable(modeloJugadores);
        tablaJugadores.setAutoCreateRowSorter(true);
        tablaJugadores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaJugadores.setRowHeight(24);

        JButton btnAnyadirJugador = new JButton("Añadir");
        JButton btnEditarJugador = new JButton("Editar");
        JButton btnQuitarJugador = new JButton("Quitar");
        btnAnyadirJugador.addActionListener(e -> anyadirJugador());
        btnEditarJugador.addActionListener(e -> editarJugador());
        btnQuitarJugador.addActionListener(e -> quitarJugador());

        JPanel barraJugadores = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraJugadores.add(btnAnyadirJugador);
        barraJugadores.add(btnEditarJugador);
        barraJugadores.add(btnQuitarJugador);

        JPanel panelJugadores = new JPanel(new BorderLayout());
        panelJugadores.add(barraJugadores, BorderLayout.NORTH);
        panelJugadores.add(new JScrollPane(tablaJugadores), BorderLayout.CENTER);

        cartasDetalle = new CardLayout();
        panelDetalle = new JPanel(cartasDetalle);
        panelDetalle.add(new JPanel(), "vacio");
        panelDetalle.add(panelJugadores, "jugadores");

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelMaestro, panelDetalle);
        split.setResizeWeight(0.55);
        split.setDividerLocation(280);

        panelEquipos.removeAll();
        panelEquipos.setLayout(new BorderLayout());
        panelEquipos.add(split, BorderLayout.CENTER);

        configurarPopups();
    }

    private void configurarPopups() {
        popupEquipos = new JPopupMenu();
        JMenuItem popEditarEquipo = new JMenuItem("Editar");
        JMenuItem popEliminarEquipo = new JMenuItem("Eliminar");
        popEditarEquipo.addActionListener(e -> editarEquipo());
        popEliminarEquipo.addActionListener(e -> eliminarEquipo());
        popupEquipos.add(popEditarEquipo);
        popupEquipos.add(popEliminarEquipo);

        popupJugadores = new JPopupMenu();
        JMenuItem popEditarJugador = new JMenuItem("Editar");
        JMenuItem popEliminarJugador = new JMenuItem("Eliminar");
        popEditarJugador.addActionListener(e -> editarJugador());
        popEliminarJugador.addActionListener(e -> quitarJugador());
        popupJugadores.add(popEditarJugador);
        popupJugadores.add(popEliminarJugador);

        tablaEquipos.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mostrarPopup(e, tablaEquipos, popupEquipos);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarPopup(e, tablaEquipos, popupEquipos);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editarEquipo();
                }
            }
        });

        tablaJugadores.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mostrarPopup(e, tablaJugadores, popupJugadores);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarPopup(e, tablaJugadores, popupJugadores);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editarJugador();
                }
            }
        });
    }

    private void mostrarPopup(MouseEvent e, JTable tabla, JPopupMenu popup) {
        if (!e.isPopupTrigger()) {
            return;
        }
        int fila = tabla.rowAtPoint(e.getPoint());
        if (fila < 0) {
            return;
        }
        tabla.setRowSelectionInterval(fila, fila);
        popup.show(tabla, e.getX(), e.getY());
    }

    private void cargarEquipos() {
        String texto = txtBuscarEquipos.getText().trim();
        if (texto.isEmpty()) {
            modeloEquipos.setEquipos(equipoDAO.listar());
        } else {
            modeloEquipos.setEquipos(equipoDAO.buscar(texto));
        }
        mostrarJugadoresDelEquipo();
    }

    private Equipo getEquipoSeleccionado() {
        int fila = tablaEquipos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return modeloEquipos.getEquipo(tablaEquipos.convertRowIndexToModel(fila));
    }

    private Jugador getJugadorSeleccionado() {
        int fila = tablaJugadores.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return modeloJugadores.getJugador(tablaJugadores.convertRowIndexToModel(fila));
    }

    private void seleccionarEquipo(int id) {
        for (int i = 0; i < modeloEquipos.getRowCount(); i++) {
            if (modeloEquipos.getEquipo(i).getId() == id) {
                int filaVista = tablaEquipos.convertRowIndexToView(i);
                if (filaVista >= 0) {
                    tablaEquipos.setRowSelectionInterval(filaVista, filaVista);
                    tablaEquipos.scrollRectToVisible(tablaEquipos.getCellRect(filaVista, 0, true));
                }
                return;
            }
        }
    }

    private void mostrarJugadoresDelEquipo() {
        Equipo eq = getEquipoSeleccionado();
        if (eq == null) {
            modeloJugadores.setJugadores(new java.util.ArrayList<>());
            panelDetalle.setBorder(null);
            cartasDetalle.show(panelDetalle, "vacio");
            return;
        }
        modeloJugadores.setJugadores(jugadorDAO.listarPorEquipo(eq.getId()));
        panelDetalle.setBorder(BorderFactory.createTitledBorder("Jugadores de " + eq.getNombre()
                + " (" + modeloJugadores.getRowCount() + "/7)"));
        cartasDetalle.show(panelDetalle, "jugadores");
    }

    private void nuevoEquipo() {
        DialogoEquipo dlg = new DialogoEquipo(this, null);
        dlg.setVisible(true);
        if (dlg.isGuardado()) {
            cargarEquipos();
            seleccionarEquipo(dlg.getEquipo().getId());
            refrescarTodo();
        }
    }

    private void editarEquipo() {
        Equipo eq = getEquipoSeleccionado();
        if (eq == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un equipo de la tabla.");
            return;
        }
        Equipo copia = equipoDAO.obtener(eq.getId());
        if (copia == null) {
            JOptionPane.showMessageDialog(this, "El equipo ya no existe.", "Error", JOptionPane.ERROR_MESSAGE);
            cargarEquipos();
            return;
        }
        DialogoEquipo dlg = new DialogoEquipo(this, copia);
        dlg.setVisible(true);
        if (dlg.isGuardado()) {
            cargarEquipos();
            seleccionarEquipo(copia.getId());
            refrescarTodo();
        }
    }

    private void eliminarEquipo() {
        Equipo eq = getEquipoSeleccionado();
        if (eq == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un equipo de la tabla.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el equipo \"" + eq.getNombre() + "\"?\n"
                + "También se borrarán sus jugadores y sus inscripciones en torneos.",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (!equipoDAO.eliminar(eq.getId())) {
            JOptionPane.showMessageDialog(this, "No se ha podido eliminar el equipo.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        cargarEquipos();
        refrescarTodo();
    }

    private void anyadirJugador() {
        Equipo eq = getEquipoSeleccionado();
        if (eq == null) {
            return;
        }
        DialogoJugador dlg = new DialogoJugador(this, eq.getId(), null);
        dlg.setVisible(true);
        if (dlg.isGuardado()) {
            mostrarJugadoresDelEquipo();
            actualizarEstado();
        }
    }

    private void editarJugador() {
        Jugador j = getJugadorSeleccionado();
        if (j == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un jugador de la tabla.");
            return;
        }
        Jugador copia = jugadorDAO.obtener(j.getId());
        if (copia == null) {
            JOptionPane.showMessageDialog(this, "El jugador ya no existe.", "Error", JOptionPane.ERROR_MESSAGE);
            mostrarJugadoresDelEquipo();
            return;
        }
        DialogoJugador dlg = new DialogoJugador(this, copia.getEquipoId(), copia);
        dlg.setVisible(true);
        if (dlg.isGuardado()) {
            mostrarJugadoresDelEquipo();
            actualizarEstado();
        }
    }

    private void quitarJugador() {
        Jugador j = getJugadorSeleccionado();
        if (j == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un jugador de la tabla.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Quitar al jugador \"" + j.getNick() + "\" (" + j.getNombre() + ")?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (!jugadorDAO.eliminar(j.getId())) {
            JOptionPane.showMessageDialog(this, "No se ha podido quitar al jugador.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        mostrarJugadoresDelEquipo();
        actualizarEstado();
    }

    //  MENÚS PROPIOS, TEMA, RANKING, BARRA DE ESTADO Y RELOJ · Abenia

    private void configurarMenusPropios() {
        JMenuItem mniNuevo = new JMenuItem("Nuevo");
        mniNuevo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        mniNuevo.addActionListener(e -> accionNuevo());
        menuEdicion.add(mniNuevo);

        JMenuItem mniEditar = new JMenuItem("Editar");
        mniEditar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK));
        mniEditar.addActionListener(e -> accionEditar());
        menuEdicion.add(mniEditar);

        JMenuItem mniEliminar = new JMenuItem("Eliminar");
        mniEliminar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        mniEliminar.addActionListener(e -> accionEliminar());
        menuEdicion.add(mniEliminar);

        menuEdicion.addSeparator();

        JMenuItem mniCatalogos = new JMenuItem("Catálogos...");
        mniCatalogos.addActionListener(e -> abrirCatalogos());
        menuEdicion.add(mniCatalogos);

        JMenu menuTema = new JMenu("Tema");
        JRadioButtonMenuItem mniClaro = new JRadioButtonMenuItem("Claro");
        JRadioButtonMenuItem mniOscuro = new JRadioButtonMenuItem("Oscuro");
        ButtonGroup grupoTema = new ButtonGroup();
        grupoTema.add(mniClaro);
        grupoTema.add(mniOscuro);
        if (UIManager.getLookAndFeel() instanceof FlatLightLaf) {
            mniClaro.setSelected(true);
        } else {
            mniOscuro.setSelected(true);
        }
        mniClaro.addActionListener(e -> cambiarTema(false));
        mniOscuro.addActionListener(e -> cambiarTema(true));
        menuTema.add(mniClaro);
        menuTema.add(mniOscuro);
        menuVer.add(menuTema);

        JMenuItem mniRanking = new JMenuItem("Ranking global");
        mniRanking.addActionListener(e -> new DialogoRanking(this).setVisible(true));
        menuVer.add(mniRanking);

        JMenuItem mniAcercaDe = new JMenuItem("Acerca de");
        mniAcercaDe.addActionListener(e -> mostrarAcercaDe());
        menuAyuda.add(mniAcercaDe);
    }

    private void mostrarAcercaDe() {
        JOptionPane.showMessageDialog(this,
                "<html><b>TourneyManager 1.0</b><br>"
                + "Gestor de torneos de eSports · Aragón eSports Club<br><br>"
                + "Trabajo Nº2 · Desarrollo de Interfaces · 2º DAM<br>"
                + "Izquierdo FP · Curso 2026-2027<br><br>"
                + "Autores: Héctor Abenia Cámara y Sergio Sarasa<br>"
                + "Java Swing · SQLite · FlatLaf</html>",
                "Acerca de TourneyManager", JOptionPane.INFORMATION_MESSAGE);
    }

    private void accionNuevo() {
        java.awt.Component pestana = tabbedPane.getSelectedComponent();
        if (pestana == panelEquipos) {
            nuevoEquipo();
        } else if (pestana == panelTorneos) {
            btnNuevoTorneo.doClick();
        } else if (pestana == panelInscripciones) {
            btnNuevaInscripcion.doClick();
        }
    }

    private void accionEditar() {
        java.awt.Component pestana = tabbedPane.getSelectedComponent();
        if (pestana == panelEquipos) {
            if (tablaJugadores.isFocusOwner() && tablaJugadores.getSelectedRow() >= 0) {
                editarJugador();
            } else {
                editarEquipo();
            }
        } else if (pestana == panelTorneos) {
            btnEditarTorneo.doClick();
        } else if (pestana == panelInscripciones) {
            btnEditarInscripcion.doClick();
        }
    }

    private void accionEliminar() {
        java.awt.Component pestana = tabbedPane.getSelectedComponent();
        if (pestana == panelEquipos) {
            if (tablaJugadores.isFocusOwner() && tablaJugadores.getSelectedRow() >= 0) {
                quitarJugador();
            } else {
                eliminarEquipo();
            }
        } else if (pestana == panelTorneos) {
            btnEliminarTorneo.doClick();
        } else if (pestana == panelInscripciones) {
            btnEliminarInscripcion.doClick();
        }
    }

    private void abrirCatalogos() {
        DialogoCatalogos dlg = new DialogoCatalogos(this);
        dlg.setVisible(true);
        if (dlg.isHuboCambios()) {
            modeloJugadores.cargarRoles();
            mostrarJugadoresDelEquipo();
            refrescarTodo();
        }
    }

    private void cambiarTema(boolean oscuro) {
        try {
            if (oscuro) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
            }
        } catch (UnsupportedLookAndFeelException ex) {
            JOptionPane.showMessageDialog(this, "No se ha podido cambiar el tema.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.updateComponentTreeUI(this);
        SwingUtilities.updateComponentTreeUI(popupEquipos);
        SwingUtilities.updateComponentTreeUI(popupJugadores);
        SwingUtilities.updateComponentTreeUI(popupTorneos);
        SwingUtilities.updateComponentTreeUI(popupInscripciones);
    }

    public void actualizarEstado() {
        lblEstado1.setText("Equipos: " + equipoDAO.contar());
        lblEstado2.setText("Torneos: " + torneoDAO.contar());
        lblEstado3.setText("Premio total: " + formatoEuros.format(estadisticasDAO.premioTotal()));
        lblEstado4.setText("Inscripciones: " + inscripcionDAO.contar());
    }
    private JPopupMenu popupInscripciones;

    private void configurarMenuInscripciones() {
        popupInscripciones = new JPopupMenu();
        JMenuItem popEditar = new JMenuItem("Editar posición");
        JMenuItem popEliminar = new JMenuItem("Eliminar");
        popEditar.addActionListener(e -> editarInscripcion());
        popEliminar.addActionListener(e -> eliminarInscripcion());
        popupInscripciones.add(popEditar);
        popupInscripciones.add(popEliminar);

        tablaInscripciones.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mostrarPopup(e, tablaInscripciones, popupInscripciones);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarPopup(e, tablaInscripciones, popupInscripciones);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editarInscripcion();
                }
            }
        });
    }

    private Inscripcion inscripcionSeleccionada() {
        int fila = tablaInscripciones.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una inscripción de la tabla.",
                    "Inscripciones", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return modeloInscripciones.getInscripcion(tablaInscripciones.convertRowIndexToModel(fila));
    }

    public void nuevaInscripcion() {
        DialogoInscripcion dialogo = new DialogoInscripcion(this, null);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            refrescarTodo();
        }
    }

    public void editarInscripcion() {
        Inscripcion i = inscripcionSeleccionada();
        if (i == null) {
            return;
        }
        DialogoInscripcion dialogo = new DialogoInscripcion(this, i);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            refrescarTodo();
        }
    }

    public void eliminarInscripcion() {
        Inscripcion i = inscripcionSeleccionada();
        if (i == null) {
            return;
        }
        int fila = tablaInscripciones.getSelectedRow();
        String equipo = String.valueOf(tablaInscripciones.getValueAt(fila, 2));
        String torneo = String.valueOf(tablaInscripciones.getValueAt(fila, 0));
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Quitar a " + equipo + " del torneo " + torneo + "?", "Confirmar borrado",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            if (inscripcionDAO.eliminar(i.getId())) {
                refrescarTodo();
            } else {
                JOptionPane.showMessageDialog(this, "No se ha podido eliminar la inscripción.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // MENU ARCHIVO, EXPORTAR CSV Y SALIR - Sergio
    
    private void configurarMenuArchivo() {
        JMenuItem mniExportar = new JMenuItem("Exportar CSV...");
        mniExportar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        mniExportar.addActionListener(e -> exportarCSV());
        menuArchivo.add(mniExportar);

        menuArchivo.addSeparator();

        JMenuItem mniSalir = new JMenuItem("Salir");
        mniSalir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        mniSalir.addActionListener(e -> salir());
        menuArchivo.add(mniSalir);
    }

    private JTable tablaActiva() {
        java.awt.Component pestana = tabbedPane.getSelectedComponent();
        if (pestana == panelTorneos) {
            return tablaTorneos;
        } else if (pestana == panelInscripciones) {
            return tablaInscripciones;
        }
        return tablaEquipos;
    }

    private void exportarCSV() {
        JTable tabla = tablaActiva();
        String pestana = tabbedPane.getTitleAt(tabbedPane.getSelectedIndex()).toLowerCase();

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Exportar " + pestana + " a CSV");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File(pestana + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".csv"); 
        }
        if (archivo.exists()) {
            int resp = JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Sobrescribirlo?",
                    "Exportar CSV", JOptionPane.YES_NO_OPTION);
            if (resp != JOptionPane.YES_OPTION) {
                return;
            }
        }
        new ExportarCSVWorker(this, tabla, archivo).execute();   
    }

    private void salir() {
        int resp = JOptionPane.showConfirmDialog(this, "¿Salir de TourneyManager?", "Salir",
                JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            timerReloj.stop();
            dispose();
            System.exit(0);
        }
    }

    private void iniciarReloj() {
        final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss");
        lblReloj = new JLabel();
        lblReloj.setText(LocalDateTime.now().format(formato));
        panelEstado.add(lblReloj);

        timerReloj = new Timer(1000, e -> lblReloj.setText(LocalDateTime.now().format(formato)));
        timerReloj.start();
    }
    
    private JPopupMenu popupTorneos;

    private void configurarMenuTorneos() {
        popupTorneos = new JPopupMenu();
        JMenuItem popEditar = new JMenuItem("Editar");
        JMenuItem popEliminar = new JMenuItem("Eliminar");
        popEditar.addActionListener(e -> editarTorneo());
        popEliminar.addActionListener(e -> eliminarTorneo());
        popupTorneos.add(popEditar);
        popupTorneos.add(popEliminar);

        tablaTorneos.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mostrarPopup(e, tablaTorneos, popupTorneos);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarPopup(e, tablaTorneos, popupTorneos);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editarTorneo();
                }
            }
        });
    }
    
    private Torneo torneoSeleccionado() {
        int fila = tablaTorneos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un torneo de la tabla.",
                    "Torneos", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return modeloTorneos.getTorneo(tablaTorneos.convertRowIndexToModel(fila));
    }

    public void nuevoTorneo() {
        DialogoTorneo dialogo = new DialogoTorneo(this, null);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            refrescarTodo();
        }
    }

    public void editarTorneo() {
        Torneo t = torneoSeleccionado();
        if (t == null) {
            return;
        }
        DialogoTorneo dialogo = new DialogoTorneo(this, t);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            refrescarTodo();
        }
    }

    public void eliminarTorneo() {
        Torneo t = torneoSeleccionado();
        if (t == null) {
            return;
        }
        int inscritos = estadisticasDAO.equiposInscritos(t.getId());
        String aviso = "¿Eliminar el torneo «" + t.getNombre() + "»?";
        if (inscritos > 0) {
            aviso += "\nTambién se borrarán sus " + inscritos + " inscripciones.";
        }
        int respuesta = JOptionPane.showConfirmDialog(this, aviso, "Confirmar borrado",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            if (torneoDAO.eliminar(t.getId())) {
                refrescarTodo();
            } else {
                JOptionPane.showMessageDialog(this, "No se ha podido eliminar el torneo.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public void verClasificacion() {
        Torneo t = torneoSeleccionado();
        if (t == null) {
            return;
        }
        new DialogoClasificacion(this, t).setVisible(true);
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
        btnNuevoTorneo.addActionListener(this::btnNuevoTorneoActionPerformed);
        panelBarraTorneos.add(btnNuevoTorneo);

        btnEditarTorneo.setText("Editar");
        btnEditarTorneo.addActionListener(this::btnEditarTorneoActionPerformed);
        panelBarraTorneos.add(btnEditarTorneo);

        btnEliminarTorneo.setText("Eliminar");
        btnEliminarTorneo.addActionListener(this::btnEliminarTorneoActionPerformed);
        panelBarraTorneos.add(btnEliminarTorneo);

        btnClasificacion.setText("Clasificación");
        btnClasificacion.addActionListener(this::btnClasificacionActionPerformed);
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
        btnNuevaInscripcion.addActionListener(this::btnNuevaInscripcionActionPerformed);
        panelBarraInscripciones.add(btnNuevaInscripcion);

        btnEditarInscripcion.setText("Editar posición");
        btnEditarInscripcion.addActionListener(this::btnEditarInscripcionActionPerformed);
        panelBarraInscripciones.add(btnEditarInscripcion);

        btnEliminarInscripcion.setText("Eliminar");
        btnEliminarInscripcion.addActionListener(this::btnEliminarInscripcionActionPerformed);
        panelBarraInscripciones.add(btnEliminarInscripcion);

        panelInscripciones.add(panelBarraInscripciones, java.awt.BorderLayout.NORTH);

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

        panelInscripciones.add(scrollInscripciones, java.awt.BorderLayout.CENTER);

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

        menuEdicion.setText("Edición");
        menuBar.add(menuEdicion);

        menuVer.setText("Ver");
        menuBar.add(menuVer);

        menuAyuda.setText("Ayuda");
        menuBar.add(menuAyuda);

        setJMenuBar(menuBar);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevoTorneoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoTorneoActionPerformed
        nuevoTorneo();
    }//GEN-LAST:event_btnNuevoTorneoActionPerformed

    private void btnEditarTorneoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarTorneoActionPerformed
        editarTorneo();
    }//GEN-LAST:event_btnEditarTorneoActionPerformed

    private void btnEliminarTorneoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarTorneoActionPerformed
        eliminarTorneo();
    }//GEN-LAST:event_btnEliminarTorneoActionPerformed

    private void btnNuevaInscripcionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaInscripcionActionPerformed
        nuevaInscripcion();
    }//GEN-LAST:event_btnNuevaInscripcionActionPerformed

    private void btnEditarInscripcionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarInscripcionActionPerformed
        editarInscripcion();
    }//GEN-LAST:event_btnEditarInscripcionActionPerformed

    private void btnEliminarInscripcionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarInscripcionActionPerformed
        eliminarInscripcion();
    }//GEN-LAST:event_btnEliminarInscripcionActionPerformed

    private void btnClasificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClasificacionActionPerformed
        verClasificacion();
    }//GEN-LAST:event_btnClasificacionActionPerformed

    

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
    
