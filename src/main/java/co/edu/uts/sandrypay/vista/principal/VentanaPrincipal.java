package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.acceso.IconoApp;
import co.edu.uts.sandrypay.vista.acceso.VentanaAcceso;
import co.edu.uts.sandrypay.vista.componentes.Avatar;
import co.edu.uts.sandrypay.vista.componentes.BotonMenu;
import co.edu.uts.sandrypay.vista.componentes.Logo;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Ventana principal: menú lateral a la izquierda y la sección elegida a la derecha.
 * Las opciones del menú las da el propio usuario con getOpcionesMenu() (POLIMORFISMO):
 * un estudiante y un administrador ven menús distintos.
 */
public class VentanaPrincipal extends JFrame {

    private final Sistema sistema;
    private final Usuario usuario;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final Map<String, BotonMenu> botones = new LinkedHashMap<>();
    private final Map<String, PanelBase> paneles = new LinkedHashMap<>();
    private Avatar avatar;
    private JLabel nombreUsuario;

    public VentanaPrincipal(Sistema sistema, Usuario usuario) {
        super("Sandry Pay · " + usuario.getNombreCompleto());
        this.sistema = sistema;
        this.usuario = usuario;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);   // abre maximizada para aprovechar la pantalla
        setIconImage(IconoApp.crear());

        contenido.setBackground(Tema.CREMA);
        for (String opcion : usuario.getOpcionesMenu()) {
            PanelBase panel = crearPanel(opcion);
            paneles.put(opcion, panel);
            contenido.add(panel, opcion);
        }

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(crearMenuLateral(), BorderLayout.WEST);
        raiz.add(contenido, BorderLayout.CENTER);
        setContentPane(raiz);

        mostrar(usuario.getOpcionesMenu().get(0));
    }

    /** Crea el panel que corresponde a cada opción del menú. */
    private PanelBase crearPanel(String opcion) {
        return switch (opcion) {
            case "Inicio" -> usuario instanceof Estudiante e
                    ? new PanelInicioEstudiante(sistema, e)
                    : new PanelInicioAdmin(sistema, usuario);
            case "Mi billetera" -> new PanelBilletera(sistema, (Estudiante) usuario);
            case "Enviar DUTS" -> new PanelEnviarDuts(sistema, (Estudiante) usuario);
            case "Gestionar DUTS" -> new PanelGestionDuts(sistema);
            case "Eventos UTS" -> new PanelEventos(sistema, usuario, false);
            case "Gana DUTS" -> new PanelEventos(sistema, usuario, true);
            case "Mis eventos" -> new PanelMisEventos(sistema, (Estudiante) usuario);
            case "Gestionar eventos" -> new PanelGestionEventos(sistema);
            case "Usuarios" -> new PanelUsuarios(sistema, usuario);
            case "Ranking" -> new PanelRanking(sistema, usuario);
            case "Mi perfil" -> new PanelPerfil(sistema, usuario, this::actualizarDatosMenu);
            default -> new PanelProximamente(opcion);
        };
    }

    /** Muestra una sección: marca su botón y le pide al panel que recargue sus datos. */
    public void mostrar(String opcion) {
        botones.forEach((nombre, boton) -> boton.setSeleccionado(nombre.equals(opcion)));
        paneles.get(opcion).refrescar();   // POLIMORFISMO: cada panel se refresca a su manera
        tarjetas.show(contenido, opcion);
    }

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.VERDE_OSCURO);
        menu.setPreferredSize(new Dimension(250, 0));
        menu.setBorder(new EmptyBorder(24, 0, 20, 0));

        // Marca
        JPanel marca = filaIzquierda(18);
        marca.add(new Logo(38));
        marca.add(Box.createHorizontalStrut(10));
        marca.add(Tema.etiqueta("Sandry Pay", Font.BOLD, 20, Tema.BLANCO));
        menu.add(marca);
        menu.add(Box.createVerticalStrut(26));

        // Usuario
        JPanel datosUsuario = filaIzquierda(18);
        avatar = new Avatar(usuario.getIniciales(), 42);
        datosUsuario.add(avatar);
        datosUsuario.add(Box.createHorizontalStrut(10));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        nombreUsuario = Tema.etiqueta(usuario.getNombres(), Font.BOLD, 14, Tema.BLANCO);
        textos.add(nombreUsuario);
        textos.add(Tema.etiqueta(usuario.getRol().getEtiqueta(), Font.PLAIN, 12, new Color(0xA9C2B1)));
        datosUsuario.add(textos);
        menu.add(datosUsuario);
        menu.add(Box.createVerticalStrut(18));

        JPanel separador = new JPanel();
        separador.setOpaque(false);
        separador.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0x355443)));
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separador.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(separador);
        menu.add(Box.createVerticalStrut(14));

        JLabel tituloMenu = Tema.etiqueta("MENÚ", Font.BOLD, 11, new Color(0x88A592));
        tituloMenu.setBorder(new EmptyBorder(0, 24, 8, 0));
        tituloMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(tituloMenu);

        // Opciones (dependen del tipo de usuario)
        for (String opcion : usuario.getOpcionesMenu()) {
            BotonMenu boton = new BotonMenu(opcion);
            boton.addActionListener(e -> mostrar(opcion));
            botones.put(opcion, boton);
            menu.add(boton);
            menu.add(Box.createVerticalStrut(2));
        }

        menu.add(Box.createVerticalGlue());
        BotonMenu salir = new BotonMenu("Cerrar sesión");
        salir.setForeground(new Color(0xF0B8B0));
        salir.addActionListener(e -> cerrarSesion());
        menu.add(salir);
        return menu;
    }

    private JPanel filaIzquierda(int margen) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        fila.setOpaque(false);
        fila.setBorder(new EmptyBorder(0, margen, 0, margen));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        return fila;
    }

    /** Actualiza nombre e iniciales del menú cuando se edita el perfil. */
    private void actualizarDatosMenu() {
        nombreUsuario.setText(usuario.getNombres());
        avatar.setIniciales(usuario.getIniciales());
        setTitle("Sandry Pay · " + usuario.getNombreCompleto());
    }

    private void cerrarSesion() {
        if (Tema.confirmar(this, "¿Seguro que quieres cerrar sesión?")) {
            sistema.getAutenticacion().cerrarSesion();
            dispose();
            new VentanaAcceso(sistema).setVisible(true);
        }
    }
}
