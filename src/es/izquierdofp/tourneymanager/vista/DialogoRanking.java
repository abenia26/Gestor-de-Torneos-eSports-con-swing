/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.EstadisticasDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Funcionalidad propia: ranking global de equipos según los puntos
 * conseguidos en todos los torneos (1º = 10, 2º = 6, 3º = 4, resto con
 * posición = 1). Los datos salen de EstadisticasDAO.ranking() y se cargan con
 * un SwingWorker para no congelar la ventana mientras se consulta la BD.
 *
 * @author Abenia
 */
public class DialogoRanking extends JDialog {

    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();
    private final RankingTableModel modelo = new RankingTableModel();
    private JLabel lblEstado;

    public DialogoRanking(Frame parent) {
        super(parent, "Ranking global", true);
        initUI();
        pack();
        setLocationRelativeTo(parent);
        cargarRanking();   // se lanza antes de setVisible(true), que bloquea por ser modal
    }

    private void initUI() {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(0).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(2).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(70);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(400, 300));

        JLabel lblInfo = new JLabel("Puntos por torneo: 1º = 10, 2º = 6, 3º = 4, resto clasificados = 1");
        lblInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JPanel pCentro = new JPanel(new BorderLayout());
        pCentro.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        pCentro.add(lblInfo, BorderLayout.NORTH);
        pCentro.add(scroll, BorderLayout.CENTER);

        lblEstado = new JLabel("Cargando ranking...");
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());

        JPanel pAbajo = new JPanel(new BorderLayout());
        pAbajo.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        pAbajo.add(lblEstado, BorderLayout.WEST);
        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pBotones.add(btnCerrar);
        pAbajo.add(pBotones, BorderLayout.EAST);

        add(pCentro, BorderLayout.CENTER);
        add(pAbajo, BorderLayout.SOUTH);
    }

    // La consulta se hace en segundo plano (doInBackground) y la tabla se
    // rellena en el hilo de Swing (done)
    private void cargarRanking() {
        SwingWorker<Map<String, Integer>, Void> worker = new SwingWorker<Map<String, Integer>, Void>() {
            @Override
            protected Map<String, Integer> doInBackground() {
                return estadisticasDAO.ranking();
            }

            @Override
            protected void done() {
                try {
                    Map<String, Integer> ranking = get();
                    modelo.setRanking(ranking);
                    lblEstado.setText(ranking.size() + " equipos");
                } catch (InterruptedException | ExecutionException ex) {
                    lblEstado.setText("Error al cargar");
                    JOptionPane.showMessageDialog(DialogoRanking.this,
                            "No se ha podido cargar el ranking.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
