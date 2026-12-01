package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.RankingService.Posicion;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Avatar;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Ranking de estudiantes por DUTS ganados en eventos (podio + tabla completa). */
public class PanelRanking extends PanelBase {

    private static final Color[] MEDALLAS = {new Color(0xD4A72C), new Color(0x9AA3AB), new Color(0xB07A4A)};

    private final Sistema sistema;
    private final Usuario usuario;

    public PanelRanking(Sistema sistema, Usuario usuario) {
        this.sistema = sistema;
        this.usuario = usuario;
    }

    @Override
    public void refrescar() {
        List<Posicion> ranking = sistema.getRanking().ranking();
        limpiar();
        encabezado("Ranking DUTS", "Estudiantes que más DUTS han ganado participando en eventos UTS");

        if (usuario instanceof Estudiante e) {
            int puesto = sistema.getRanking().puestoDe(e);
            Tarjeta aviso = new Tarjeta(new BorderLayout(), Tema.LIMA_SUAVE);
            aviso.setBorder(new EmptyBorder(12, 18, 12, 18));
            String mensaje;
            if (puesto == 1) {
                mensaje = "¡Vas de primero entre " + ranking.size() + " estudiantes! Sigue participando para mantenerte.";
            } else if (puesto > 1) {
                mensaje = "Estás en el puesto #" + puesto + " de " + ranking.size()
                        + ". ¡Participa en eventos de \"Gana DUTS\" para subir!";
            } else {
                mensaje = "Aún no apareces en el ranking.";
            }
            aviso.add(Tema.etiqueta(mensaje, Font.BOLD, 14, Tema.VERDE_OSCURO));
            agregar(aviso, 0, 20);
        }

        // ---- Podio ----
        JPanel podio = new JPanel(new GridLayout(1, 3, 16, 0));
        podio.setOpaque(false);
        for (int i = 0; i < 3; i++) {
            podio.add(i < ranking.size() ? tarjetaPodio(ranking.get(i)) : new JLabel());
        }
        agregar(podio, 0, 24);

        // ---- Tabla completa ----
        agregar(Tema.seccion("Clasificación completa"), 0, 12);
        DefaultTableModel modelo = Tabla.modelo("Puesto", "Estudiante", "Programa", "Ganado en eventos (DUTS)",
                "Saldo actual (DUTS)");
        for (Posicion p : ranking) {
            modelo.addRow(new Object[]{"#" + p.puesto(), p.estudiante().getNombreCompleto(),
                p.estudiante().getPrograma(), Formato.numero(p.ganadosEnEventos()), Formato.numero(p.saldo())});
        }
        JTable tabla = Tabla.crear(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(260);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 37 * (Math.max(ranking.size(), 3) + 2)));
        agregar(scroll, 0, 0);
        terminar();
    }

    private JPanel tarjetaPodio(Posicion p) {
        boolean soyYo = p.estudiante().getId().equals(usuario.getId());
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(), soyYo ? Tema.VERDE_CLARO : Tema.BLANCO);
        tarjeta.setBorder(new EmptyBorder(20, 16, 20, 16));
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));

        Avatar medalla = new Avatar(String.valueOf(p.puesto()), 40, MEDALLAS[p.puesto() - 1], Tema.BLANCO);
        caja.add(centrado(medalla));
        caja.add(Box.createVerticalStrut(10));
        caja.add(centrado(new Avatar(p.estudiante().getIniciales(), 56)));
        caja.add(Box.createVerticalStrut(10));
        caja.add(centrado(Tema.etiqueta(p.estudiante().getNombreCompleto() + (soyYo ? " (tú)" : ""),
                Font.BOLD, 15, Tema.TEXTO)));
        caja.add(centrado(Tema.etiqueta(p.estudiante().getPrograma(), Font.PLAIN, 12, Tema.TEXTO_SUAVE)));
        caja.add(Box.createVerticalStrut(8));
        caja.add(centrado(Tema.etiqueta("+" + Formato.duts(p.ganadosEnEventos()), Font.BOLD, 20, Tema.VERDE)));
        caja.add(centrado(Tema.etiqueta("ganados en eventos", Font.PLAIN, 12, Tema.TEXTO_SUAVE)));
        tarjeta.add(caja);
        return tarjeta;
    }

    private static JPanel centrado(Component c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setOpaque(false);
        p.add(c);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height + 2));
        return p;
    }
}
