package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Insignia;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.border.EmptyBorder;

/** Tarjeta visual de un evento, con el botón para inscribirse o darse de baja. */
class TarjetaEvento extends Tarjeta {

    TarjetaEvento(Sistema sistema, Evento evento, Usuario usuario, Runnable alCambiar) {
        super(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(18, 20, 18, 20));
        Color[] colores = Tema.colorCategoria(evento.getCategoria());

        // ---- Insignias ----
        JPanel insignias = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        insignias.setOpaque(false);
        insignias.add(new Insignia(evento.getCategoria().getEtiqueta(), colores[0], colores[1]));
        if (evento.otorgaDUTS()) {
            insignias.add(new Insignia("Gana " + Formato.duts(evento.getRecompensa()),
                    Tema.VERDE_OSCURO, Tema.LIMA));
        }
        if (usuario instanceof Estudiante && evento.estaInscrito(usuario.getId())) {
            insignias.add(new Insignia("Inscrito", Tema.VERDE, Tema.VERDE_CLARO));
        }
        insignias.setBorder(new EmptyBorder(0, -6, 0, 0));
        add(insignias, BorderLayout.NORTH);

        // ---- Texto ----
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(izquierda(Tema.etiqueta(evento.getNombre(), Font.BOLD, 17, Tema.TEXTO)));
        textos.add(Box.createVerticalStrut(4));
        textos.add(izquierda(Tema.etiqueta("<html><div style='width:330px'>" + evento.getDescripcion()
                + "</div></html>", Font.PLAIN, 13, Tema.TEXTO_SUAVE)));
        textos.add(Box.createVerticalStrut(10));
        textos.add(izquierda(Tema.etiqueta("Fecha:  " + Formato.fechaHora(evento.getFechaHora()),
                Font.PLAIN, 13, Tema.TEXTO)));
        textos.add(izquierda(Tema.etiqueta("Lugar:  " + evento.getLugar(), Font.PLAIN, 13, Tema.TEXTO)));
        if (evento instanceof EventoConDUTS conDuts) {
            textos.add(izquierda(Tema.etiqueta("Requisito:  " + conDuts.getRequisito(),
                    Font.PLAIN, 13, Tema.TEXTO)));
        }
        add(textos, BorderLayout.CENTER);

        // ---- Cupos + acción ----
        JProgressBar cupos = new JProgressBar(0, evento.getCupoMaximo());
        cupos.setValue(evento.getInscritos().size());
        cupos.setForeground(evento.hayCupo() ? Tema.VERDE : Tema.ROJO);
        cupos.setBackground(Tema.CREMA);
        JPanel infoCupos = new JPanel(new BorderLayout(0, 4));
        infoCupos.setOpaque(false);
        infoCupos.add(Tema.etiqueta(evento.getInscritos().size() + " de " + evento.getCupoMaximo()
                + " cupos ocupados", Font.PLAIN, 12, Tema.TEXTO_SUAVE), BorderLayout.NORTH);
        infoCupos.add(cupos, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(16, 0));
        pie.setOpaque(false);
        pie.add(infoCupos, BorderLayout.CENTER);
        JComponent accion = crearAccion(sistema, evento, usuario, alCambiar);
        if (accion != null) {
            pie.add(accion, BorderLayout.EAST);
        }
        add(pie, BorderLayout.SOUTH);
    }

    /** POLIMORFISMO en la vista: el estudiante ve botones; el administrador, solo la información. */
    private JComponent crearAccion(Sistema sistema, Evento evento, Usuario usuario, Runnable alCambiar) {
        if (!(usuario instanceof Estudiante estudiante)) {
            return null;
        }
        if (evento.yaPaso()) {
            return Tema.etiqueta("Finalizado", Font.BOLD, 13, Tema.TEXTO_SUAVE);
        }
        if (evento.estaInscrito(estudiante.getId())) {
            JButton baja = Tema.botonPeligro("Darme de baja");
            baja.addActionListener(e -> {
                if (Tema.confirmar(this, "¿Darte de baja de \"" + evento.getNombre() + "\"?")) {
                    if (Tema.ejecutar(this, () -> sistema.getEventos().darDeBaja(evento.getId(), estudiante.getId()))) {
                        alCambiar.run();
                    }
                }
            });
            return baja;
        }
        if (!evento.hayCupo()) {
            JButton lleno = Tema.botonSecundario("Sin cupos");
            lleno.setEnabled(false);
            return lleno;
        }
        JButton inscribir = Tema.botonPrimario("Inscribirme");
        inscribir.addActionListener(e -> {
            if (Tema.ejecutar(this, () -> sistema.getEventos().inscribir(evento.getId(), estudiante.getId()))) {
                String extra = evento.otorgaDUTS()
                        ? "\nCuando Bienestar confirme tu participación recibirás "
                          + Formato.duts(evento.getRecompensa()) + "."
                        : "";
                Tema.exito(this, "¡Listo! Quedaste inscrito(a) en \"" + evento.getNombre() + "\"." + extra);
                alCambiar.run();
            }
        });
        return inscribir;
    }

    private static JComponent izquierda(JLabel label) {
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }
}
