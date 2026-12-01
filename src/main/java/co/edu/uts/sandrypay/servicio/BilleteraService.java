package co.edu.uts.sandrypay.servicio;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.ProveedorCuentas;
import co.edu.uts.sandrypay.interfaces.Reportable;
import co.edu.uts.sandrypay.interfaces.Repositorio;
import co.edu.uts.sandrypay.modelo.Cuenta;
import co.edu.uts.sandrypay.modelo.Deposito;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Periodo;
import co.edu.uts.sandrypay.modelo.RecompensaEvento;
import co.edu.uts.sandrypay.modelo.Retiro;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Lógica de la billetera DUTS: cuentas, movimientos y promedios.
 * Implementa ProveedorCuentas (para que las transacciones encuentren sus cuentas)
 * y Reportable (promedios por semana, mes, semestre y año).
 */
public class BilleteraService implements ProveedorCuentas, Reportable {

    /** DUTS que recibe cada estudiante al registrarse. */
    public static final BigDecimal BONO_BIENVENIDA = new BigDecimal("20.00");

    private final Repositorio<Cuenta> cuentas;
    private final Repositorio<Transaccion> transacciones;

    public BilleteraService(Repositorio<Cuenta> cuentas, Repositorio<Transaccion> transacciones) {
        this.cuentas = cuentas;
        this.transacciones = transacciones;
    }

    // ---------------- Cuentas ----------------

    @Override
    public Cuenta obtenerCuenta(String numeroCuenta) {
        return cuentas.buscarPorId(numeroCuenta)
                .orElseThrow(() -> new ValidacionException("La cuenta " + numeroCuenta + " no existe."));
    }

    public Cuenta cuentaDe(Estudiante estudiante) {
        if (estudiante.getNumeroCuenta() == null) {
            throw new ValidacionException(estudiante.getNombreCompleto() + " no tiene cuenta.");
        }
        return obtenerCuenta(estudiante.getNumeroCuenta());
    }

    /** Abre una cuenta nueva para el estudiante y le da el bono de bienvenida. */
    Cuenta abrirCuenta(Estudiante estudiante, LocalDateTime fecha) {
        Cuenta cuenta = new Cuenta(siguienteNumeroCuenta(), estudiante.getId());
        cuentas.guardar(cuenta);
        estudiante.setNumeroCuenta(cuenta.getNumero());
        registrar(new Deposito(cuenta.getNumero(), BONO_BIENVENIDA, "Bono de bienvenida"), fecha);
        return cuenta;
    }

    private String siguienteNumeroCuenta() {
        int siguiente = 1001 + cuentas.listar().size();
        String numero;
        do {
            numero = "SP-" + siguiente++;
        } while (cuentas.existe(numero));
        return numero;
    }

    /** Total de DUTS que hay en todas las cuentas (lo ve el administrador). */
    public BigDecimal totalEnCirculacion() {
        return cuentas.listar().stream()
                .map(Cuenta::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ---------------- Movimientos ----------------

    /** Aplica una transacción a las cuentas y la guarda. */
    public void registrar(Transaccion transaccion) {
        registrar(transaccion, LocalDateTime.now());
    }

    /** Igual que registrar(), pero con una fecha concreta (datos de ejemplo o registros atrasados). */
    public void registrar(Transaccion transaccion, LocalDateTime fecha) {
        transaccion.setFecha(fecha);
        transaccion.aplicar(this);        // POLIMORFISMO: cada tipo se aplica a su manera
        guardarCuentasDe(transaccion);
        transacciones.guardar(transaccion);
    }

    private void guardarCuentasDe(Transaccion t) {
        cuentas.actualizar(obtenerCuenta(t.getNumeroCuenta()));
        if (t instanceof Transferencia transferencia) {
            cuentas.actualizar(obtenerCuenta(transferencia.getNumeroCuentaDestino()));
        }
    }

    /** Movimientos de una cuenta, del más reciente al más antiguo. */
    public List<Transaccion> movimientosDe(String numeroCuenta) {
        return masRecientesPrimero(transacciones.buscar(t -> t.involucra(numeroCuenta)));
    }

    public List<Transaccion> todasLasTransacciones() {
        return masRecientesPrimero(transacciones.listar());
    }

    /**
     * Ordena del más reciente al más antiguo. MANTENIMIENTO (corrección de error): si dos
     * movimientos tienen exactamente la misma fecha y hora, va primero el último que se registró
     * (antes el orden de los empates podía variar).
     */
    private static List<Transaccion> masRecientesPrimero(List<Transaccion> lista) {
        List<Transaccion> ordenada = new ArrayList<>(lista);   // viene en orden de registro
        Collections.reverse(ordenada);                          // último registrado primero
        ordenada.sort(Comparator.comparing(Transaccion::getFecha).reversed());   // sort estable
        return List.copyOf(ordenada);
    }

    /** Elimina una transacción y deshace su efecto en las cuentas. */
    public void eliminar(String transaccionId) {
        Transaccion t = obtenerTransaccion(transaccionId);
        t.revertir(this);
        guardarCuentasDe(t);
        transacciones.eliminar(transaccionId);
    }

    /** Cambia solo la descripción (nota) de una transacción. */
    public void actualizarDescripcion(String transaccionId, String descripcion) {
        Transaccion t = obtenerTransaccion(transaccionId);
        t.setDescripcion(descripcion);
        transacciones.actualizar(t);
    }

    /**
     * U del CRUD de DUTS: cambia el monto y la descripción de una transacción.
     * Primero deshace el movimiento anterior y luego aplica el nuevo; si el nuevo
     * monto no se puede aplicar (por ejemplo, saldo insuficiente) deja todo como estaba.
     */
    public void editar(String transaccionId, BigDecimal nuevoMonto, String descripcion) {
        Transaccion t = obtenerTransaccion(transaccionId);
        BigDecimal anterior = t.getMonto();
        t.revertir(this);
        try {
            t.setMonto(nuevoMonto);
            t.aplicar(this);
        } catch (SandryPayException e) {
            t.setMonto(anterior);
            t.aplicar(this);
            throw e;
        }
        t.setDescripcion(descripcion);
        guardarCuentasDe(t);
        transacciones.actualizar(t);
    }

    public Transaccion obtenerTransaccion(String transaccionId) {
        return transacciones.buscarPorId(transaccionId)
                .orElseThrow(() -> new ValidacionException("La transacción no existe."));
    }

    /** Envía DUTS de un estudiante a otro. */
    public Transferencia transferir(Estudiante origen, Estudiante destino, BigDecimal monto, String descripcion) {
        if (destino == null) {
            throw new ValidacionException("Selecciona a quién le quieres enviar DUTS.");
        }
        if (origen.getId().equals(destino.getId())) {
            throw new ValidacionException("No puedes enviarte DUTS a ti mismo.");
        }
        Transferencia transferencia = new Transferencia(origen.getNumeroCuenta(), destino.getNumeroCuenta(),
                monto, descripcion);
        registrar(transferencia);
        return transferencia;
    }

    /** El estudiante registra un pago hecho con DUTS (cafetería, fotocopias...). */
    public Retiro registrarPago(Estudiante estudiante, BigDecimal monto, String descripcion) {
        Retiro pago = new Retiro(estudiante.getNumeroCuenta(), monto, descripcion);
        registrar(pago);
        return pago;
    }

    // ---------------- Reportable: promedios ----------------

    @Override
    public BigDecimal promedioIngresos(String numeroCuenta, Periodo periodo) {
        return promedio(numeroCuenta, periodo, efecto -> efecto.signum() > 0);
    }

    @Override
    public BigDecimal promedioGastos(String numeroCuenta, Periodo periodo) {
        return promedio(numeroCuenta, periodo, efecto -> efecto.signum() < 0);
    }

    /**
     * Suma los movimientos que cumplen el filtro y divide entre la cantidad de periodos
     * transcurridos desde el primer movimiento hasta hoy.
     */
    private BigDecimal promedio(String numeroCuenta, Periodo periodo, Predicate<BigDecimal> filtro) {
        List<Transaccion> movimientos = movimientosDe(numeroCuenta);
        if (movimientos.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = movimientos.stream()
                .map(t -> t.efectoSobre(numeroCuenta))
                .filter(filtro)
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDate desde = movimientos.get(movimientos.size() - 1).getFecha().toLocalDate();
        long periodos = periodo.contarPeriodos(desde, LocalDate.now());
        return total.divide(BigDecimal.valueOf(periodos), 2, RoundingMode.HALF_UP);
    }

    /** Ingresos y gastos de un mes (para la gráfica). */
    public record ResumenMes(YearMonth mes, BigDecimal ingresos, BigDecimal gastos) {
    }

    /** Ingresos y gastos de los últimos N meses, del más antiguo al actual. */
    public List<ResumenMes> resumenMensual(String numeroCuenta, int meses) {
        List<Transaccion> movimientos = movimientosDe(numeroCuenta);
        YearMonth actual = YearMonth.now();
        List<ResumenMes> resumen = new ArrayList<>();
        for (int i = meses - 1; i >= 0; i--) {
            YearMonth mes = actual.minusMonths(i);
            BigDecimal ingresos = BigDecimal.ZERO;
            BigDecimal gastos = BigDecimal.ZERO;
            for (Transaccion t : movimientos) {
                if (YearMonth.from(t.getFecha()).equals(mes)) {
                    BigDecimal efecto = t.efectoSobre(numeroCuenta);
                    if (efecto.signum() > 0) {
                        ingresos = ingresos.add(efecto);
                    } else {
                        gastos = gastos.add(efecto.abs());
                    }
                }
            }
            resumen.add(new ResumenMes(mes, ingresos, gastos));
        }
        return resumen;
    }

    /** Total de DUTS que una cuenta ha ganado participando en eventos. */
    public BigDecimal totalRecompensas(String numeroCuenta) {
        return transacciones.buscar(t -> t instanceof RecompensaEvento && t.involucra(numeroCuenta)).stream()
                .map(Transaccion::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Ingresos (positivo) o gastos (negativo) de la cuenta en el periodo actual. */
    public BigDecimal totalPeriodoActual(String numeroCuenta, Periodo periodo, boolean ingresos) {
        LocalDate inicio = periodo.inicioDe(LocalDate.now());
        return movimientosDe(numeroCuenta).stream()
                .filter(t -> !t.getFecha().toLocalDate().isBefore(inicio))
                .map(t -> t.efectoSobre(numeroCuenta))
                .filter(e -> ingresos ? e.signum() > 0 : e.signum() < 0)
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
