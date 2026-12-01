package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Evento que da DUTS a quien participa.
 * Responde a "¿Dónde puedo obtener DUTS?".
 */
public class EventoConDUTS extends Evento {

    private BigDecimal recompensa;
    private String requisito;   // qué debe hacer el estudiante para ganar los DUTS

    public EventoConDUTS(String nombre, String descripcion, String lugar, CategoriaEvento categoria,
                         LocalDateTime fechaHora, int cupoMaximo,
                         BigDecimal recompensa, String requisito) {
        super(nombre, descripcion, lugar, categoria, fechaHora, cupoMaximo);
        setRecompensa(recompensa);
        setRequisito(requisito);
    }

    @Override
    public boolean otorgaDUTS() {
        return true;
    }

    @Override
    public BigDecimal getRecompensa() {
        return recompensa;
    }

    @Override
    public String getTipoNombre() {
        return "Evento con DUTS";
    }

    public final void setRecompensa(BigDecimal recompensa) {
        this.recompensa = Validador.montoPositivo(recompensa);
    }

    public String getRequisito() {
        return requisito;
    }

    public final void setRequisito(String requisito) {
        this.requisito = Validador.texto(requisito, "Requisito");
    }
}
