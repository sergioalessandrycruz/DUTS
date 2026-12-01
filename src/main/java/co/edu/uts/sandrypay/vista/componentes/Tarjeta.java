package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Panel con esquinas redondeadas, usado como "tarjeta" en todo el diseño. */
public class Tarjeta extends JPanel {

    private Color fondo;
    private final int arco;

    public Tarjeta(LayoutManager layout) {
        this(layout, Tema.BLANCO);
    }

    public Tarjeta(LayoutManager layout, Color fondo) {
        super(layout);
        this.fondo = fondo;
        this.arco = 20;
        setOpaque(false);
        setBorder(new EmptyBorder(18, 20, 18, 20));
    }

    public void setFondo(Color fondo) {
        this.fondo = fondo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        if (Tema.BLANCO.equals(fondo)) {
            g2.setColor(Tema.BORDE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
