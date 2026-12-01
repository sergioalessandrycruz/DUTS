package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Deposito;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Periodo;
import co.edu.uts.sandrypay.modelo.Retiro;
import co.edu.uts.sandrypay.modelo.TipoTransaccion;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.persistencia.ExportadorExcel;
import java.nio.file.Path;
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
import java.awt.GridLayout;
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
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Gestionar DUTS (administrador): CRUD completo de los movimientos.
 * C: cargar o descontar DUTS a un estudiante. R: tabla con filtros.
 * U: cambiar monto y descripción. D: eliminar revirtiendo el saldo.
 */
public class PanelGestionDuts extends PanelBase {

    private final Sistema sistema;

    private final JLabel totalCirculacion = valorIndicador(Tema.AZUL);
    private final JLabel depositosMes = valorIndicador(Tema.VERDE);
    private final JLabel retirosMes = valorIndicador(Tema.ROJO);
    private final JLabel cantidad = valorIndicador(Tema.MORADO);
    private final JTextField buscar = Tema.campo("Buscar por estudiante, cuenta o descripción...");
    private final JComboBox<String> filtroTipo = new JComboBox<>();
    private final DefaultTableModel modelo =
            Tabla.modelo("Fecha", "Cuenta(s)", "Estudiante(s)", "Tipo", "Descripción", "Monto (DUTS)");
    private final JTable tabla = Tabla.crear(modelo);
    private List<Transaccion> visibles = new ArrayList<>();
    private boolean construido;

    public PanelGestionDuts(Sistema sistema) {
        this.sistema = sistema;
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
        actualizarIndicadores();
        aplicarFiltros();
    }

    private void construir() {
        limpiar();
        encabezado("Gestionar DUTS", "Crea, consulta, edita y elimina movimientos de Dinero Digital UTS");

        JPanel indicadores = new JPanel(new GridLayout(1, 4, 14, 0));
        indicadores.setOpaque(false);
        indicadores.add(indicador("DUTS en circulación", totalCirculacion, Tema.AZUL_SUAVE));
        indicadores.add(indicador("Cargados este mes", depositosMes, Tema.VERDE_CLARO));
        indicadores.add(indicador("Gastados este mes", retirosMes, Tema.ROJO_SUAVE));
        indicadores.add(indicador("Movimientos totales", cantidad, Tema.MORADO_SUAVE));
        agregar(indicadores, 0, 24);

        // ---- Barra de herramientas ----
        buscar.setPreferredSize(new Dimension(230, 40));
        buscar.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        filtroTipo.setPreferredSize(new Dimension(165, 40));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        filtros.add(buscar);
        filtros.add(filtroTipo);

        JButton nuevo = Tema.botonPrimario("+ Nuevo");
        JButton editar = Tema.botonSecundario("Editar");
        JButton eliminar = Tema.botonPeligro("Eliminar");
        JButton exportar = Tema.botonSecundario("Excel");
        exportar.setToolTipText("Exportar los movimientos filtrados a Excel");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(nuevo);
        botones.add(editar);
        botones.add(eliminar);
        botones.add(exportar);
        exportar.addActionListener(e -> exportarExcel());

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(filtros, BorderLayout.WEST);
        barra.add(botones, BorderLayout.EAST);
        filtros.setBorder(new EmptyBorder(0, -10, 0, 0));
        agregar(barra, 0, 12);

        // ---- Tabla ----
        Tabla.colorearMontos(tabla, 5);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(190);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(200);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 37 * 11 + 8));
        agregar(scroll, 0, 6);
        agregar(Tema.etiqueta("Al editar o eliminar un movimiento, el saldo de las cuentas se ajusta automáticamente.",
                Font.PLAIN, 12, Tema.TEXTO_SUAVE), 0, 0);
        terminar();

        filtroTipo.addActionListener(e -> aplicarFiltros());
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });
        nuevo.addActionListener(e -> nuevoMovimiento());
        editar.addActionListener(e -> editarMovimiento());
        eliminar.addActionListener(e -> eliminarMovimiento());
    }

    private void actualizarIndicadores() {
        BilleteraService billetera = sistema.getBilletera();
        LocalDate inicioMes = Periodo.MES.inicioDe(LocalDate.now());
        BigDecimal cargados = BigDecimal.ZERO;
        BigDecimal gastados = BigDecimal.ZERO;
        List<Transaccion> todas = billetera.todasLasTransacciones();
        for (Transaccion t : todas) {
            if (t.getFecha().toLocalDate().isBefore(inicioMes)) {
                continue;
            }
            if (t instanceof Deposito) {          // incluye RecompensaEvento (herencia)
                cargados = cargados.add(t.getMonto());
            } else if (t instanceof Retiro) {
                gastados = gastados.add(t.getMonto());
            }
        }
        totalCirculacion.setText(Formato.numero(billetera.totalEnCirculacion()));
        depositosMes.setText(Formato.numero(cargados));
        retirosMes.setText(Formato.numero(gastados));
        cantidad.setText(String.valueOf(todas.size()));
    }

    private void aplicarFiltros() {
        AutenticacionService auth = sistema.getAutenticacion();
        String texto = buscar.getText().trim().toLowerCase(Locale.ROOT);
        String tipo = filtroTipo.getSelectedIndex() == 0 ? null : (String) filtroTipo.getSelectedItem();

        visibles = new ArrayList<>();
        modelo.setRowCount(0);
        for (Transaccion t : sistema.getBilletera().todasLasTransacciones()) {
            String cuentas = TextoMovimiento.cuentas(t);
            String personas = TextoMovimiento.participantes(t, auth);
            String todo = (cuentas + " " + personas + " " + t.getDescripcion()).toLowerCase(Locale.ROOT);
            boolean coincide = (texto.isEmpty() || todo.contains(texto))
                    && (tipo == null || t.getTipo().getEtiqueta().equals(tipo));
            if (coincide) {
                visibles.add(t);
                modelo.addRow(new Object[]{Formato.fechaHora(t.getFecha()), cuentas, personas,
                    t.getTipo().getEtiqueta(), t.getDescripcion(), montoConSigno(t)});
            }
        }
    }

    /** Depósitos con "+", retiros con "-", transferencias sin signo (solo mueven DUTS entre cuentas). */
    private String montoConSigno(Transaccion t) {
        if (t instanceof Transferencia) {
            return Formato.numero(t.getMonto());
        }
        return t instanceof Retiro ? Formato.gasto(t.getMonto()) : Formato.ingreso(t.getMonto());
    }

    private Transaccion seleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Tema.error(this, "Primero selecciona un movimiento de la tabla.");
            return null;
        }
        return visibles.get(tabla.convertRowIndexToModel(fila));
    }

    // ---------------- CRUD ----------------

    private void nuevoMovimiento() {
        List<Estudiante> estudiantes = sistema.getAutenticacion().estudiantes();
        JComboBox<String> estudiante = new JComboBox<>();
        for (Estudiante e : estudiantes) {
            estudiante.addItem(e.getNombreCompleto() + " · " + e.getNumeroCuenta());
        }
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Depósito (cargar DUTS)", "Retiro (descontar DUTS)"});
        JTextField monto = Tema.campo("Ej: 25,00");
        JTextField descripcion = Tema.campo("Ej: Apoyo monitoría académica");
        estudiante.setPreferredSize(new Dimension(360, 40));
        tipo.setPreferredSize(new Dimension(360, 40));

        Formulario form = new Formulario()
                .campo("Estudiante", estudiante)
                .campo("Tipo de movimiento", tipo)
                .fila("Monto (DUTS)", monto, "Descripción", descripcion);
        form.setPreferredSize(new Dimension(440, form.getPreferredSize().height));
        if (JOptionPane.showConfirmDialog(this, form, "Nuevo movimiento", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION || estudiantes.isEmpty()) {
            return;
        }
        Tema.ejecutar(this, () -> {
            String cuenta = estudiantes.get(estudiante.getSelectedIndex()).getNumeroCuenta();
            BigDecimal valor = Validador.montoDesdeTexto(monto.getText());
            Transaccion t = tipo.getSelectedIndex() == 0
                    ? new Deposito(cuenta, valor, descripcion.getText())
                    : new Retiro(cuenta, valor, descripcion.getText());
            sistema.getBilletera().registrar(t);
            refrescar();
            Tema.exito(this, "Movimiento registrado: " + t);
        });
    }

    private void editarMovimiento() {
        Transaccion t = seleccionada();
        if (t == null) {
            return;
        }
        JTextField monto = Tema.campo("Monto");
        JTextField descripcion = Tema.campo("Descripción");
        monto.setText(t.getMonto().toPlainString());
        descripcion.setText(t.getDescripcion());
        Formulario form = new Formulario()
                .componente(Tema.subtitulo(t.getTipo().getEtiqueta() + " · " + TextoMovimiento.cuentas(t)), 0)
                .componente(new JLabel(" "), 0)
                .campo("Monto (DUTS)", monto)
                .campo("Descripción", descripcion);
        form.setPreferredSize(new Dimension(380, form.getPreferredSize().height));
        if (JOptionPane.showConfirmDialog(this, form, "Editar movimiento", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        Tema.ejecutar(this, () -> {
            sistema.getBilletera().editar(t.getId(), Validador.montoDesdeTexto(monto.getText()),
                    descripcion.getText());
            refrescar();
        });
    }

    private void eliminarMovimiento() {
        Transaccion t = seleccionada();
        if (t == null) {
            return;
        }
        if (Tema.confirmar(this, "¿Eliminar este movimiento?\n" + t
                + "\n\nSe revertirá su efecto en el saldo de " + TextoMovimiento.participantes(t,
                sistema.getAutenticacion()) + ".")) {
            Tema.ejecutar(this, () -> {
                sistema.getBilletera().eliminar(t.getId());
                refrescar();
            });
        }
    }

    /** Exporta a Excel los movimientos que se ven en la tabla. */
    private void exportarExcel() {
        if (visibles.isEmpty()) {
            Tema.error(this, "No hay movimientos para exportar con los filtros actuales.");
            return;
        }
        Path destino = SelectorArchivoExcel.elegir(this, "movimientos-duts.xlsx");
        if (destino == null) {
            return;
        }
        AutenticacionService auth = sistema.getAutenticacion();
        List<List<Object>> filas = new ArrayList<>();
        for (Transaccion t : visibles) {
            BigDecimal monto = t instanceof Retiro ? t.getMonto().negate() : t.getMonto();
            filas.add(List.of(Formato.fechaHora(t.getFecha()), TextoMovimiento.cuentas(t),
                    TextoMovimiento.participantes(t, auth), t.getTipo().getEtiqueta(), t.getDescripcion(),
                    monto, t.getId()));
        }
        if (Tema.ejecutar(this, () -> ExportadorExcel.escribir(destino, "Movimientos DUTS",
                "Sandry Pay · Movimientos de DUTS (" + Formato.fechaLarga(LocalDate.now()) + ")",
                List.of("Fecha", "Cuenta(s)", "Estudiante(s)", "Tipo", "Descripción", "Monto (DUTS)", "Comprobante"),
                filas))) {
            Tema.exito(this, "Se exportaron " + filas.size() + " movimientos a:\n" + destino.toAbsolutePath());
        }
    }

    // ---------------- Ayudas visuales ----------------

    private static JLabel valorIndicador(Color color) {
        return Tema.etiqueta("0", Font.BOLD, 26, color);
    }

    private JPanel indicador(String titulo, JLabel valor, Color fondo) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(), fondo);
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.add(Tema.etiqueta(titulo, Font.PLAIN, 14, Tema.TEXTO_SUAVE));
        caja.add(Box.createVerticalStrut(6));
        caja.add(valor);
        tarjeta.add(caja);
        return tarjeta;
    }
}
