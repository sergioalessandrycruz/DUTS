package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.servicio.AutenticacionService;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.util.Validador;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Avatar;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Enviar DUTS a otro estudiante: buscar destinatario, monto, confirmar y comprobante. */
public class PanelEnviarDuts extends PanelBase {

    private final Sistema sistema;
    private final Estudiante estudiante;

    private final JTextField destinatario = Tema.campo("Correo, código estudiantil o número de cuenta");
    private final JTextField monto = Tema.campo("Ej: 10,00");
    private final JTextField descripcion = Tema.campo("Ej: Pago de apuntes (opcional)");
    private final JLabel saldoDisponible = Tema.subtitulo("");
    private final JPanel vistaDestinatario = new JPanel(new BorderLayout());
    private final JPanel recientes = new JPanel();
    private Estudiante destino;
    private boolean construido;

    public PanelEnviarDuts(Sistema sistema, Estudiante estudiante) {
        this.sistema = sistema;
        this.estudiante = estudiante;
    }

    @Override
    public void refrescar() {
        if (!construido) {
            construir();
            construido = true;
        }
        saldoDisponible.setText("Saldo disponible: "
                + Formato.duts(sistema.getBilletera().cuentaDe(estudiante).getSaldo()));
        actualizarRecientes();
    }

    private void construir() {
        limpiar();
        encabezado("Enviar DUTS", "Transfiere DUTS a otro estudiante de la UTS al instante");

        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 0.58;
        c.insets = new Insets(0, 0, 0, 18);
        cuerpo.add(tarjetaFormulario(), c);
        c.gridx = 1;
        c.weightx = 0.42;
        c.insets = new Insets(0, 0, 0, 0);
        cuerpo.add(tarjetaRecientes(), c);
        agregar(cuerpo, 0, 0);
        terminar();
    }

    private JPanel tarjetaFormulario() {
        JButton buscarBtn = Tema.botonSecundario("Buscar");
        buscarBtn.addActionListener(e -> buscarDestinatario(true));
        destinatario.addActionListener(e -> buscarDestinatario(true));
        destinatario.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                buscarDestinatario(false);
            }
        });
        JPanel filaBuscar = new JPanel(new BorderLayout(10, 0));
        filaBuscar.setOpaque(false);
        filaBuscar.add(destinatario, BorderLayout.CENTER);
        filaBuscar.add(buscarBtn, BorderLayout.EAST);

        vistaDestinatario.setOpaque(false);
        mostrarDestinatario(null);

        JButton enviar = Tema.botonPrimario("Enviar DUTS");
        enviar.addActionListener(e -> enviar());

        Formulario form = new Formulario()
                .componente(Tema.seccion("Datos del envío"), 0)
                .componente(new JLabel(" "), 0)
                .campo("¿A quién le envías?", filaBuscar)
                .componente(vistaDestinatario, 0)
                .campo("Monto (DUTS)", monto)
                .campo("Descripción", descripcion)
                .componente(saldoDisponible, 0)
                .componente(enviar, 16);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new EmptyBorder(22, 24, 24, 24));
        tarjeta.add(form, BorderLayout.NORTH);
        return tarjeta;
    }

    private JPanel tarjetaRecientes() {
        recientes.setOpaque(false);
        recientes.setLayout(new BoxLayout(recientes, BoxLayout.Y_AXIS));
        JPanel caja = new JPanel(new BorderLayout(0, 12));
        caja.setOpaque(false);
        caja.add(Tema.seccion("Envíos recientes"), BorderLayout.NORTH);
        caja.add(recientes, BorderLayout.CENTER);

        Tarjeta consejo = new Tarjeta(new BorderLayout(), Tema.LIMA_SUAVE);
        consejo.add(Tema.etiqueta("<html><div style='width:250px'><b>Consejo:</b> puedes buscar a tu "
                + "compañero por su correo institucional, su código estudiantil o su número de cuenta "
                + "(ej: SP-1002).</div></html>",
                Font.PLAIN, 13, Tema.TEXTO));
        caja.add(consejo, BorderLayout.SOUTH);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new EmptyBorder(22, 24, 24, 24));
        tarjeta.add(caja);
        return tarjeta;
    }

    /** Busca al destinatario y muestra su nombre para que el usuario confirme que es la persona correcta. */
    private void buscarDestinatario(boolean avisarSiNoExiste) {
        String texto = destinatario.getText().trim();
        if (texto.isEmpty()) {
            destino = null;
            mostrarDestinatario(null);
            return;
        }
        destino = sistema.getAutenticacion().buscarEstudiante(texto)
                .filter(e -> !e.getId().equals(estudiante.getId()))
                .orElse(null);
        mostrarDestinatario(destino);
        if (destino == null && avisarSiNoExiste) {
            Tema.error(this, "No encontramos a ningún otro estudiante con \"" + texto + "\".");
        }
    }

    private void mostrarDestinatario(Estudiante e) {
        vistaDestinatario.removeAll();
        if (e != null) {
            Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0), Tema.VERDE_CLARO);
            tarjeta.setBorder(new EmptyBorder(10, 12, 10, 12));
            tarjeta.add(new Avatar(e.getIniciales(), 40), BorderLayout.WEST);
            JPanel textos = new JPanel();
            textos.setOpaque(false);
            textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
            textos.add(Tema.etiqueta(e.getNombreCompleto(), Font.BOLD, 14, Tema.TEXTO));
            textos.add(Tema.etiqueta(e.getPrograma() + " · " + e.getNumeroCuenta(), Font.PLAIN, 12, Tema.TEXTO_SUAVE));
            tarjeta.add(textos, BorderLayout.CENTER);
            vistaDestinatario.add(tarjeta);
            vistaDestinatario.setBorder(new EmptyBorder(0, 0, 14, 0));
        } else {
            vistaDestinatario.setBorder(null);
        }
        vistaDestinatario.revalidate();
        vistaDestinatario.repaint();
    }

    private void enviar() {
        buscarDestinatario(false);
        Tema.ejecutar(this, () -> {
            if (destino == null) {
                throw new ValidacionException("Escribe el correo, código o cuenta de un estudiante válido.");
            }
            BigDecimal valor = Validador.montoDesdeTexto(monto.getText());
            if (!Tema.confirmar(this, "¿Enviar " + Formato.duts(valor) + " a " + destino.getNombreCompleto()
                    + " (" + destino.getNumeroCuenta() + ")?")) {
                return;
            }
            Transferencia t = sistema.getBilletera().transferir(estudiante, destino, valor, descripcion.getText());
            destinatario.setText("");
            monto.setText("");
            descripcion.setText("");
            destino = null;
            mostrarDestinatario(null);
            refrescar();
            new DialogoComprobante(this, t, sistema.getAutenticacion()).setVisible(true);
        });
    }

    private void actualizarRecientes() {
        recientes.removeAll();
        AutenticacionService auth = sistema.getAutenticacion();
        String numero = estudiante.getNumeroCuenta();
        List<Transaccion> envios = sistema.getBilletera().movimientosDe(numero).stream()
                .filter(t -> t instanceof Transferencia)
                .limit(6)
                .toList();
        if (envios.isEmpty()) {
            recientes.add(Tema.subtitulo("Aún no has enviado ni recibido DUTS."));
        }
        for (Transaccion t : envios) {
            BigDecimal efecto = t.efectoSobre(numero);
            JPanel linea = new JPanel(new BorderLayout(10, 0));
            linea.setOpaque(false);
            linea.setBorder(new MatteBorder(0, 0, 1, 0, Tema.CREMA));
            JPanel textos = new JPanel();
            textos.setOpaque(false);
            textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
            textos.add(Tema.etiqueta(TextoMovimiento.detalle(t, numero, auth), Font.BOLD, 13, Tema.TEXTO));
            textos.add(Tema.etiqueta(Formato.fechaHora(t.getFecha()) + " · " + recortar(t.getDescripcion(), 22),
                    Font.PLAIN, 12, Tema.TEXTO_SUAVE));
            textos.setBorder(new EmptyBorder(8, 0, 8, 0));
            linea.add(textos, BorderLayout.CENTER);
            linea.add(Tema.etiqueta(Formato.conSigno(efecto), Font.BOLD, 14,
                    efecto.signum() < 0 ? Tema.ROJO : Tema.VERDE), BorderLayout.EAST);
            linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
            linea.setAlignmentX(LEFT_ALIGNMENT);
            recientes.add(linea);
        }
        recientes.add(Box.createVerticalGlue());
        recientes.revalidate();
        recientes.repaint();
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + "…";
    }
}
