package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.interfaces.Identificable;
import co.edu.uts.sandrypay.interfaces.ProveedorCuentas;
import co.edu.uts.sandrypay.util.GeneradorId;
import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ABSTRACCIÓN: movimiento de DUTS. Cada tipo concreto (Deposito, Retiro,
 * Transferencia, RecompensaEvento) decide cómo se aplica y cómo afecta a una cuenta.
 *
 * POLIMORFISMO: el sistema guarda una lista de Transaccion y llama a
 * aplicar() o efectoSobre() sin saber de qué tipo es cada una.
 */
public abstract class Transaccion implements Identificable {

    private final String id;
    private final String numeroCuenta;
    private BigDecimal monto;
    private String descripcion;
    private LocalDateTime fecha;

    protected Transaccion(String numeroCuenta, BigDecimal monto, String descripcion) {
        this.id = GeneradorId.nuevo("TRX");
        this.numeroCuenta = Validador.texto(numeroCuenta, "Cuenta");
        setMonto(monto);
        setDescripcion(descripcion);
        this.fecha = LocalDateTime.now();
    }

    /** Tipo de la transacción (para mostrar y filtrar). */
    public abstract TipoTransaccion getTipo();

    /** Ejecuta el movimiento sobre las cuentas involucradas. */
    public abstract void aplicar(ProveedorCuentas cuentas);

    /** Revierte el movimiento (se usa al eliminar una transacción en el CRUD). */
    public abstract void revertir(ProveedorCuentas cuentas);

    /**
     * Cuánto cambia el saldo de la cuenta indicada por esta transacción:
     * positivo si entran DUTS, negativo si salen, cero si no la afecta.
     */
    public abstract BigDecimal efectoSobre(String numeroCuenta);

    /** Indica si la transacción involucra a la cuenta dada. */
    public boolean involucra(String numero) {
        return numeroCuenta.equals(numero);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public final void setMonto(BigDecimal monto) {
        this.monto = Validador.montoPositivo(monto);
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null || descripcion.isBlank()
                ? getTipo().getEtiqueta()
                : descripcion.trim();
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    /** Permite registrar movimientos con fecha pasada (datos de ejemplo y CRUD). */
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha == null ? LocalDateTime.now() : fecha;
    }

    @Override
    public String toString() {
        return getTipo().getEtiqueta() + " de " + monto.toPlainString() + " DUTS · " + descripcion;
    }
}
