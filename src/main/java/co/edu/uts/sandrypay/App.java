package co.edu.uts.sandrypay;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import co.edu.uts.sandrypay.interfaces.ProveedorCuentas;
import co.edu.uts.sandrypay.modelo.Administrador;
import co.edu.uts.sandrypay.modelo.CategoriaEvento;
import co.edu.uts.sandrypay.modelo.Cuenta;
import co.edu.uts.sandrypay.modelo.Deposito;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.EventoGeneral;
import co.edu.uts.sandrypay.modelo.RecompensaEvento;
import co.edu.uts.sandrypay.modelo.Retiro;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Punto de entrada de Sandry Pay.
 * FASE 1: ventana de demostración de los modelos POO (la interfaz completa llega en la Fase 3).
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::mostrarDemoModelos);
    }

    private static void mostrarDemoModelos() {
        JFrame ventana = new JFrame("Sandry Pay · Fase 1: modelos POO");
        ventana.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        ventana.setSize(760, 600);
        ventana.setLocationRelativeTo(null);

        JLabel titulo = new JLabel("  Sandry Pay — demostración de modelos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        titulo.setOpaque(true);
        titulo.setBackground(new Color(0x3D6B4F));
        titulo.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 8));

        JTextArea texto = new JTextArea(generarDemo());
        texto.setEditable(false);
        texto.setLineWrap(true);        // las líneas largas bajan de renglón
        texto.setWrapStyleWord(true);   // sin cortar palabras
        texto.setCaretPosition(0);      // empieza mostrando el inicio
        texto.setFont(new Font("Consolas", Font.PLAIN, 14));
        texto.setBackground(new Color(0xF7F4EC));
        texto.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(titulo, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(texto);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scroll, BorderLayout.CENTER);
        ventana.setContentPane(panel);
        ventana.setVisible(true);
    }

    /** Crea objetos de ejemplo y describe cómo se comportan (herencia y polimorfismo). */
    static String generarDemo() {
        StringBuilder sb = new StringBuilder();

        // ---- Usuarios: HERENCIA y POLIMORFISMO ----
        Estudiante laura = new Estudiante("Laura", "Gómez", "1098765432", "laura@uts.edu.co",
                "3001234567", "clave123", "1095001", "Ingeniería de Sistemas", 5);
        Estudiante andres = new Estudiante("Andrés", "Pérez", "1098111222", "andres@uts.edu.co",
                "3017654321", "clave456", "1095002", "Tecnología en Contabilidad", 3);
        Administrador admin = new Administrador("Admin", "UTS", "1000000001", "admin@uts.edu.co",
                "6076917700", "admin123", "Bienestar Institucional");

        sb.append("=== USUARIOS (lista de tipo Usuario) ===\n");
        List<Usuario> usuarios = List.of(laura, andres, admin);
        for (Usuario u : usuarios) {
            sb.append("• ").append(u).append("\n    ").append(u.getDescripcionPerfil())
              .append("\n    Menú: ").append(u.getOpcionesMenu()).append("\n");
        }
        sb.append("Login de Laura con 'clave123': ").append(laura.verificarContrasena("clave123")).append("\n");
        sb.append("Login de Laura con 'otra':     ").append(laura.verificarContrasena("otra")).append("\n\n");

        // ---- Cuentas y transacciones ----
        Map<String, Cuenta> cuentas = new HashMap<>();
        Cuenta cuentaLaura = new Cuenta("SP-0001", laura.getId());
        Cuenta cuentaAndres = new Cuenta("SP-0002", andres.getId());
        cuentas.put(cuentaLaura.getNumero(), cuentaLaura);
        cuentas.put(cuentaAndres.getNumero(), cuentaAndres);
        ProveedorCuentas proveedor = numero -> cuentas.get(numero);

        List<Transaccion> movimientos = List.of(
                new Deposito("SP-0001", new BigDecimal("100"), "Carga inicial"),
                new RecompensaEvento("SP-0001", new BigDecimal("25"), "EVT-1", "Hackathon UTS"),
                new Retiro("SP-0001", new BigDecimal("15.50"), "Almuerzo cafetería"),
                new Transferencia("SP-0001", "SP-0002", new BigDecimal("30"), "Pago apuntes"));

        sb.append("=== TRANSACCIONES (lista de tipo Transaccion) ===\n");
        for (Transaccion t : movimientos) {
            t.aplicar(proveedor);   // cada tipo se aplica a su manera
            sb.append("• ").append(t).append("\n    Efecto en SP-0001: ")
              .append(t.efectoSobre("SP-0001")).append("\n");
        }
        sb.append("Saldo final ").append(cuentaLaura).append("\n");
        sb.append("Saldo final ").append(cuentaAndres).append("\n");

        try {
            new Retiro("SP-0002", new BigDecimal("999"), "Compra grande").aplicar(proveedor);
        } catch (SandryPayException e) {
            sb.append("Intento de retirar 999 DUTS → ").append(e.getMessage()).append("\n\n");
        }

        // ---- Eventos ----
        Evento feria = new EventoGeneral("Feria de emprendimiento", "Muestra de proyectos",
                "Plazoleta central", CategoriaEvento.ACADEMICO, LocalDateTime.now().plusDays(5), 2);
        Evento hackathon = new EventoConDUTS("Hackathon UTS", "24 horas programando",
                "Edificio B", CategoriaEvento.TECNOLOGIA, LocalDateTime.now().plusDays(10), 50,
                new BigDecimal("25"), "Entregar un prototipo funcional");

        sb.append("=== EVENTOS (lista de tipo Evento) ===\n");
        for (Evento e : List.of(feria, hackathon)) {
            sb.append("• ").append(e).append(" · ¿Da DUTS? ").append(e.otorgaDUTS() ? "Sí" : "No")
              .append(" · Recompensa: ").append(e.getRecompensa()).append("\n");
        }
        feria.inscribir(laura.getId());
        feria.inscribir(andres.getId());
        sb.append("Inscritos en la feria: ").append(feria.getInscritos().size())
          .append(" · Cupos libres: ").append(feria.getCuposDisponibles()).append("\n");
        try {
            feria.inscribir(admin.getId());
        } catch (SandryPayException e) {
            sb.append("Tercer inscrito → ").append(e.getMessage()).append("\n");
        }
        feria.darDeBaja(andres.getId());
        sb.append("Andrés se da de baja → cupos libres: ").append(feria.getCuposDisponibles()).append("\n");

        return sb.toString();
    }
}
