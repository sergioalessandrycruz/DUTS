package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.CategoriaEvento;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Lista de eventos en tarjetas. Se usa para dos secciones del menú:
 * "Eventos UTS" (todos los próximos) y "Gana DUTS" (solo los que dan recompensa).
 */
public class PanelEventos extends PanelBase {

    private final Sistema sistema;
    private final Usuario usuario;
    private final boolean soloConDuts;

    private final JTextField buscar = Tema.campo("Buscar eventos...");
    private final JComboBox<Object> categoria = new JComboBox<>();
    private final JLabel resumen = Tema.subtitulo("");
    private final JPanel grilla = new JPanel(new GridLayout(0, 2, 16, 16));
    private boolean construido;

    public PanelEventos(Sistema sistema, Usuario usuario, boolean soloConDuts) {
        this.sistema = sistema;
        this.usuario = usuario;
        this.soloConDuts = soloConDuts;
        categoria.addItem("Todas las categorías");
        for (CategoriaEvento c : CategoriaEvento.values()) {
            categoria.addItem(c);
        }
    }

    @Override
    public void refrescar() {
        if (!construido) {
            construir();
            construido = true;
        }
        pintarEventos();
    }

    private void construir() {
        limpiar();
        if (soloConDuts) {
            encabezado("Gana DUTS", "¿Dónde puedo obtener DUTS? Participa en estos eventos y recibe recompensas");
            Tarjeta pasos = new Tarjeta(new BorderLayout(), Tema.LIMA_SUAVE);
            pasos.setBorder(new EmptyBorder(14, 18, 14, 18));
            pasos.add(Tema.etiqueta("<html><b>¿Cómo funciona?</b>&nbsp;&nbsp; 1. Inscríbete en el evento &nbsp;→&nbsp; "
                    + "2. Participa y cumple el requisito &nbsp;→&nbsp; 3. Bienestar confirma tu participación "
                    + "y los DUTS llegan a tu billetera.</html>", Font.PLAIN, 14, Tema.TEXTO));
            agregar(pasos, 0, 18);
        } else {
            encabezado("Eventos UTS", "Descubre lo que está pasando en la universidad");
        }

        buscar.setPreferredSize(new Dimension(300, 40));
        buscar.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        categoria.setPreferredSize(new Dimension(210, 40));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        filtros.setBorder(new EmptyBorder(0, -10, 0, 0));
        filtros.add(buscar);
        filtros.add(categoria);
        filtros.add(resumen);
        agregar(filtros, 0, 16);

        grilla.setOpaque(false);
        agregar(grilla, 0, 0);
        terminar();

        categoria.addActionListener(e -> pintarEventos());
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { pintarEventos(); }
            @Override public void removeUpdate(DocumentEvent e) { pintarEventos(); }
            @Override public void changedUpdate(DocumentEvent e) { pintarEventos(); }
        });
    }

    private void pintarEventos() {
        List<Evento> lista = soloConDuts ? sistema.getEventos().conDUTS() : sistema.getEventos().proximos();
        String texto = buscar.getText().trim().toLowerCase(Locale.ROOT);
        Object cat = categoria.getSelectedItem();

        grilla.removeAll();
        int cantidad = 0;
        for (Evento e : lista) {
            boolean coincideTexto = texto.isEmpty()
                    || (e.getNombre() + " " + e.getDescripcion() + " " + e.getLugar())
                            .toLowerCase(Locale.ROOT).contains(texto);
            boolean coincideCategoria = !(cat instanceof CategoriaEvento) || e.getCategoria() == cat;
            if (coincideTexto && coincideCategoria) {
                grilla.add(new TarjetaEvento(sistema, e, usuario, this::refrescar));
                cantidad++;
            }
        }
        if (cantidad == 0) {
            grilla.add(Tema.subtitulo("No hay eventos que coincidan con tu búsqueda."));
        }
        resumen.setText(cantidad == 1 ? "1 evento" : cantidad + " eventos");
        grilla.revalidate();
        grilla.repaint();
    }
}
