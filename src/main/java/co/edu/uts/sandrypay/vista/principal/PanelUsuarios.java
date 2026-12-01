package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.ProgramasUTS;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Usuarios (administrador): consultar todos los usuarios, corregir los datos
 * académicos de un estudiante y activar o desactivar cuentas.
 */
public class PanelUsuarios extends PanelBase {

    private final Sistema sistema;
    private final Usuario admin;
    private final JTextField buscar = Tema.campo("Buscar por nombre, correo o código...");
    private final DefaultTableModel modelo = Tabla.modelo("Nombre", "Rol", "Correo", "Código",
            "Programa", "Sem.", "Cuenta", "Saldo", "Estado");
    private final JTable tabla = Tabla.crear(modelo);
    private List<Usuario> visibles = new ArrayList<>();
    private boolean construido;

    public PanelUsuarios(Sistema sistema, Usuario admin) {
        this.sistema = sistema;
        this.admin = admin;
    }

    @Override
    public void refrescar() {
        if (!construido) {
            construir();
            construido = true;
        }
        cargarTabla();
    }

    private void construir() {
        limpiar();
        encabezado("Usuarios", "Consulta los usuarios, corrige datos académicos y activa o desactiva cuentas");

        buscar.setPreferredSize(new Dimension(300, 40));
        buscar.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        JButton editar = Tema.botonSecundario("Editar estudiante");
        JButton estado = Tema.botonSecundario("Activar / desactivar");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(editar);
        botones.add(estado);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(buscar, BorderLayout.WEST);
        barra.add(botones, BorderLayout.EAST);
        agregar(barra, 0, 12);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(190);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(200);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(8).setPreferredWidth(110);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 37 * 12 + 8));
        agregar(scroll, 0, 6);
        agregar(Tema.etiqueta("Un usuario desactivado no puede iniciar sesión ni aparece en el ranking.",
                Font.PLAIN, 12, Tema.TEXTO_SUAVE), 0, 0);
        terminar();

        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { cargarTabla(); }
            @Override public void removeUpdate(DocumentEvent e) { cargarTabla(); }
            @Override public void changedUpdate(DocumentEvent e) { cargarTabla(); }
        });
        editar.addActionListener(e -> editarEstudiante());
        estado.addActionListener(e -> cambiarEstado());
    }

    private void cargarTabla() {
        String texto = buscar.getText().trim().toLowerCase(Locale.ROOT);
        visibles = new ArrayList<>();
        modelo.setRowCount(0);
        List<Usuario> todos = sistema.getUsuarios().listar().stream()
                .sorted(Comparator.comparing(Usuario::getNombreCompleto)).toList();
        for (Usuario u : todos) {
            String codigo = u instanceof Estudiante e ? e.getCodigoEstudiantil() : "";
            if (!texto.isEmpty() && !(u.getNombreCompleto() + " " + u.getCorreo() + " " + codigo)
                    .toLowerCase(Locale.ROOT).contains(texto)) {
                continue;
            }
            visibles.add(u);
            if (u instanceof Estudiante e) {
                modelo.addRow(new Object[]{e.getNombreCompleto(), e.getRol().getEtiqueta(), e.getCorreo(),
                    codigo, e.getPrograma(), e.getSemestre(), e.getNumeroCuenta(),
                    Formato.numero(sistema.getBilletera().cuentaDe(e).getSaldo()), estado(e)});
            } else {
                modelo.addRow(new Object[]{u.getNombreCompleto(), u.getRol().getEtiqueta(), u.getCorreo(),
                    "—", u.getDescripcionPerfil(), "—", "—", "—", estado(u)});
            }
        }
    }

    private static String estado(Usuario u) {
        return u.isActivo() ? "Activo" : "Desactivado";
    }

    private Usuario seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Tema.error(this, "Primero selecciona un usuario de la tabla.");
            return null;
        }
        return visibles.get(tabla.convertRowIndexToModel(fila));
    }

    private void editarEstudiante() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        if (!(u instanceof Estudiante e)) {
            Tema.error(this, "Solo se pueden editar desde aquí los datos de estudiantes.");
            return;
        }
        JTextField nombres = Tema.campo("Nombres");
        JTextField apellidos = Tema.campo("Apellidos");
        JTextField telefono = Tema.campo("Teléfono");
        JComboBox<String> programa = new JComboBox<>(ProgramasUTS.LISTA);
        JSpinner semestre = new JSpinner(new SpinnerNumberModel(e.getSemestre(), 1, 12, 1));
        nombres.setText(e.getNombres());
        apellidos.setText(e.getApellidos());
        telefono.setText(e.getTelefono());
        programa.setSelectedItem(e.getPrograma());
        programa.setPreferredSize(new Dimension(200, 40));
        semestre.setPreferredSize(new Dimension(200, 40));

        Formulario form = new Formulario()
                .componente(Tema.subtitulo(e.getCorreo() + " · Código " + e.getCodigoEstudiantil()), 0)
                .componente(new JLabel(" "), 0)
                .fila("Nombres", nombres, "Apellidos", apellidos)
                .fila("Teléfono", telefono, "Semestre", semestre)
                .campo("Programa", programa);
        form.setPreferredSize(new Dimension(460, form.getPreferredSize().height));
        while (JOptionPane.showConfirmDialog(this, form, "Editar estudiante", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (Tema.ejecutar(this, () -> sistema.getAutenticacion().editarEstudianteComoAdmin(admin, e,
                    nombres.getText(), apellidos.getText(), telefono.getText(),
                    (String) programa.getSelectedItem(), (Integer) semestre.getValue()))) {
                cargarTabla();
                return;
            }
        }
    }

    private void cambiarEstado() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        boolean activar = !u.isActivo();
        String accion = activar ? "activar" : "desactivar";
        if (Tema.confirmar(this, "¿Seguro que quieres " + accion + " la cuenta de " + u.getNombreCompleto() + "?")
                && Tema.ejecutar(this, () -> sistema.getAutenticacion().cambiarEstado(admin, u, activar))) {
            cargarTabla();
        }
    }
}
