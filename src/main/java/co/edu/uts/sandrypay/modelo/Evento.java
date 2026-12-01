package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.excepciones.CupoLlenoException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.Identificable;
import co.edu.uts.sandrypay.util.GeneradorId;
import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ABSTRACCIÓN: evento de la UTS al que los estudiantes se pueden inscribir.
 * Las subclases deciden si el evento otorga DUTS y cuántos.
 */
public abstract class Evento implements Identificable {

    private final String id;
    private String nombre;
    private String descripcion;
    private String lugar;
    private CategoriaEvento categoria;
    private LocalDateTime fechaHora;
    private int cupoMaximo;
    private final List<String> inscritos;   // ids de los usuarios inscritos
    private boolean activo;

    protected Evento(String nombre, String descripcion, String lugar, CategoriaEvento categoria,
                     LocalDateTime fechaHora, int cupoMaximo) {
        this.id = GeneradorId.nuevo("EVT");
        setNombre(nombre);
        setDescripcion(descripcion);
        setLugar(lugar);
        setCategoria(categoria);
        setFechaHora(fechaHora);
        setCupoMaximo(cupoMaximo);
        this.inscritos = new ArrayList<>();
        this.activo = true;
    }

    // ---------- Métodos abstractos (POLIMORFISMO) ----------

    /** Indica si asistir al evento da DUTS. */
    public abstract boolean otorgaDUTS();

    /** Cantidad de DUTS que da el evento (cero si no da). */
    public abstract BigDecimal getRecompensa();

    /** Nombre del tipo de evento para mostrar en pantalla. */
    public abstract String getTipoNombre();

    // ---------- Inscripciones ----------

    public void inscribir(String usuarioId) {
        if (!activo) {
            throw new ValidacionException("El evento \"" + nombre + "\" no está activo.");
        }
        if (estaInscrito(usuarioId)) {
            throw new ValidacionException("Ya estás inscrito en \"" + nombre + "\".");
        }
        if (!hayCupo()) {
            throw new CupoLlenoException(nombre);
        }
        inscritos.add(usuarioId);
    }

    public void darDeBaja(String usuarioId) {
        if (!inscritos.remove(usuarioId)) {
            throw new ValidacionException("No estás inscrito en \"" + nombre + "\".");
        }
    }

    public boolean estaInscrito(String usuarioId) {
        return inscritos.contains(usuarioId);
    }

    public boolean hayCupo() {
        return inscritos.size() < cupoMaximo;
    }

    public int getCuposDisponibles() {
        return cupoMaximo - inscritos.size();
    }

    public boolean yaPaso() {
        return fechaHora.isBefore(LocalDateTime.now());
    }

    // ---------- Getters y setters ----------

    @Override
    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = Validador.texto(nombre, "Nombre del evento");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        this.descripcion = Validador.texto(descripcion, "Descripción");
    }

    public String getLugar() {
        return lugar;
    }

    public final void setLugar(String lugar) {
        this.lugar = Validador.texto(lugar, "Lugar");
    }

    public CategoriaEvento getCategoria() {
        return categoria;
    }

    public final void setCategoria(CategoriaEvento categoria) {
        if (categoria == null) {
            throw new ValidacionException("Selecciona una categoría.");
        }
        this.categoria = categoria;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public final void setFechaHora(LocalDateTime fechaHora) {
        if (fechaHora == null) {
            throw new ValidacionException("La fecha del evento es obligatoria.");
        }
        this.fechaHora = fechaHora;
    }

    public int getCupoMaximo() {
        return cupoMaximo;
    }

    public final void setCupoMaximo(int cupoMaximo) {
        if (cupoMaximo < 1) {
            throw new ValidacionException("El cupo debe ser de al menos 1 persona.");
        }
        if (inscritos != null && cupoMaximo < inscritos.size()) {
            throw new ValidacionException("El cupo no puede ser menor que los inscritos ("
                    + inscritos.size() + ").");
        }
        this.cupoMaximo = cupoMaximo;
    }

    /** Lista de solo lectura: para inscribir o dar de baja se usan los métodos. */
    public List<String> getInscritos() {
        return Collections.unmodifiableList(inscritos);
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return nombre + " (" + getTipoNombre() + ")";
    }
}
