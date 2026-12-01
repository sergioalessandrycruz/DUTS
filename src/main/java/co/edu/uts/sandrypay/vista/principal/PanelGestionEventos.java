package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Gestionar eventos (administrador): CRUD de eventos, lista de inscritos
 * y entrega de DUTS a quienes participaron.
 */
public class PanelGestionEventos extends PanelBase {

    private final Sistema sistema;
    private final JTextField buscar = Tema.campo("Buscar evento...");
    private final DefaultTableModel modelo =
            Tabla.modelo("Evento", "Tipo", "Categoría", "Fecha", "Inscritos", "Recompensa", "Estado");
    private final JTable tabla = Tabla.crear(modelo);
    private List<Evento> visibles = new ArrayList<>();
    private boolean construido;

    public PanelGestionEventos(Sistema sistema) {
        this.sistema = sistema;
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
        encabezado("Gestionar eventos", "Crea, edita y elimina eventos; confirma la participación y entrega DUTS");

        buscar.setPreferredSize(new Dimension(260, 40));
        buscar.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        JButton nuevo = Tema.botonPrimario("+ Nuevo");
        JButton editar = Tema.botonSecundario("Editar");
        JButton inscritos = Tema.botonSecundario("Inscritos y DUTS");
        JButton eliminar = Tema.botonPeligro("Eliminar");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(nuevo);
        botones.add(editar);
        botones.add(inscritos);
        botones.add(eliminar);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(buscar, BorderLayout.WEST);
        barra.add(botones, BorderLayout.EAST);
        agregar(barra, 0, 12);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(260);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(80);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 37 * 12 + 8));
        agregar(scroll, 0, 6);
        agregar(Tema.etiqueta("Doble clic en un evento para ver sus inscritos.", Font.PLAIN, 12, Tema.TEXTO_SUAVE),
                0, 0);
        terminar();

        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { cargarTabla(); }
            @Override public void removeUpdate(DocumentEvent e) { cargarTabla(); }
            @Override public void changedUpdate(DocumentEvent e) { cargarTabla(); }
        });
        nuevo.addActionListener(e -> nuevoEvento());
        editar.addActionListener(e -> editarEvento());
        inscritos.addActionListener(e -> verInscritos());
        eliminar.addActionListener(e -> eliminarEvento());
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verInscritos();
                }
            }
        });
        barra.setBorder(new EmptyBorder(0, 0, 0, 0));
    }

    private void cargarTabla() {
        String texto = buscar.getText().trim().toLowerCase(Locale.ROOT);
        visibles = new ArrayList<>();
        modelo.setRowCount(0);
        for (Evento e : sistema.getEventos().listar()) {
            if (!texto.isEmpty() && !(e.getNombre() + " " + e.getLugar()).toLowerCase(Locale.ROOT).contains(texto)) {
                continue;
            }
            visibles.add(e);
            String estado = !e.isActivo() ? "Inactivo" : e.yaPaso() ? "Finalizado" : "Próximo";
            modelo.addRow(new Object[]{e.getNombre(), e.getTipoNombre(), e.getCategoria().getEtiqueta(),
                Formato.fechaHora(e.getFechaHora()), e.getInscritos().size() + " / " + e.getCupoMaximo(),
                e.otorgaDUTS() ? Formato.duts(e.getRecompensa()) : "—", estado});
        }
    }

    private Evento seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Tema.error(this, "Primero selecciona un evento de la tabla.");
            return null;
        }
        return visibles.get(tabla.convertRowIndexToModel(fila));
    }

    // ---------------- CRUD ----------------

    private void nuevoEvento() {
        Evento evento = DialogoEvento.mostrar(this, null);
        if (evento != null && Tema.ejecutar(this, () -> sistema.getEventos().crear(evento))) {
            cargarTabla();
            Tema.exito(this, "Evento \"" + evento.getNombre() + "\" creado.");
        }
    }

    private void editarEvento() {
        Evento evento = seleccionado();
        if (evento != null && DialogoEvento.mostrar(this, evento) != null
                && Tema.ejecutar(this, () -> sistema.getEventos().actualizar(evento))) {
            cargarTabla();
        }
    }

    private void verInscritos() {
        Evento evento = seleccionado();
        if (evento != null) {
            new DialogoInscritos(this, sistema, evento).setVisible(true);
            cargarTabla();
        }
    }

    private void eliminarEvento() {
        Evento evento = seleccionado();
        if (evento == null) {
            return;
        }
        String aviso = evento.getInscritos().isEmpty() ? ""
                : "\nTiene " + evento.getInscritos().size() + " estudiante(s) inscrito(s).";
        if (Tema.confirmar(this, "¿Eliminar el evento \"" + evento.getNombre() + "\"?" + aviso)
                && Tema.ejecutar(this, () -> sistema.getEventos().eliminar(evento.getId()))) {
            cargarTabla();
        }
    }
}
