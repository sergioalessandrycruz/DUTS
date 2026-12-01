package co.edu.uts.sandrypay.vista.componentes;

import co.edu.uts.sandrypay.vista.Tema;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Ayuda a armar formularios verticales: etiqueta arriba, campo abajo.
 * Uso: new Formulario().campo("Correo", campoCorreo).campo("Contraseña", campoClave);
 */
public class Formulario extends JPanel {

    private int fila = 0;

    public Formulario() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    /** Agrega una etiqueta y debajo su campo. */
    public Formulario campo(String etiqueta, JComponent componente) {
        JLabel label = Tema.etiqueta(etiqueta, Font.BOLD, 12.5f, Tema.TEXTO_SUAVE);
        agregar(label, 0, 6);
        agregar(componente, 0, 14);
        return this;
    }

    /** Agrega dos campos lado a lado. */
    public Formulario fila(String etiqueta1, JComponent campo1, String etiqueta2, JComponent campo2) {
        JPanel par = new JPanel(new GridLayout(1, 2, 14, 0));
        par.setOpaque(false);
        par.add(new Formulario().campo(etiqueta1, campo1));
        par.add(new Formulario().campo(etiqueta2, campo2));
        agregar(par, 0, 0);
        return this;
    }

    /** Agrega cualquier componente ocupando todo el ancho. */
    public Formulario componente(JComponent componente, int espacioArriba) {
        agregar(componente, espacioArriba, 0);
        return this;
    }

    private void agregar(JComponent componente, int arriba, int abajo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(arriba, 0, abajo, 0);
        add(componente, c);
    }
}
