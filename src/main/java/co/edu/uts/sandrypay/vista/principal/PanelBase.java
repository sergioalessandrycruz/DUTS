package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.Scrollable;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/**
 * ABSTRACCIÓN en la interfaz gráfica: todas las secciones del menú heredan de PanelBase.
 * La ventana principal llama a refrescar() sin saber qué panel es (POLIMORFISMO),
 * y cada panel vuelve a cargar sus datos a su manera.
 */
public abstract class PanelBase extends JPanel {

    private final JPanel contenido = new ContenidoAjustado();
    private int fila = 0;

    protected PanelBase() {
        super(new BorderLayout());
        setBackground(Tema.CREMA);
        contenido.setBackground(Tema.CREMA);
        contenido.setBorder(new EmptyBorder(30, 36, 30, 36));
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Tema.CREMA);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll);
    }

    /** Panel que siempre ocupa el ancho de la ventana (solo hay desplazamiento vertical). */
    private static class ContenidoAjustado extends JPanel implements Scrollable {
        ContenidoAjustado() {
            super(new GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return visible.height - 40;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;   // si no cabe, aparece la barra vertical
        }
    }

    /** Vuelve a cargar los datos del panel (se llama cada vez que se muestra). */
    public abstract void refrescar();

    // -------- Ayudas para armar el contenido de arriba hacia abajo --------

    protected void limpiar() {
        contenido.removeAll();
        fila = 0;
    }

    protected void encabezado(String titulo, String subtitulo) {
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.add(Tema.titulo(titulo));
        caja.add(Tema.subtitulo(subtitulo));
        agregar(caja, 0, 22);
    }

    /** Agrega un componente que ocupa todo el ancho. */
    protected void agregar(JComponent componente, int arriba, int abajo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        c.insets = new Insets(arriba, 0, abajo, 0);
        contenido.add(componente, c);
    }

    /** Cierra el contenido empujando todo hacia arriba y repinta. */
    protected void terminar() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila++;
        c.weighty = 1;
        JPanel relleno = new JPanel();
        relleno.setOpaque(false);
        contenido.add(relleno, c);
        contenido.revalidate();
        contenido.repaint();
    }
}
