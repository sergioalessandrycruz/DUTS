package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Lista de inscritos de un evento (administrador). Si el evento da DUTS,
 * permite confirmar la participación y entregar la recompensa.
 */
class DialogoInscritos extends JDialog {

    private final Sistema sistema;
    private final String eventoId;
    private final DefaultTableModel modelo = Tabla.modelo("Estudiante", "Código", "Programa", "Recompensa");
    private final JTable tabla = Tabla.crear(modelo);
    private final List<Estudiante> inscritos = new ArrayList<>();

    DialogoInscritos(Component padre, Sistema sistema, Evento evento) {
        super((Window) SwingUtilities.getWindowAncestor(padre), "Inscritos · " + evento.getNombre(),
                ModalityType.APPLICATION_MODAL);
        this.sistema = sistema;
        this.eventoId = evento.getId();

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Tema.CREMA);
        raiz.setBorder(new EmptyBorder(18, 20, 18, 20));
        raiz.add(Tema.etiqueta(evento.getNombre(), Font.BOLD, 18, Tema.TEXTO), BorderLayout.NORTH);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(200);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(190);
        raiz.add(Tabla.envolver(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        if (evento.otorgaDUTS()) {
            JButton otorgar = Tema.botonPrimario("Dar DUTS al seleccionado");
            JButton todos = Tema.botonSecundario("Dar DUTS a todos los pendientes");
            otorgar.addActionListener(e -> otorgarSeleccionado());
            todos.addActionListener(e -> otorgarTodos());
            botones.add(todos);
            botones.add(otorgar);
        }
        JButton cerrar = Tema.botonSecundario("Cerrar");
        cerrar.addActionListener(e -> dispose());
        botones.add(cerrar);
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);
        setSize(new Dimension(900, 460));
        setLocationRelativeTo(padre);
        cargar();
    }

    private Evento evento() {
        return sistema.getEventos().obtener(eventoId);
    }

    private void cargar() {
        Evento evento = evento();
        inscritos.clear();
        modelo.setRowCount(0);
        for (String id : evento.getInscritos()) {
            Usuario u = sistema.getUsuarios().buscarPorId(id).orElse(null);
            if (u instanceof Estudiante e) {
                inscritos.add(e);
                modelo.addRow(new Object[]{e.getNombreCompleto(), e.getCodigoEstudiantil(), e.getPrograma(),
                    estado(evento, e)});
            }
        }
        if (inscritos.isEmpty()) {
            modelo.addRow(new Object[]{"Aún no hay inscritos", "", "", ""});
        }
    }

    private String estado(Evento evento, Estudiante e) {
        if (evento instanceof EventoConDUTS conDuts) {
            return conDuts.fueRecompensado(e.getId())
                    ? "Entregada (" + Formato.duts(conDuts.getRecompensa()) + ")"
                    : "Pendiente";
        }
        return "No aplica";
    }

    private void otorgarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= inscritos.size()) {
            Tema.error(this, "Selecciona un estudiante de la lista.");
            return;
        }
        Estudiante e = inscritos.get(fila);
        if (Tema.confirmar(this, "¿Confirmar la participación de " + e.getNombreCompleto()
                + " y entregarle " + Formato.duts(evento().getRecompensa()) + "?")) {
            if (Tema.ejecutar(this, () -> sistema.getEventos().otorgarRecompensa(eventoId, e))) {
                cargar();
            }
        }
    }

    private void otorgarTodos() {
        EventoConDUTS evento = (EventoConDUTS) evento();
        List<Estudiante> pendientes = inscritos.stream().filter(e -> !evento.fueRecompensado(e.getId())).toList();
        if (pendientes.isEmpty()) {
            Tema.exito(this, "Todos los inscritos ya recibieron su recompensa.");
            return;
        }
        if (!Tema.confirmar(this, "¿Entregar " + Formato.duts(evento.getRecompensa()) + " a "
                + pendientes.size() + " estudiante(s) pendientes?")) {
            return;
        }
        int entregadas = 0;
        for (Estudiante e : pendientes) {
            try {
                sistema.getEventos().otorgarRecompensa(eventoId, e);
                entregadas++;
            } catch (SandryPayException ex) {
                Tema.error(this, e.getNombreCompleto() + ": " + ex.getMessage());
            }
        }
        cargar();
        Tema.exito(this, "Se entregaron " + entregadas + " recompensa(s).");
    }
}
