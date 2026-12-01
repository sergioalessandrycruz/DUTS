package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JComponent;

/**
 * Gráfica de barras dobles dibujada con Java2D (sin librerías externas):
 * por cada etiqueta (mes) muestra una barra de ingresos y otra de gastos.
 */
public class GraficaBarras extends JComponent {

    private final List<String> etiquetas;
    private final List<BigDecimal> serieA;
    private final List<BigDecimal> serieB;
    private final String nombreA;
    private final String nombreB;
    private final Color colorA;
    private final Color colorB;

    public GraficaBarras(List<String> etiquetas, String nombreA, List<BigDecimal> serieA, Color colorA,
                         String nombreB, List<BigDecimal> serieB, Color colorB) {
        this.etiquetas = etiquetas;
        this.serieA = serieA;
        this.serieB = serieB;
        this.nombreA = nombreA;
        this.nombreB = nombreB;
        this.colorA = colorA;
        this.colorB = colorB;
        setPreferredSize(new Dimension(400, 250));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int izquierda = 48;
        int derecha = 10;
        int arriba = 34;
        int abajo = 28;
        int ancho = getWidth() - izquierda - derecha;
        int alto = getHeight() - arriba - abajo;

        double maximo = 1;
        for (int i = 0; i < etiquetas.size(); i++) {
            maximo = Math.max(maximo, Math.max(serieA.get(i).doubleValue(), serieB.get(i).doubleValue()));
        }
        maximo = Math.ceil(maximo / 10.0) * 10;

        // Leyenda
        g2.setFont(Tema.fuente(Font.PLAIN, 12));
        FontMetrics fm = g2.getFontMetrics();
        int xLeyenda = getWidth() - derecha - fm.stringWidth(nombreA) - fm.stringWidth(nombreB) - 60;
        dibujarLeyenda(g2, xLeyenda, 10, colorA, nombreA);
        dibujarLeyenda(g2, xLeyenda + fm.stringWidth(nombreA) + 30, 10, colorB, nombreB);

        // Líneas guía y valores del eje
        for (int i = 0; i <= 4; i++) {
            int y = arriba + alto - (alto * i / 4);
            g2.setColor(Tema.CREMA);
            g2.drawLine(izquierda, y, izquierda + ancho, y);
            g2.setColor(Tema.TEXTO_SUAVE);
            String valor = String.valueOf((int) (maximo * i / 4));
            g2.drawString(valor, izquierda - 8 - fm.stringWidth(valor), y + 4);
        }

        // Barras
        int grupos = etiquetas.size();
        int anchoGrupo = ancho / Math.max(grupos, 1);
        int anchoBarra = Math.max(8, Math.min(28, anchoGrupo / 4));
        for (int i = 0; i < grupos; i++) {
            int centro = izquierda + anchoGrupo * i + anchoGrupo / 2;
            dibujarBarra(g2, centro - anchoBarra - 2, arriba, alto, anchoBarra, serieA.get(i).doubleValue(), maximo, colorA);
            dibujarBarra(g2, centro + 2, arriba, alto, anchoBarra, serieB.get(i).doubleValue(), maximo, colorB);
            g2.setColor(Tema.TEXTO_SUAVE);
            String etiqueta = etiquetas.get(i);
            g2.drawString(etiqueta, centro - fm.stringWidth(etiqueta) / 2, getHeight() - 8);
        }
        g2.dispose();
    }

    private void dibujarBarra(Graphics2D g2, int x, int arriba, int alto, int anchoBarra,
                              double valor, double maximo, Color color) {
        int h = (int) Math.round(alto * valor / maximo);
        if (h <= 0) {
            return;
        }
        g2.setColor(color);
        g2.fillRoundRect(x, arriba + alto - h, anchoBarra, h, 6, 6);
        g2.fillRect(x, arriba + alto - Math.min(h, 4), anchoBarra, Math.min(h, 4));   // base recta
    }

    private void dibujarLeyenda(Graphics2D g2, int x, int y, Color color, String texto) {
        g2.setColor(color);
        g2.fillRoundRect(x, y, 12, 12, 4, 4);
        g2.setColor(Tema.TEXTO);
        g2.drawString(texto, x + 18, y + 11);
    }
}
