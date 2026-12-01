package co.edu.uts.sandrypay.vista.acceso;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.servicio.BilleteraService;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.ProgramasUTS;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

/** Formulario de registro de estudiantes. */
public class PanelRegistro extends JPanel {

    private final VentanaAcceso ventana;
    private final Sistema sistema;

    private final JTextField nombres = Tema.campo("Ej: Laura");
    private final JTextField apellidos = Tema.campo("Ej: Gómez Rincón");
    private final JTextField documento = Tema.campo("Número de documento");
    private final JTextField telefono = Tema.campo("Celular");
    private final JTextField correo = Tema.campo("tucorreo@uts.edu.co");
    private final JTextField codigo = Tema.campo("Código estudiantil");
    private final JComboBox<String> programa = new JComboBox<>(ProgramasUTS.LISTA);
    private final JSpinner semestre = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
    private final JPasswordField contrasena = Tema.campoContrasena("Mínimo 6 caracteres");
    private final JPasswordField confirmacion = Tema.campoContrasena("Repite la contraseña");
    private final JButton botonRegistrar = Tema.botonPrimario("Crear mi cuenta");

    public PanelRegistro(VentanaAcceso ventana, Sistema sistema) {
        super(new BorderLayout());
        this.ventana = ventana;
        this.sistema = sistema;
        setBackground(Tema.CREMA);

        programa.setPreferredSize(new Dimension(200, 42));
        semestre.setPreferredSize(new Dimension(200, 42));

        JButton irLogin = Tema.botonEnlace("Inicia sesión");
        irLogin.addActionListener(e -> ventana.mostrarLogin());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        pie.setOpaque(false);
        pie.add(Tema.subtitulo("¿Ya tienes cuenta?"));
        pie.add(irLogin);

        Formulario formulario = new Formulario()
                .componente(Tema.titulo("Crea tu cuenta"), 0)
                .componente(Tema.subtitulo("Recibe " + Formato.duts(BilleteraService.BONO_BIENVENIDA)
                        + " de bienvenida al registrarte"), 4)
                .componente(new JPanel() {{ setOpaque(false); }}, 18)
                .fila("Nombres", nombres, "Apellidos", apellidos)
                .fila("Documento", documento, "Teléfono", telefono)
                .fila("Correo", correo, "Código estudiantil", codigo)
                .fila("Programa", programa, "Semestre", semestre)
                .fila("Contraseña", contrasena, "Confirmar contraseña", confirmacion)
                .componente(botonRegistrar, 6)
                .componente(pie, 14);
        formulario.setBorder(new EmptyBorder(30, 0, 30, 0));
        formulario.setPreferredSize(new Dimension(420, formulario.getPreferredSize().height + 60));

        JPanel centrador = new JPanel(new GridBagLayout());
        centrador.setOpaque(false);
        centrador.add(formulario);
        JScrollPane scroll = new JScrollPane(centrador);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Tema.CREMA);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll);

        botonRegistrar.addActionListener(e -> registrar());
    }

    private void registrar() {
        Tema.ejecutar(this, () -> {
            Estudiante nuevo = sistema.getAutenticacion().registrarEstudiante(
                    nombres.getText(), apellidos.getText(), documento.getText(), correo.getText(),
                    telefono.getText(), new String(contrasena.getPassword()),
                    new String(confirmacion.getPassword()), codigo.getText(),
                    (String) programa.getSelectedItem(), (Integer) semestre.getValue());
            Tema.exito(this, "¡Bienvenido(a), " + nuevo.getNombres() + "!\n"
                    + "Tu cuenta " + nuevo.getNumeroCuenta() + " fue creada y recibiste "
                    + Formato.duts(BilleteraService.BONO_BIENVENIDA) + " de bienvenida.");
            limpiar();
            ventana.entrar(sistema.getAutenticacion().iniciarSesion(
                    nuevo.getCorreo(), new String(confirmacion.getPassword())));
        });
    }

    private void limpiar() {
        for (JTextField campo : new JTextField[]{nombres, apellidos, documento, telefono, correo, codigo}) {
            campo.setText("");
        }
        programa.setSelectedIndex(0);
        semestre.setValue(1);
    }

    public void alMostrar() {
        contrasena.setText("");
        confirmacion.setText("");
        getRootPane().setDefaultButton(botonRegistrar);
        nombres.requestFocusInWindow();
    }
}
