package es.izquierdofp.tourneymanager;

import com.formdev.flatlaf.FlatDarkLaf;
import es.izquierdofp.tourneymanager.datos.DatabaseManager;
import es.izquierdofp.tourneymanager.vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

/**
 *
 * @author 2DAM
 */
public class Main {
    
    public static void main(String[] args) {

        FlatDarkLaf.setup();

        DatabaseManager.inicializar();

        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
    
}
