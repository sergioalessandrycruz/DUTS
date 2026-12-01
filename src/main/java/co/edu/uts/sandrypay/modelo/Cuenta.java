package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.excepciones.SaldoInsuficienteException;
import co.edu.uts.sandrypay.interfaces.Identificable;
import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Cuenta de Dinero Digital UTS (DUTS) de un estudiante.
 * ENCAPSULAMIENTO: el saldo solo cambia con depositar() y retirar(),
 * que validan los montos; no existe setSaldo().
 */
public class Cuenta implements Identificable {

    private final String numero;
    private final String usuarioId;
    private BigDecimal saldo;
    private final LocalDateTime fechaApertura;

    public Cuenta(String numero, String usuarioId) {
        this.numero = Validador.texto(numero, "Número de cuenta");
        this.usuarioId = Validador.texto(usuarioId, "Usuario");
        this.saldo = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.fechaApertura = LocalDateTime.now();
    }

    /** Suma DUTS a la cuenta. */
    public void depositar(BigDecimal monto) {
        BigDecimal valido = Validador.montoPositivo(monto);
        saldo = saldo.add(valido);
    }

    /** Resta DUTS a la cuenta; falla si no hay saldo suficiente. */
    public void retirar(BigDecimal monto) {
        BigDecimal valido = Validador.montoPositivo(monto);
        if (saldo.compareTo(valido) < 0) {
            throw new SaldoInsuficienteException(saldo, valido);
        }
        saldo = saldo.subtract(valido);
    }

    public boolean tieneSaldo(BigDecimal monto) {
        return saldo.compareTo(monto) >= 0;
    }

    @Override
    public String getId() {
        return numero;
    }

    public String getNumero() {
        return numero;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }

    @Override
    public String toString() {
        return numero + " · " + saldo.toPlainString() + " DUTS";
    }
}
