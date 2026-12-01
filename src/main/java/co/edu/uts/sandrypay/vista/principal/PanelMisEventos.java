package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Mis eventos: próximos eventos en los que estoy inscrito e historial con el estado de la recompensa. */
public class PanelMisEventos extends PanelBase {

    private final Sistema sistema;
    private final Estudiante estudiante;

    public PanelMisEventos(Sistema sistema, Estudiante estudiante) {
        this.sistema = sistema;
        this.estudiante = estudiante;
    }

    @Override
    public void refrescar() {
        List<Evento> mios = sistema.getEventos().deUsuario(estudiante.getId());
        List<Evento> proximos = mios.stream().filter(e -> !e.yaPaso()).toList();
        List<Evento> pasados = mios.stream().filter(Evento::yaPaso).toList();

        limpiar();
        encabezado("Mis eventos", "Eventos en los que estás inscrito y tus recompensas");

        agregar(Tema.seccion("Próximos (" + proximos.size() + ")"), 0, 12);
        if (proximos.isEmpty()) {
            agregar(Tema.subtitulo("No estás inscrito en ningún evento próximo. Revisa \"Eventos UTS\" o \"Gana DUTS\"."),
                    0, 24);
        } else {
            JPanel grilla = new JPanel(new GridLayout(0, 2, 16, 16));
            grilla.setOpaque(false);
            for (Evento e : proximos) {
                grilla.add(new TarjetaEvento(sistema, e, estudiante, this::refrescar));
            }
            agregar(grilla, 0, 26);
        }

        agregar(Tema.seccion("Historial"), 0, 12);
        DefaultTableModel modelo = Tabla.modelo("Evento", "Fecha", "Tipo", "Recompensa");
        for (Evento e : pasados) {
            modelo.addRow(new Object[]{e.getNombre(), Formato.fechaHora(e.getFechaHora()), e.getTipoNombre(),
                estadoRecompensa(e)});
        }
        JTable tabla = Tabla.crear(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(300);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 37 * (Math.max(pasados.size(), 2) + 1) + 8));
        agregar(scroll, 0, 0);
        terminar();
    }

    /** Texto del estado de la recompensa según el tipo de evento. */
    private String estadoRecompensa(Evento e) {
        if (e instanceof EventoConDUTS conDuts) {
            return conDuts.fueRecompensado(estudiante.getId())
                    ? "Recibida: +" + Formato.duts(conDuts.getRecompensa())
                    : "Pendiente de confirmación";
        }
        return "No aplica";
    }
}
