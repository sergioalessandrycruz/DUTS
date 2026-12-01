package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Logo de Sandry Pay dibujado con Java2D: cuadro lima redondeado con una "S". */
public class Logo extends JComponent {

    private final int tamano;

    public Logo(int tamano) {
        this.tamano = tamano;
        Dimension d = new Dimension(tamano, tamano);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int arco = tamano / 3;
        g2.setColor(Tema.LIMA);
        g2.fillRoundRect(0, 0, tamano, tamano, arco, arco);
        // pequeño "chip" de moneda en la esquina
        g2.setColor(Tema.VERDE_OSCURO);
        g2.setStroke(new BasicStroke(Math.max(1.5f, tamano / 22f)));
        int c = tamano / 4;
        g2.drawOval(tamano - c - tamano / 9, tamano / 9, c, c);
        g2.setFont(Tema.fuente(Font.BOLD, tamano * 0.62f));
        FontMetrics fm = g2.getFontMetrics();
        String s = "S";
        g2.drawString(s, (tamano - fm.stringWidth(s)) / 2 - tamano / 20,
                (tamano - fm.getHeight()) / 2 + fm.getAscent() + tamano / 30);
        g2.dispose();
    }
}
