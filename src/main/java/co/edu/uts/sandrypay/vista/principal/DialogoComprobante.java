package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.servicio.AutenticacionService;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Comprobante de un movimiento de DUTS (se muestra al enviar o al consultar un movimiento). */
public class DialogoComprobante extends JDialog {

    public DialogoComprobante(Component padre, Transaccion t, AutenticacionService auth) {
        super((Window) SwingUtilities.getWindowAncestor(padre), "Comprobante", ModalityType.APPLICATION_MODAL);
        setResizable(false);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new EmptyBorder(28, 30, 24, 30));
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));

        JComponent check = new MarcaExito(64);
        check.setAlignmentX(CENTER_ALIGNMENT);
        caja.add(check);
        caja.add(Box.createVerticalStrut(12));
        caja.add(centrado(Tema.etiqueta("Comprobante de " + t.getTipo().getEtiqueta().toLowerCase(), Font.BOLD, 18, Tema.TEXTO)));
        caja.add(Box.createVerticalStrut(4));
        caja.add(centrado(Tema.etiqueta(Formato.duts(t.getMonto()), Font.BOLD, 30, Tema.VERDE)));
        caja.add(Box.createVerticalStrut(18));

        caja.add(dato("Comprobante N.º", t.getId()));
        caja.add(dato("Fecha", Formato.fechaHora(t.getFecha())));
        if (t instanceof Transferencia tr) {
            caja.add(dato("Envía", auth.nombreDeCuenta(tr.getNumeroCuentaOrigen())
                    + " (" + tr.getNumeroCuentaOrigen() + ")"));
            caja.add(dato("Recibe", auth.nombreDeCuenta(tr.getNumeroCuentaDestino())
                    + " (" + tr.getNumeroCuentaDestino() + ")"));
        } else {
            caja.add(dato("Cuenta", auth.nombreDeCuenta(t.getNumeroCuenta()) + " (" + t.getNumeroCuenta() + ")"));
        }
        caja.add(dato("Descripción", t.getDescripcion()));
        tarjeta.add(caja);

        JButton cerrar = Tema.botonPrimario("Listo");
        cerrar.addActionListener(e -> dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pie.setOpaque(false);
        pie.add(cerrar);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.CREMA);
        raiz.setBorder(new EmptyBorder(18, 18, 18, 18));
        raiz.add(tarjeta, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().setDefaultButton(cerrar);
        pack();
        setSize(new Dimension(Math.max(getWidth(), 460), getHeight()));
        setLocationRelativeTo(padre);
    }

    private JPanel dato(String etiqueta, String valor) {
        JPanel linea = new JPanel(new BorderLayout(20, 0));
        linea.setOpaque(false);
        linea.setBorder(new MatteBorder(0, 0, 1, 0, Tema.CREMA));
        linea.add(Tema.etiqueta(etiqueta, Font.PLAIN, 13, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        JLabel v = Tema.etiqueta(valor, Font.BOLD, 13, Tema.TEXTO);
        v.setHorizontalAlignment(JLabel.RIGHT);
        linea.add(v, BorderLayout.CENTER);
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        linea.setPreferredSize(new Dimension(380, 34));
        linea.setAlignmentX(CENTER_ALIGNMENT);
        return linea;
    }

    /** Círculo verde claro con un visto dibujado. */
    private static class MarcaExito extends JComponent {
        private final int tamano;

        MarcaExito(int tamano) {
            this.tamano = tamano;
            Dimension d = new Dimension(tamano, tamano);
            setPreferredSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.VERDE_CLARO);
            g2.fillOval(0, 0, tamano, tamano);
            g2.setColor(Tema.VERDE);
            g2.setStroke(new BasicStroke(tamano / 12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawPolyline(new int[]{tamano * 30 / 100, tamano * 45 / 100, tamano * 72 / 100},
                    new int[]{tamano * 52 / 100, tamano * 66 / 100, tamano * 38 / 100}, 3);
            g2.dispose();
        }
    }

    private JPanel centrado(JLabel label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setOpaque(false);
        p.add(label);
        p.setAlignmentX(CENTER_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height + 2));
        return p;
    }
}
