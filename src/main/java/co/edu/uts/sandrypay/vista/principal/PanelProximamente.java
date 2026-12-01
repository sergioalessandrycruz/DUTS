package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Sección del menú que se habilitará en una fase posterior del proyecto. */
public class PanelProximamente extends PanelBase {

    private final String seccion;

    public PanelProximamente(String seccion) {
        this.seccion = seccion;
    }

    @Override
    public void refrescar() {
        limpiar();
        encabezado(seccion, "Sección en desarrollo");
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(), Tema.LIMA_SUAVE);
        tarjeta.setBorder(new EmptyBorder(30, 30, 30, 30));
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.add(Tema.etiqueta("Muy pronto", Font.BOLD, 20, Tema.VERDE));
        caja.add(Box.createVerticalStrut(8));
        caja.add(Tema.etiqueta("La sección \"" + seccion + "\" se habilita en la siguiente fase del proyecto.",
                Font.PLAIN, 15, Tema.TEXTO));
        tarjeta.add(caja);
        agregar(tarjeta, 0, 0);
        terminar();
    }
}
