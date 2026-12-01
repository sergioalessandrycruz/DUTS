package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.ProgramasUTS;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Avatar;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

/** Ver y editar el perfil del usuario, y cambiar la contraseña. */
public class PanelPerfil extends PanelBase {

    private final Sistema sistema;
    private final Usuario usuario;
    private final Runnable alGuardar;

    public PanelPerfil(Sistema sistema, Usuario usuario, Runnable alGuardar) {
        this.sistema = sistema;
        this.usuario = usuario;
        this.alGuardar = alGuardar;
    }

    @Override
    public void refrescar() {
        limpiar();
        encabezado("Mi perfil", "Consulta y actualiza tu información personal");

        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTH;

        c.gridx = 0;
        c.gridy = 0;
        c.gridheight = 2;
        c.weightx = 0.38;
        c.insets = new Insets(0, 0, 0, 18);
        cuerpo.add(tarjetaResumen(), c);

        c.gridx = 1;
        c.gridheight = 1;
        c.weightx = 0.62;
        c.insets = new Insets(0, 0, 18, 0);
        cuerpo.add(tarjetaEditar(), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 0, 0);
        cuerpo.add(tarjetaContrasena(), c);

        agregar(cuerpo, 0, 0);
        terminar();
    }

    private JPanel tarjetaResumen() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new EmptyBorder(28, 24, 28, 24));
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));

        Avatar avatar = new Avatar(usuario.getIniciales(), 96);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        caja.add(avatar);
        caja.add(Box.createVerticalStrut(14));
        caja.add(centrado(Tema.etiqueta(usuario.getNombreCompleto(), Font.BOLD, 19, Tema.TEXTO)));
        caja.add(Box.createVerticalStrut(6));
        JLabel rol = Tema.etiqueta("  " + usuario.getRol().getEtiqueta() + "  ", Font.BOLD, 12, Tema.VERDE);
        rol.setOpaque(true);
        rol.setBackground(Tema.VERDE_CLARO);
        rol.setBorder(new EmptyBorder(3, 8, 3, 8));
        caja.add(centrado(rol));
        caja.add(Box.createVerticalStrut(8));
        caja.add(centrado(Tema.etiqueta("<html><div style='text-align:center;width:210px'>"
                + usuario.getDescripcionPerfil() + "</div></html>", Font.PLAIN, 13, Tema.TEXTO_SUAVE)));
        caja.add(Box.createVerticalStrut(22));

        caja.add(dato("Correo", usuario.getCorreo()));
        caja.add(dato("Documento", usuario.getDocumento()));
        caja.add(dato("Teléfono", usuario.getTelefono()));
        if (usuario instanceof Estudiante e) {
            caja.add(dato("Cuenta DUTS", e.getNumeroCuenta()));
            caja.add(dato("Saldo", Formato.duts(sistema.getBilletera().cuentaDe(e).getSaldo())));
        }
        caja.add(dato("Miembro desde", Formato.fecha(usuario.getFechaRegistro())));
        tarjeta.add(caja, BorderLayout.NORTH);
        return tarjeta;
    }

    private JPanel tarjetaEditar() {
        JTextField nombres = Tema.campo("Nombres");
        JTextField apellidos = Tema.campo("Apellidos");
        JTextField telefono = Tema.campo("Teléfono");
        nombres.setText(usuario.getNombres());
        apellidos.setText(usuario.getApellidos());
        telefono.setText(usuario.getTelefono());

        // POLIMORFISMO: cada tipo de usuario dice si puede editar sus datos personales
        boolean editable = usuario.puedeEditarDatosPersonales();

        Formulario form = new Formulario()
                .componente(Tema.seccion(editable ? "Datos personales" : "Datos personales y de contacto"), 0);
        if (!editable) {
            Tarjeta aviso = new Tarjeta(new BorderLayout(), Tema.LIMA_SUAVE);
            aviso.setBorder(new EmptyBorder(10, 14, 10, 14));
            aviso.add(Tema.etiqueta("<html>Tu nombre, programa y semestre los gestiona la universidad. "
                    + "Si hay un error, comunícate con Bienestar. Aquí puedes actualizar tu teléfono.</html>",
                    Font.PLAIN, 13, Tema.TEXTO));
            form.componente(aviso, 10);
        }
        form.componente(new JLabel(" "), 0)
                .fila("Nombres", nombres, "Apellidos", apellidos);

        JComboBox<String> programa = new JComboBox<>(ProgramasUTS.LISTA);
        JSpinner semestre = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        programa.setPreferredSize(new Dimension(200, 42));
        semestre.setPreferredSize(new Dimension(200, 42));
        if (usuario instanceof Estudiante e) {
            programa.setSelectedItem(e.getPrograma());
            semestre.setValue(e.getSemestre());
            form.fila("Teléfono", telefono, "Semestre", semestre).campo("Programa", programa);
        } else {
            form.campo("Teléfono", telefono);
        }

        if (!editable) {
            nombres.setEnabled(false);
            apellidos.setEnabled(false);
            programa.setEnabled(false);
            semestre.setEnabled(false);
        }

        JButton guardar = Tema.botonPrimario(editable ? "Guardar cambios" : "Guardar teléfono");
        guardar.addActionListener(ev -> {
            boolean ok = Tema.ejecutar(this, () -> sistema.getAutenticacion().actualizarPerfil(usuario,
                    nombres.getText(), apellidos.getText(), telefono.getText(),
                    (String) programa.getSelectedItem(), (Integer) semestre.getValue()));
            if (ok) {
                Tema.exito(this, "Tus datos se guardaron correctamente.");
                alGuardar.run();
                refrescar();
            }
        });
        form.componente(alDerecha(guardar), 4);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new EmptyBorder(22, 24, 22, 24));
        tarjeta.add(form);
        return tarjeta;
    }

    private JPanel tarjetaContrasena() {
        JPasswordField actual = Tema.campoContrasena("Contraseña actual");
        JPasswordField nueva = Tema.campoContrasena("Mínimo 6 caracteres");
        JPasswordField confirmar = Tema.campoContrasena("Repite la nueva contraseña");

        JButton cambiar = Tema.botonSecundario("Cambiar contraseña");
        cambiar.addActionListener(ev -> {
            boolean ok = Tema.ejecutar(this, () -> sistema.getAutenticacion().cambiarContrasena(usuario,
                    new String(actual.getPassword()), new String(nueva.getPassword()),
                    new String(confirmar.getPassword())));
            if (ok) {
                Tema.exito(this, "Tu contraseña se actualizó. Úsala la próxima vez que ingreses.");
                actual.setText("");
                nueva.setText("");
                confirmar.setText("");
            }
        });

        Formulario form = new Formulario()
                .componente(Tema.seccion("Seguridad"), 0)
                .componente(Tema.subtitulo("Tu contraseña se guarda cifrada (SHA-256 con sal)"), 2)
                .componente(new JLabel(" "), 0)
                .campo("Contraseña actual", actual)
                .fila("Nueva contraseña", nueva, "Confirmar", confirmar)
                .componente(alDerecha(cambiar), 4);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new EmptyBorder(22, 24, 22, 24));
        tarjeta.add(form);
        return tarjeta;
    }

    private JPanel dato(String etiqueta, String valor) {
        JPanel linea = new JPanel(new BorderLayout());
        linea.setOpaque(false);
        linea.setBorder(new EmptyBorder(7, 0, 7, 0));
        linea.add(Tema.etiqueta(etiqueta, Font.PLAIN, 13, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        linea.add(Tema.etiqueta(valor, Font.BOLD, 13, Tema.TEXTO), BorderLayout.EAST);
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        linea.setAlignmentX(Component.CENTER_ALIGNMENT);
        return linea;
    }

    private static JComponentCentrado centrado(JLabel label) {
        return new JComponentCentrado(label);
    }

    private static JPanel alDerecha(JButton boton) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panel.setOpaque(false);
        panel.add(boton);
        return panel;
    }

    /** Envuelve una etiqueta para centrarla dentro de un BoxLayout vertical. */
    private static class JComponentCentrado extends JPanel {
        JComponentCentrado(JLabel label) {
            super(new FlowLayout(FlowLayout.CENTER, 0, 0));
            setOpaque(false);
            add(label);
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height + 4));
        }
    }
}
