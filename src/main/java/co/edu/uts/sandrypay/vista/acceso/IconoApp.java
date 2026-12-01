package co.edu.uts.sandrypay.vista.acceso;

import co.edu.uts.sandrypay.vista.componentes.Logo;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

/** Genera el ícono de la ventana a partir del componente Logo. */
public final class IconoApp {

    private IconoApp() {
    }

    public static Image crear() {
        int tamano = 64;
        Logo logo = new Logo(tamano);
        logo.setSize(tamano, tamano);
        BufferedImage imagen = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        logo.paint(g);
        g.dispose();
        return imagen;
    }
}
