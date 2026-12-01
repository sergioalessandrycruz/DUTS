package co.edu.uts.sandrypay.vista;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import co.edu.uts.sandrypay.modelo.CategoriaEvento;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;

/**
 * Colores, fuentes y componentes con el estilo de Sandry Pay.
 * Paleta inspirada en la UTS (verdes y lima) pero en tonos más suaves.
 */
public final class Tema {

    // ---------- Paleta ----------
    public static final Color VERDE = new Color(0x3D6B4F);
    public static final Color VERDE_HOVER = new Color(0x4C8060);
    public static final Color VERDE_OSCURO = new Color(0x22392B);
    public static final Color VERDE_MENU = new Color(0x2E4C3A);
    public static final Color VERDE_CLARO = new Color(0xE4EEE7);
    public static final Color LIMA = new Color(0xC3D730);
    public static final Color LIMA_SUAVE = new Color(0xF1F5D8);
    public static final Color CREMA = new Color(0xF6F3EC);
    public static final Color BLANCO = Color.WHITE;
    public static final Color BORDE = new Color(0xE4DFD3);
    public static final Color TEXTO = new Color(0x1F2A24);
    public static final Color TEXTO_SUAVE = new Color(0x6E7872);
    public static final Color ROJO = new Color(0xB85448);
    public static final Color ROJO_SUAVE = new Color(0xF7E6E3);
    public static final Color MORADO = new Color(0x7462A6);
    public static final Color MORADO_SUAVE = new Color(0xEEEAF7);
    public static final Color AZUL = new Color(0x3F6E99);
    public static final Color AZUL_SUAVE = new Color(0xE5EEF6);

    private static final String FUENTE = "Segoe UI";

    private Tema() {
    }

    /** Aplica FlatLaf y los ajustes globales. Se llama una vez al iniciar. */
    public static void configurar() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", fuente(Font.PLAIN, 14));
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusColor", VERDE);
        UIManager.put("Component.focusedBorderColor", VERDE);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Table.rowHeight", 36);
        UIManager.put("Table.selectionBackground", VERDE_CLARO);
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("TableHeader.background", BLANCO);
        UIManager.put("TableHeader.separatorColor", BLANCO);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDE);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollPane.border", null);
        UIManager.put("OptionPane.buttonAreaBorder", null);
    }

    /** Color fuerte y suave de cada categoría de evento: {texto, fondo}. */
    public static Color[] colorCategoria(CategoriaEvento categoria) {
        return switch (categoria) {
            case ACADEMICO -> new Color[]{AZUL, AZUL_SUAVE};
            case CULTURAL -> new Color[]{MORADO, MORADO_SUAVE};
            case DEPORTIVO -> new Color[]{new Color(0xB06A1F), new Color(0xF8ECDD)};
            case TECNOLOGIA -> new Color[]{VERDE, VERDE_CLARO};
            case VOLUNTARIADO -> new Color[]{new Color(0x6A7F12), LIMA_SUAVE};
            case BIENESTAR -> new Color[]{new Color(0xA9496F), new Color(0xF6E4EC)};
        };
    }

    public static Font fuente(int estilo, float tamano) {
        return new Font(FUENTE, estilo, Math.round(tamano));
    }

    // ---------- Botones ----------

    public static JButton botonPrimario(String texto) {
        JButton boton = boton(texto, VERDE, BLANCO);
        boton.putClientProperty(FlatClientProperties.STYLE,
                "borderWidth:0; focusWidth:0; innerFocusWidth:0;"
                + "hoverBackground:#4C8060; pressedBackground:#2E4C3A");
        return boton;
    }

    public static JButton botonSecundario(String texto) {
        JButton boton = boton(texto, BLANCO, VERDE);
        boton.putClientProperty(FlatClientProperties.STYLE,
                "borderColor:#3D6B4F; focusWidth:0; innerFocusWidth:0; hoverBackground:#E4EEE7");
        return boton;
    }

    public static JButton botonPeligro(String texto) {
        JButton boton = boton(texto, ROJO_SUAVE, ROJO);
        boton.putClientProperty(FlatClientProperties.STYLE,
                "borderWidth:0; focusWidth:0; innerFocusWidth:0; hoverBackground:#F0D3CE");
        return boton;
    }

    /** Botón que parece un enlace (texto subrayable sin fondo). */
    public static JButton botonEnlace(String texto) {
        JButton boton = new JButton(texto);
        boton.setForeground(VERDE);
        boton.setFont(fuente(Font.BOLD, 13));
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setMargin(new Insets(0, 0, 0, 0));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private static JButton boton(String texto, Color fondo, Color frente) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(frente);
        boton.setFont(fuente(Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(boton.getPreferredSize().width + 24, 42));
        return boton;
    }

    // ---------- Campos de texto ----------

    public static JTextField campo(String ayuda) {
        JTextField campo = new JTextField();
        prepararCampo(campo, ayuda);
        return campo;
    }

    public static JPasswordField campoContrasena(String ayuda) {
        JPasswordField campo = new JPasswordField();
        prepararCampo(campo, ayuda);
        campo.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        return campo;
    }

    private static void prepararCampo(JTextField campo, String ayuda) {
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, ayuda);
        campo.setMargin(new Insets(8, 12, 8, 12));
        campo.setFont(fuente(Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(200, 42));
    }

    // ---------- Textos ----------

    public static JLabel titulo(String texto) {
        return etiqueta(texto, Font.BOLD, 26, TEXTO);
    }

    public static JLabel subtitulo(String texto) {
        return etiqueta(texto, Font.PLAIN, 14, TEXTO_SUAVE);
    }

    public static JLabel seccion(String texto) {
        return etiqueta(texto, Font.BOLD, 17, TEXTO);
    }

    public static JLabel etiqueta(String texto, int estilo, float tamano, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(estilo, tamano));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    // ---------- Mensajes ----------

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Sandry Pay", JOptionPane.WARNING_MESSAGE);
    }

    public static void exito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Sandry Pay", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Sandry Pay",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Ejecuta una acción y, si el sistema lanza un error propio (dato inválido,
     * saldo insuficiente, cupo lleno...), lo muestra al usuario en una ventana.
     */
    public static boolean ejecutar(Component padre, Runnable accion) {
        try {
            accion.run();
            return true;
        } catch (SandryPayException e) {
            error(padre, e.getMessage());
            return false;
        }
    }
}
