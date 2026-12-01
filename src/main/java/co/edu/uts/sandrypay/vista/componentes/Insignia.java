package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

/** Etiqueta pequeña con fondo redondeado (categoría, "Gana 20 DUTS", estado...). */
public class Insignia extends JLabel {

    private final Color fondo;

    public Insignia(String texto, Color colorTexto, Color fondo) {
        super(texto);
        this.fondo = fondo;
        setForeground(colorTexto);
        setFont(Tema.fuente(Font.BOLD, 12));
        setBorder(new EmptyBorder(4, 10, 4, 10));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
