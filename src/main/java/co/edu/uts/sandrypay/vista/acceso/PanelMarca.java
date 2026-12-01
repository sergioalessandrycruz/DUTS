package co.edu.uts.sandrypay.vista.acceso;

import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Logo;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Lado izquierdo de la ventana de acceso: marca, eslogan y beneficios. */
public class PanelMarca extends JPanel {

    public PanelMarca() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(56, 52, 40, 52));

        Logo logo = new Logo(64);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        add(logo);
        add(Box.createVerticalStrut(28));

        add(texto("Sandry Pay", Font.BOLD, 40, Tema.BLANCO));
        add(Box.createVerticalStrut(6));
        add(texto("Tu dinero digital UTS, en un solo lugar.", Font.PLAIN, 17, Tema.LIMA));
        add(Box.createVerticalStrut(40));

        add(beneficio("Consulta tu saldo de DUTS al instante"));
        add(beneficio("Envía DUTS a tus compañeros en segundos"));
        add(beneficio("Gana DUTS participando en eventos UTS"));
        add(beneficio("Revisa tus promedios por semana, mes y semestre"));

        add(Box.createVerticalGlue());
        add(texto("Universitaria Tecnológica de Santander", Font.PLAIN, 12.5f, new Color(0xBFD0C4)));
    }

    private JLabel texto(String contenido, int estilo, float tamano, Color color) {
        JLabel label = Tema.etiqueta(contenido, estilo, tamano, color);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JLabel beneficio(String contenido) {
        JLabel label = texto("<html><font color='#C3D730'>●</font>&nbsp;&nbsp;" + contenido + "</html>",
                Font.PLAIN, 15, new Color(0xE6EEE8));
        label.setBorder(new EmptyBorder(0, 0, 16, 0));
        return label;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, Tema.VERDE, getWidth(), getHeight(), Tema.VERDE_OSCURO));
        g2.fillRect(0, 0, getWidth(), getHeight());
        // círculos decorativos translúcidos
        g2.setColor(new Color(195, 215, 48, 28));
        g2.fillOval(getWidth() - 220, getHeight() - 260, 360, 360);
        g2.setColor(new Color(255, 255, 255, 14));
        g2.fillOval(getWidth() - 140, -90, 240, 240);
        g2.dispose();
    }
}
