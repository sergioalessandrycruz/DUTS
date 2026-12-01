package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Inicio del administrador: indicadores generales y próximos eventos. */
public class PanelInicioAdmin extends PanelBase {

    private final Sistema sistema;
    private final Usuario admin;

    public PanelInicioAdmin(Sistema sistema, Usuario admin) {
        this.sistema = sistema;
        this.admin = admin;
    }

    @Override
    public void refrescar() {
        List<Usuario> usuarios = sistema.getUsuarios().listar();
        long estudiantes = usuarios.stream().filter(u -> u instanceof Estudiante).count();
        List<Evento> proximos = sistema.getEventos().proximos();

        limpiar();
        encabezado("Panel de administración", "Hola, " + admin.getNombres() + " · "
                + Formato.fechaLarga(LocalDate.now()));

        JPanel indicadores = new JPanel(new GridLayout(1, 4, 14, 0));
        indicadores.setOpaque(false);
        indicadores.add(indicador("Estudiantes", String.valueOf(estudiantes), Tema.VERDE, Tema.VERDE_CLARO));
        indicadores.add(indicador("Eventos próximos", String.valueOf(proximos.size()),
                Tema.MORADO, Tema.MORADO_SUAVE));
        indicadores.add(indicador("DUTS en circulación",
                Formato.numero(sistema.getBilletera().totalEnCirculacion()), Tema.AZUL, Tema.AZUL_SUAVE));
        indicadores.add(indicador("Transacciones",
                String.valueOf(sistema.getBilletera().todasLasTransacciones().size()),
                new Color(0x8A6D1F), Tema.LIMA_SUAVE));
        agregar(indicadores, 0, 28);

        agregar(Tema.seccion("Próximos eventos"), 0, 12);
        DefaultTableModel modelo = Tabla.modelo("Evento", "Fecha", "Lugar", "Tipo", "Inscritos");
        for (Evento e : proximos) {
            modelo.addRow(new Object[]{e.getNombre(), Formato.fechaHora(e.getFechaHora()), e.getLugar(),
                e.getTipoNombre(), e.getInscritos().size() + " / " + e.getCupoMaximo()});
        }
        JTable tabla = Tabla.crear(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(280);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 37 * (Math.max(proximos.size(), 3) + 1) + 8));
        agregar(scroll, 0, 0);

        terminar();
    }

    private JPanel indicador(String titulo, String valor, Color color, Color fondo) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(), fondo);
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.add(Tema.etiqueta(titulo, Font.PLAIN, 14, Tema.TEXTO_SUAVE));
        caja.add(Box.createVerticalStrut(8));
        caja.add(Tema.etiqueta(valor, Font.BOLD, 30, color));
        tarjeta.add(caja);
        return tarjeta;
    }
}
