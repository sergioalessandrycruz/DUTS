package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Cuenta;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.MetaAhorro;
import co.edu.uts.sandrypay.modelo.Periodo;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.servicio.BilleteraService;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.util.Validador;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import co.edu.uts.sandrypay.vista.componentes.GraficaBarras;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Inicio del estudiante: saldo actual, resumen del mes, meta de ahorro, promedios,
 * gráfica de los últimos meses y últimos movimientos.
 */
public class PanelInicioEstudiante extends PanelBase {

    private final Sistema sistema;
    private final Estudiante estudiante;

    public PanelInicioEstudiante(Sistema sistema, Estudiante estudiante) {
        this.sistema = sistema;
        this.estudiante = estudiante;
    }

    @Override
    public void refrescar() {
        BilleteraService billetera = sistema.getBilletera();
        Cuenta cuenta = billetera.cuentaDe(estudiante);
        String numero = cuenta.getNumero();

        limpiar();
        encabezado("¡Hola, " + estudiante.getNombres() + "!", Formato.fechaLarga(LocalDate.now()));

        // ---- Fila 1: saldo + resumen del mes + meta de ahorro ----
        JPanel fila1 = new JPanel(new GridLayout(1, 3, 18, 0));
        fila1.setOpaque(false);
        fila1.add(tarjetaSaldo(cuenta));
        fila1.add(tarjetaMes(billetera, numero));
        fila1.add(tarjetaMeta(cuenta.getSaldo()));
        agregar(fila1, 0, 26);

        // ---- Fila 2: promedios ----
        agregar(Tema.seccion("Tus promedios de DUTS"), 0, 4);
        agregar(Tema.subtitulo("Cuánto recibes y gastas en promedio desde tu primer movimiento"), 0, 12);
        JPanel promedios = new JPanel(new GridLayout(1, 4, 14, 0));
        promedios.setOpaque(false);
        for (Periodo p : List.of(Periodo.SEMANA, Periodo.MES, Periodo.SEMESTRE, Periodo.ANIO)) {
            promedios.add(tarjetaPromedio(p, billetera.promedioIngresos(numero, p),
                    billetera.promedioGastos(numero, p)));
        }
        agregar(promedios, 0, 26);

        // ---- Gráfica de los últimos 6 meses ----
        agregar(Tema.seccion("Ingresos y gastos de los últimos 6 meses"), 0, 12);
        agregar(tarjetaGrafica(billetera.resumenMensual(numero, 6)), 0, 26);

        // ---- Fila 3: últimos movimientos ----
        agregar(Tema.seccion("Últimos movimientos"), 0, 12);
        agregar(tablaMovimientos(billetera.movimientosDe(numero), numero), 0, 0);

        terminar();
    }

    /** Meta de ahorro: progreso según el saldo actual, con botones para definirla o quitarla. */
    private JPanel tarjetaMeta(BigDecimal saldo) {
        MetaAhorro meta = estudiante.getMetaAhorro();
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10));
        JPanel caja = columna();
        caja.add(Tema.etiqueta("Mi meta de ahorro", Font.BOLD, 15, Tema.TEXTO));
        caja.add(Box.createVerticalStrut(10));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.setBorder(new EmptyBorder(0, -8, 0, 0));
        if (meta == null) {
            caja.add(Tema.etiqueta("<html><div style='width:200px'>Ponte un objetivo y mira cuánto te falta "
                    + "para lograrlo.</div></html>", Font.PLAIN, 13, Tema.TEXTO_SUAVE));
            JButton definir = Tema.botonSecundario("Definir meta");
            definir.addActionListener(e -> definirMeta());
            botones.add(definir);
        } else {
            int porcentaje = meta.porcentaje(saldo);
            caja.add(Tema.etiqueta(meta.getNombre() + " · " + Formato.duts(meta.getObjetivo()),
                    Font.PLAIN, 13, Tema.TEXTO_SUAVE));
            caja.add(Box.createVerticalStrut(8));
            JProgressBar barra = new JProgressBar(0, 100);
            barra.setValue(porcentaje);
            barra.setForeground(meta.cumplida(saldo) ? Tema.VERDE : Tema.LIMA);
            barra.setBackground(Tema.CREMA);
            barra.setAlignmentX(LEFT_ALIGNMENT);
            barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
            caja.add(barra);
            caja.add(Box.createVerticalStrut(8));
            caja.add(Tema.etiqueta(meta.cumplida(saldo)
                    ? "¡Meta cumplida! (" + porcentaje + "%)"
                    : porcentaje + "% · te faltan " + Formato.duts(meta.faltante(saldo)),
                    Font.BOLD, 13, meta.cumplida(saldo) ? Tema.VERDE : Tema.TEXTO));
            JButton cambiar = Tema.botonEnlace("Cambiar");
            JButton quitar = Tema.botonEnlace("Quitar");
            quitar.setForeground(Tema.ROJO);
            cambiar.addActionListener(e -> definirMeta());
            quitar.addActionListener(e -> {
                if (Tema.confirmar(this, "¿Quitar tu meta de ahorro?")
                        && Tema.ejecutar(this, () -> sistema.getAutenticacion().quitarMeta(estudiante))) {
                    refrescar();
                }
            });
            botones.add(cambiar);
            botones.add(quitar);
        }
        tarjeta.add(caja, BorderLayout.CENTER);
        tarjeta.add(botones, BorderLayout.SOUTH);
        return tarjeta;
    }

    private void definirMeta() {
        JTextField nombre = Tema.campo("Ej: Curso de inglés");
        JTextField objetivo = Tema.campo("Ej: 200");
        MetaAhorro actual = estudiante.getMetaAhorro();
        if (actual != null) {
            nombre.setText(actual.getNombre());
            objetivo.setText(actual.getObjetivo().toPlainString());
        }
        Formulario form = new Formulario()
                .campo("¿Para qué estás ahorrando?", nombre)
                .campo("¿Cuántos DUTS necesitas?", objetivo);
        form.setPreferredSize(new Dimension(340, form.getPreferredSize().height));
        while (JOptionPane.showConfirmDialog(this, form, "Meta de ahorro", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (Tema.ejecutar(this, () -> sistema.getAutenticacion().definirMeta(estudiante, nombre.getText(),
                    Validador.montoDesdeTexto(objetivo.getText())))) {
                refrescar();
                return;
            }
        }
    }

    private JPanel tarjetaGrafica(List<BilleteraService.ResumenMes> resumen) {
        DateTimeFormatter formatoMes = DateTimeFormatter.ofPattern("MMM yy", Locale.forLanguageTag("es-CO"));
        List<String> meses = resumen.stream().map(r -> r.mes().format(formatoMes)).toList();
        GraficaBarras grafica = new GraficaBarras(meses,
                "Ingresos", resumen.stream().map(BilleteraService.ResumenMes::ingresos).toList(), Tema.VERDE,
                "Gastos", resumen.stream().map(BilleteraService.ResumenMes::gastos).toList(), new Color(0xD98B7E));
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(grafica);
        return tarjeta;
    }

    private JPanel tarjetaSaldo(Cuenta cuenta) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(), Tema.VERDE);
        JPanel caja = columna();
        caja.add(Tema.etiqueta("Saldo actual", Font.PLAIN, 14, new Color(0xD5E3D9)));
        caja.add(Box.createVerticalStrut(6));
        caja.add(Tema.etiqueta(Formato.numero(cuenta.getSaldo()), Font.BOLD, 40, Tema.BLANCO));
        caja.add(Tema.etiqueta("DUTS", Font.BOLD, 15, Tema.LIMA));
        caja.add(Box.createVerticalStrut(14));
        caja.add(Tema.etiqueta("Cuenta " + cuenta.getNumero() + "  ·  " + estudiante.getCodigoEstudiantil(),
                Font.PLAIN, 13, new Color(0xD5E3D9)));
        tarjeta.add(caja);
        return tarjeta;
    }

    private JPanel tarjetaMes(BilleteraService billetera, String numero) {
        BigDecimal ingresos = billetera.totalPeriodoActual(numero, Periodo.MES, true);
        BigDecimal gastos = billetera.totalPeriodoActual(numero, Periodo.MES, false);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        JPanel caja = columna();
        caja.add(Tema.etiqueta("Este mes", Font.BOLD, 15, Tema.TEXTO));
        caja.add(Box.createVerticalStrut(14));
        caja.add(lineaResumen("Recibiste", Formato.ingreso(ingresos) + " DUTS", Tema.VERDE));
        caja.add(Box.createVerticalStrut(10));
        caja.add(lineaResumen("Gastaste", Formato.gasto(gastos) + " DUTS", Tema.ROJO));
        caja.add(Box.createVerticalStrut(10));
        BigDecimal balance = ingresos.subtract(gastos);
        caja.add(lineaResumen("Balance", Formato.conSigno(balance) + " DUTS",
                balance.signum() >= 0 ? Tema.VERDE : Tema.ROJO));
        tarjeta.add(caja);
        return tarjeta;
    }

    private JPanel lineaResumen(String texto, String valor, Color color) {
        JPanel linea = new JPanel(new BorderLayout());
        linea.setOpaque(false);
        linea.setAlignmentX(LEFT_ALIGNMENT);
        linea.add(Tema.etiqueta(texto, Font.PLAIN, 14, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        linea.add(Tema.etiqueta(valor, Font.BOLD, 15, color), BorderLayout.EAST);
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        return linea;
    }

    private JPanel tarjetaPromedio(Periodo periodo, BigDecimal ingresos, BigDecimal gastos) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        JPanel caja = columna();
        caja.add(Tema.etiqueta("Por " + periodo.getEtiqueta().toLowerCase(), Font.BOLD, 14, Tema.TEXTO));
        caja.add(Box.createVerticalStrut(10));
        caja.add(Tema.etiqueta(Formato.ingreso(ingresos), Font.BOLD, 20, Tema.VERDE));
        caja.add(Tema.etiqueta("ingresos promedio", Font.PLAIN, 12, Tema.TEXTO_SUAVE));
        caja.add(Box.createVerticalStrut(8));
        caja.add(Tema.etiqueta(Formato.gasto(gastos), Font.BOLD, 20, Tema.ROJO));
        caja.add(Tema.etiqueta("gastos promedio", Font.PLAIN, 12, Tema.TEXTO_SUAVE));
        tarjeta.add(caja);
        return tarjeta;
    }

    private JScrollPane tablaMovimientos(List<Transaccion> movimientos, String numero) {
        DefaultTableModel modelo = Tabla.modelo("Fecha", "Tipo", "Descripción", "Monto (DUTS)");
        movimientos.stream().limit(6).forEach(t -> modelo.addRow(new Object[]{
            Formato.fechaHora(t.getFecha()), t.getTipo().getEtiqueta(), t.getDescripcion(),
            Formato.conSigno(t.efectoSobre(numero))}));
        JTable tabla = Tabla.crear(modelo);
        Tabla.colorearMontos(tabla, 3);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(320);
        JScrollPane scroll = Tabla.envolver(tabla);
        scroll.setPreferredSize(new Dimension(400, 36 * 7 + 4));
        return scroll;
    }

    private JPanel columna() {
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        return caja;
    }
}
