package co.edu.uts.sandrypay.vista.acceso;

import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Formulario de inicio de sesión. */
public class PanelLogin extends JPanel {

    private final VentanaAcceso ventana;
    private final Sistema sistema;
    private final JTextField campoCorreo = Tema.campo("tucorreo@uts.edu.co");
    private final JPasswordField campoContrasena = Tema.campoContrasena("Tu contraseña");
    private final JButton botonIngresar = Tema.botonPrimario("Ingresar");

    public PanelLogin(VentanaAcceso ventana, Sistema sistema) {
        super(new GridBagLayout());   // centra el formulario
        this.ventana = ventana;
        this.sistema = sistema;
        setBackground(Tema.CREMA);

        JButton irRegistro = Tema.botonEnlace("Crea tu cuenta");
        irRegistro.addActionListener(e -> ventana.mostrarRegistro());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        pie.setOpaque(false);
        pie.add(Tema.subtitulo("¿Aún no tienes cuenta?"));
        pie.add(irRegistro);

        Formulario formulario = new Formulario()
                .componente(Tema.titulo("¡Hola de nuevo!"), 0)
                .componente(Tema.subtitulo("Ingresa con tu correo institucional"), 4)
                .componente(new JLabel(" "), 14)
                .campo("Correo", campoCorreo)
                .campo("Contraseña", campoContrasena)
                .componente(botonIngresar, 8)
                .componente(pie, 18)
                .componente(crearAyudaDemo(), 26);
        formulario.setPreferredSize(new Dimension(360, formulario.getPreferredSize().height));
        add(formulario);

        botonIngresar.addActionListener(e -> ingresar());
    }

    private JPanel crearAyudaDemo() {
        Tarjeta ayuda = new Tarjeta(new BorderLayout(), Tema.LIMA_SUAVE);
        JLabel texto = Tema.etiqueta("<html><b>Cuentas de prueba</b><br>"
                + "Estudiante: laura@uts.edu.co · laura123<br>"
                + "Administrador: admin@uts.edu.co · admin123</html>", Font.PLAIN, 12.5f, Tema.TEXTO);
        ayuda.add(texto);
        return ayuda;
    }

    private void ingresar() {
        Tema.ejecutar(this, () -> {
            Usuario usuario = sistema.getAutenticacion().iniciarSesion(
                    campoCorreo.getText(), new String(campoContrasena.getPassword()));
            ventana.entrar(usuario);
        });
    }

    /** Se llama cada vez que se muestra el panel. */
    public void alMostrar() {
        campoContrasena.setText("");
        getRootPane().setDefaultButton(botonIngresar);   // Enter = Ingresar
        campoCorreo.requestFocusInWindow();
    }
}
