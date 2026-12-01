package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.Cuenta;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Periodo;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.servicio.BilleteraService;
import co.edu.uts.sandrypay.servicio.Sistema;
import co.edu.uts.sandrypay.util.Formato;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Tabla;
import co.edu.uts.sandrypay.vista.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Inicio del estudiante: saldo actual, resumen del mes, promedios y últimos movimientos. */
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

        // ---- Fila 1: saldo + resumen del mes ----
        JPanel fila1 = new JPanel(new GridLayout(1, 2, 18, 0));
        fila1.setOpaque(false);
        fila1.add(tarjetaSaldo(cuenta));
        fila1.add(tarjetaMes(billetera, numero));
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

        // ---- Fila 3: últimos movimientos ----
        agregar(Tema.seccion("Últimos movimientos"), 0, 12);
        agregar(tablaMovimientos(billetera.movimientosDe(numero), numero), 0, 0);

        terminar();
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
