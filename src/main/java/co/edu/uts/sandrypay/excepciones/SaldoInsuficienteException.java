package co.edu.uts.sandrypay.excepciones;

import java.math.BigDecimal;

/** Se lanza cuando se intenta sacar más DUTS de los que hay en la cuenta. */
public class SaldoInsuficienteException extends SandryPayException {

    public SaldoInsuficienteException(BigDecimal saldo, BigDecimal monto) {
        super("Saldo insuficiente: tienes " + saldo.toPlainString()
                + " DUTS y necesitas " + monto.toPlainString() + " DUTS.");
    }
}
