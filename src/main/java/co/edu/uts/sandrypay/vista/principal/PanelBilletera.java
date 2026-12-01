package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Cuenta;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Periodo;
import co.edu.uts.sandrypay.modelo.TipoTransaccion;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.persistencia.ExportadorCsv;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import co.edu.uts.sandrypay.servicio.AutenticacionService;
import co.edu.uts.sandrypay.servicio.BilleteraService;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.util.Validador;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Mi billetera (estudiante): saldo actual, historial con filtros,
 * registrar un pago, editar la nota de un movimiento y ver su comprobante.
 */
public class PanelBilletera extends PanelBase {

    private static final String[] PERIODOS = {"Todo el historial", "Esta semana", "Este mes",
        "Este semestre", "Este año"};

    private final Sistema sistema;
    private final Estudiante estudiante;

    private final JLabel saldo = Tema.etiqueta("", Font.BOLD, 34, Tema.BLANCO);
    private final JLabel resumen = Tema.subtitulo("");
    private final JTextField buscar = Tema.campo("Buscar por descripción o persona...");
    private final JComboBox<String> filtroPeriodo = new JComboBox<>(PERIODOS);
    private final JComboBox<String> filtroTipo = new JComboBox<>();
    private final DefaultTableModel modelo = Tabla.modelo("Fecha", "Tipo", "Descripción", "Detalle", "Monto (DUTS)");
    private final JTable tabla = Tabla.crear(modelo);
    private List<Transaccion> visibles = new ArrayList<>();
    private boolean construido;

    public PanelBilletera(Sistema sistema, Estudiante estudiante) {
        this.sistema = sistema;
        this.estudiante = estudiante;
        filtroTipo.addItem("Todos los tipos");
        for (TipoTransaccion tipo : TipoTransaccion.values()) {
            filtroTipo.addItem(tipo.getEtiqueta());
        }
    }

    @Override
    public void refrescar() {
        if (!construido) {
            construir();
            construido = true;
        }
        Cuenta cuenta = sistema.getBilletera().cuentaDe(estudiante);
        saldo.setText(Formato.duts(cuenta.getSaldo()));
        aplicarFiltros();
    }

    private void construir() {
        limpiar();
        encabezado("Mi billetera", "Todos tus movimientos de DUTS en un solo lugar");

        // ---- Saldo + acciones ----
        Tarjeta tarjetaSaldo = new Tarjeta(new BorderLayout(20, 0), Tema.VERDE);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Tema.etiqueta("Saldo disponible · Cuenta " + estudiante.getNumeroCuenta(),
                Font.PLAIN, 14, new Color(0xD5E3D9)));
        textos.add(Box.createVerticalStrut(4));
        textos.add(saldo);
        tarjetaSaldo.add(textos, BorderLayout.CENTER);

        JButton pagar = Tema.botonSecundario("Registrar pago");
        JButton editar = Tema.botonSecundario("Editar nota");
        JButton comprobante = Tema.botonSecundario("Ver comprobante");
        JButton exportar = Tema.botonSecundario("Exportar CSV");
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        acciones.add(pagar);
        acciones.add(editar);
        acciones.add(comprobante);
        acciones.add(exportar);
        exportar.addActionListener(e -> exportarCsv());
        JPanel envoltura = new JPanel(new java.awt.GridBagLayout());
        envoltura.setOpaque(false);
        envoltura.add(acciones);
        tarjetaSaldo.add(envoltura, BorderLayout.EAST);
        agregar(tarjetaSaldo, 0, 22);

        // ---- Filtros ----
        buscar.setPreferredSize(new Dimension(280, 40));
        buscar.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        filtroPeriodo.setPreferredSize(new Dimension(170, 40));
        filtroTipo.setPreferredSize(new Dimension(200, 40));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        filtros.add(buscar);
        filtros.add(filtroPeriodo);
        filtros.add(filtroTipo);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(Tema.seccion("Historial de movimientos"), BorderLayout.NORTH);
        barra.add(filtros, BorderLayout.CENTER);
        filtros.setBorder(new javax.swing.border.EmptyBorder(10, -10, 6, 0));
        barra.add(resumen, BorderLayout.SOUTH);
        agregar(barra, 0, 10);

        // ---- Tabla ----
        Tabla.colorearMontos(tabla, 4);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(230);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(200);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 37 * 10 + 8));
        agregar(scroll, 0, 6);
        agregar(Tema.etiqueta("Doble clic en un movimiento para ver su comprobante.",
                Font.PLAIN, 12, Tema.TEXTO_SUAVE), 0, 0);
        terminar();

        // ---- Eventos ----
        filtroPeriodo.addActionListener(e -> aplicarFiltros());
        filtroTipo.addActionListener(e -> aplicarFiltros());
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });
        pagar.addActionListener(e -> registrarPago());
        editar.addActionListener(e -> editarNota());
        comprobante.addActionListener(e -> verComprobante());
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verComprobante();
                }
            }
        });
    }

    /** Vuelve a llenar la tabla según la búsqueda, el periodo y el tipo elegidos. */
    private void aplicarFiltros() {
        BilleteraService billetera = sistema.getBilletera();
        AutenticacionService auth = sistema.getAutenticacion();
        String numero = estudiante.getNumeroCuenta();
        String texto = buscar.getText().trim().toLowerCase(Locale.ROOT);
        LocalDate desde = inicioPeriodoElegido();
        String tipo = filtroTipo.getSelectedIndex() == 0 ? null : (String) filtroTipo.getSelectedItem();

        visibles = new ArrayList<>();
        modelo.setRowCount(0);
        BigDecimal entradas = BigDecimal.ZERO;
        BigDecimal salidas = BigDecimal.ZERO;
        for (Transaccion t : billetera.movimientosDe(numero)) {
            String detalle = TextoMovimiento.detalle(t, numero, auth);
            boolean coincideTexto = texto.isEmpty()
                    || t.getDescripcion().toLowerCase(Locale.ROOT).contains(texto)
                    || detalle.toLowerCase(Locale.ROOT).contains(texto);
            boolean coincideFecha = desde == null || !t.getFecha().toLocalDate().isBefore(desde);
            boolean coincideTipo = tipo == null || t.getTipo().getEtiqueta().equals(tipo);
            if (coincideTexto && coincideFecha && coincideTipo) {
                BigDecimal efecto = t.efectoSobre(numero);
                visibles.add(t);
                modelo.addRow(new Object[]{Formato.fechaHora(t.getFecha()), t.getTipo().getEtiqueta(),
                    t.getDescripcion(), detalle, Formato.conSigno(efecto)});
                if (efecto.signum() > 0) {
                    entradas = entradas.add(efecto);
                } else {
                    salidas = salidas.add(efecto.abs());
                }
            }
        }
        resumen.setText(visibles.size() + " movimientos  ·  Entradas " + Formato.ingreso(entradas)
                + "  ·  Salidas " + Formato.gasto(salidas) + "  (DUTS)");
    }

    private LocalDate inicioPeriodoElegido() {
        LocalDate hoy = LocalDate.now();
        return switch (filtroPeriodo.getSelectedIndex()) {
            case 1 -> Periodo.SEMANA.inicioDe(hoy);
            case 2 -> Periodo.MES.inicioDe(hoy);
            case 3 -> Periodo.SEMESTRE.inicioDe(hoy);
            case 4 -> Periodo.ANIO.inicioDe(hoy);
            default -> null;
        };
    }

    private Transaccion seleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Tema.error(this, "Primero selecciona un movimiento de la tabla.");
            return null;
        }
        return visibles.get(tabla.convertRowIndexToModel(fila));
    }

    // ---------------- Acciones ----------------

    private void registrarPago() {
        JTextField monto = Tema.campo("Ej: 12,50");
        JTextField descripcion = Tema.campo("Ej: Almuerzo cafetería");
        Formulario form = new Formulario()
                .componente(Tema.subtitulo("Registra un pago que hiciste con tus DUTS."), 0)
                .componente(new JLabel(" "), 0)
                .campo("Monto (DUTS)", monto)
                .campo("Descripción", descripcion);
        form.setPreferredSize(new Dimension(360, form.getPreferredSize().height));
        if (JOptionPane.showConfirmDialog(this, form, "Registrar pago", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        Tema.ejecutar(this, () -> {
            Transaccion pago = sistema.getBilletera().registrarPago(estudiante,
                    Validador.montoDesdeTexto(monto.getText()), descripcion.getText());
            refrescar();
            new DialogoComprobante(this, pago, sistema.getAutenticacion()).setVisible(true);
        });
    }

    private void editarNota() {
        Transaccion t = seleccionada();
        if (t == null) {
            return;
        }
        String nueva = (String) JOptionPane.showInputDialog(this, "Nueva descripción del movimiento:",
                "Editar nota", JOptionPane.PLAIN_MESSAGE, null, null, t.getDescripcion());
        if (nueva != null) {
            Tema.ejecutar(this, () -> {
                sistema.getBilletera().actualizarDescripcion(t.getId(), nueva);
                refrescar();
            });
        }
    }

    /** Guarda en un archivo CSV los movimientos que se ven en la tabla (respeta los filtros). */
    private void exportarCsv() {
        if (visibles.isEmpty()) {
            Tema.error(this, "No hay movimientos para exportar con los filtros actuales.");
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar historial de movimientos");
        selector.setFileFilter(new FileNameExtensionFilter("Archivo CSV (Excel)", "csv"));
        selector.setSelectedFile(new File("movimientos-" + estudiante.getNumeroCuenta() + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".csv");
        }
        String numero = estudiante.getNumeroCuenta();
        List<List<String>> filas = new ArrayList<>();
        for (Transaccion t : visibles) {
            filas.add(List.of(Formato.fechaHora(t.getFecha()), t.getTipo().getEtiqueta(), t.getDescripcion(),
                    TextoMovimiento.detalle(t, numero, sistema.getAutenticacion()),
                    Formato.numero(t.efectoSobre(numero)), t.getId()));   // coma decimal para Excel en español
        }
        File destino = archivo;
        if (Tema.ejecutar(this, () -> ExportadorCsv.escribir(destino.toPath(),
                List.of("Fecha", "Tipo", "Descripción", "Detalle", "Monto (DUTS)", "Comprobante"), filas))) {
            Tema.exito(this, "Se exportaron " + filas.size() + " movimientos a:\n" + destino.getAbsolutePath());
        }
    }

    private void verComprobante() {
        Transaccion t = seleccionada();
        if (t != null) {
            new DialogoComprobante(this, t, sistema.getAutenticacion()).setVisible(true);
        }
    }
}
