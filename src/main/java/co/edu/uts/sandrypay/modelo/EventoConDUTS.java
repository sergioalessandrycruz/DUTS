package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Evento que da DUTS a quien participa.
 * Responde a "¿Dónde puedo obtener DUTS?".
 */
public class EventoConDUTS extends Evento {

    private BigDecimal recompensa;
    private String requisito;   // qué debe hacer el estudiante para ganar los DUTS
    private List<String> recompensados = new ArrayList<>();   // ids de quienes ya recibieron los DUTS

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

    /** Un estudiante que ya recibió la recompensa no puede darse de baja. */
    @Override
    public void darDeBaja(String usuarioId) {
        if (fueRecompensado(usuarioId)) {
            throw new ValidacionException("Ya recibiste la recompensa de \"" + getNombre()
                    + "\", no puedes darte de baja.");
        }
        super.darDeBaja(usuarioId);
    }

    // ---------------- Recompensas ----------------

    public boolean fueRecompensado(String usuarioId) {
        return recompensados != null && recompensados.contains(usuarioId);
    }

    public void marcarRecompensado(String usuarioId) {
        if (!estaInscrito(usuarioId)) {
            throw new ValidacionException("Solo se puede dar la recompensa a estudiantes inscritos.");
        }
        if (fueRecompensado(usuarioId)) {
            throw new ValidacionException("Este estudiante ya recibió la recompensa del evento.");
        }
        if (recompensados == null) {
            recompensados = new ArrayList<>();
        }
        recompensados.add(usuarioId);
    }

    public List<String> getRecompensados() {
        return recompensados == null ? List.of() : Collections.unmodifiableList(recompensados);
    }

    // ---------------- Getters y setters ----------------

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
