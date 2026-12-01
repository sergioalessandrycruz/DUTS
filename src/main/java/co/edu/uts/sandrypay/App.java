package co.edu.uts.sandrypay;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import co.edu.uts.sandrypay.servicio.DatosIniciales;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.acceso.VentanaAcceso;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de Sandry Pay.
 * Aplica el tema visual, carga los datos guardados (carpeta "datos")
 * y abre la ventana de acceso.
 */
public class App {

    /** Carpeta donde se guardan los archivos JSON. */
    public static final Path CARPETA_DATOS = Path.of("datos");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.configurar();
            try {
                Sistema sistema = new Sistema(CARPETA_DATOS);
                DatosIniciales.cargarSiVacio(sistema);
                new VentanaAcceso(sistema).setVisible(true);
            } catch (SandryPayException e) {
                JOptionPane.showMessageDialog(null, "No se pudo iniciar Sandry Pay:\n" + e.getMessage(),
                        "Sandry Pay", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
