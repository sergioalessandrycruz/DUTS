package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;

/**
 * DUTS que gana un estudiante por participar en un evento con recompensa.
 * HERENCIA EN VARIOS NIVELES: RecompensaEvento -> Deposito -> Transaccion.
 * Reutiliza aplicar() y revertir() de Deposito y solo cambia el tipo.
 */
public class RecompensaEvento extends Deposito {

    private final String eventoId;

    public RecompensaEvento(String numeroCuenta, BigDecimal monto, String eventoId, String nombreEvento) {
        super(numeroCuenta, monto, "Recompensa: " + nombreEvento);
        this.eventoId = Validador.texto(eventoId, "Evento");
    }

    @Override
    public TipoTransaccion getTipo() {
        return TipoTransaccion.RECOMPENSA_EVENTO;
    }

    public String getEventoId() {
        return eventoId;
    }
}
