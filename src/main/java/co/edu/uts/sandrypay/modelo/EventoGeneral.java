package co.edu.uts.sandrypay.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Evento UTS normal: se puede asistir, pero no da DUTS. */
public class EventoGeneral extends Evento {

    public EventoGeneral(String nombre, String descripcion, String lugar, CategoriaEvento categoria,
                         LocalDateTime fechaHora, int cupoMaximo) {
        super(nombre, descripcion, lugar, categoria, fechaHora, cupoMaximo);
    }

    @Override
    public boolean otorgaDUTS() {
        return false;
    }

    @Override
    public BigDecimal getRecompensa() {
        return BigDecimal.ZERO;
    }

    @Override
    public String getTipoNombre() {
        return "Evento general";
    }
}
