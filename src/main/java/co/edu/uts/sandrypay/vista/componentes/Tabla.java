package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Tablas con el estilo de Sandry Pay (sin cuadrícula, filas amplias). */
public final class Tabla {

    private Tabla() {
    }

    /** Modelo de tabla cuyas celdas no se pueden editar escribiendo. */
    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable crear(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setShowGrid(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(Tema.CREMA);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Tema.BLANCO);
        tabla.getTableHeader().setFont(Tema.fuente(Font.BOLD, 13));
        tabla.getTableHeader().setForeground(Tema.TEXTO_SUAVE);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new RendererConMargen());
        return tabla;
    }

    public static JScrollPane envolver(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Tema.BLANCO);
        return scroll;
    }

    /** Pinta los montos en verde (positivos) o rojo (negativos). */
    public static void colorearMontos(JTable tabla, int columna) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(new RendererConMargen() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                           boolean foco, int fila, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                String texto = String.valueOf(valor);
                label.setForeground(texto.startsWith("-") ? Tema.ROJO : Tema.VERDE);
                label.setFont(Tema.fuente(Font.BOLD, 14));
                label.setHorizontalAlignment(RIGHT);
                return label;
            }
        });
    }

    /** Renderer con margen interno para que el texto no quede pegado al borde. */
    private static class RendererConMargen extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                       boolean foco, int fila, int col) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(t, valor, sel, false, fila, col);
            label.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            if (!sel) {
                label.setForeground(Tema.TEXTO);
            }
            return label;
        }
    }
}
