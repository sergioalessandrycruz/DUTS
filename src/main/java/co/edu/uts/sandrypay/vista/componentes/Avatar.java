package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Círculo con las iniciales del usuario. */
public class Avatar extends JComponent {

    private String iniciales;
    private final int tamano;
    private final Color fondo;
    private final Color texto;

    public Avatar(String iniciales, int tamano) {
        this(iniciales, tamano, Tema.LIMA, Tema.VERDE_OSCURO);
    }

    public Avatar(String iniciales, int tamano, Color fondo, Color texto) {
        this.iniciales = iniciales;
        this.tamano = tamano;
        this.fondo = fondo;
        this.texto = texto;
        Dimension d = new Dimension(tamano, tamano);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    public void setIniciales(String iniciales) {
        this.iniciales = iniciales;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillOval(0, 0, tamano, tamano);
        g2.setColor(texto);
        g2.setFont(Tema.fuente(Font.BOLD, tamano * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        int x = (tamano - fm.stringWidth(iniciales)) / 2;
        int y = (tamano - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(iniciales, x, y);
        g2.dispose();
    }
}
