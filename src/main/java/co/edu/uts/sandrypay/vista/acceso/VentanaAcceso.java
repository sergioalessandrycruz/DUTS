package co.edu.uts.sandrypay.vista.acceso;

import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.principal.VentanaPrincipal;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Ventana de acceso: a la izquierda la marca, a la derecha el Login o el Registro
 * (se cambia entre ellos con un CardLayout).
 */
public class VentanaAcceso extends JFrame {

    private static final String LOGIN = "login";
    private static final String REGISTRO = "registro";

    private final Sistema sistema;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);
    private final PanelLogin panelLogin;
    private final PanelRegistro panelRegistro;

    public VentanaAcceso(Sistema sistema) {
        super("Sandry Pay");
        this.sistema = sistema;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1040, 680);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setIconImage(IconoApp.crear());

        panelLogin = new PanelLogin(this, sistema);
        panelRegistro = new PanelRegistro(this, sistema);
        contenedor.setBackground(Tema.CREMA);
        contenedor.add(panelLogin, LOGIN);
        contenedor.add(panelRegistro, REGISTRO);

        JPanel raiz = new JPanel(new GridLayout(1, 2));
        raiz.add(new PanelMarca());
        raiz.add(contenedor);
        setContentPane(raiz);

        SwingUtilities.invokeLater(this::mostrarLogin);
    }

    public void mostrarLogin() {
        tarjetas.show(contenedor, LOGIN);
        panelLogin.alMostrar();
    }

    public void mostrarRegistro() {
        tarjetas.show(contenedor, REGISTRO);
        panelRegistro.alMostrar();
    }

    /** Cierra el acceso y abre la ventana principal del usuario. */
    public void entrar(Usuario usuario) {
        dispose();
        new VentanaPrincipal(sistema, usuario).setVisible(true);
    }
}
