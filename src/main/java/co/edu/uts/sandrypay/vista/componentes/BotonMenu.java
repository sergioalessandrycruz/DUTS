package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Botón del menú lateral: resalta la opción seleccionada con una barra lima. */
public class BotonMenu extends JButton {

    private boolean seleccionado;

    public BotonMenu(String texto) {
        super(texto);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(Tema.fuente(Font.PLAIN, 15));
        setForeground(new Color(0xDCE6DF));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(11, 22, 11, 12));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        setAlignmentX(LEFT_ALIGNMENT);
    }

    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
        setForeground(seleccionado ? Tema.BLANCO : new Color(0xDCE6DF));
        setFont(Tema.fuente(seleccionado ? Font.BOLD : Font.PLAIN, 15));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (seleccionado) {
            g2.setColor(Tema.VERDE);
            g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 14, 14);
            g2.setColor(Tema.LIMA);
            g2.fillRoundRect(8, 10, 4, getHeight() - 20, 4, 4);
        } else if (getModel().isRollover()) {
            g2.setColor(Tema.VERDE_MENU);
            g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 14, 14);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
