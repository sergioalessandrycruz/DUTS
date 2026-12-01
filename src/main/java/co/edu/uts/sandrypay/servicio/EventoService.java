package co.edu.uts.sandrypay.servicio;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.Repositorio;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.RecompensaEvento;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Gestión de eventos UTS: consultas, inscripciones, CRUD y entrega de recompensas en DUTS.
 */
public class EventoService {

    private final Repositorio<Evento> eventos;
    private final BilleteraService billetera;

    public EventoService(Repositorio<Evento> eventos, BilleteraService billetera) {
        this.eventos = eventos;
        this.billetera = billetera;
    }

    // ---------------- Consultas ----------------

    /** Todos los eventos ordenados por fecha. */
    public List<Evento> listar() {
        return eventos.listar().stream()
                .sorted(Comparator.comparing(Evento::getFechaHora))
                .toList();
    }

    /** Eventos activos que todavía no han pasado. */
    public List<Evento> proximos() {
        return listar().stream().filter(e -> e.isActivo() && !e.yaPaso()).toList();
    }

    /** "¿Dónde puedo obtener DUTS?": eventos próximos que dan recompensa. */
    public List<Evento> conDUTS() {
        return proximos().stream().filter(Evento::otorgaDUTS).toList();
    }

    /** Eventos en los que está inscrito un usuario. */
    public List<Evento> deUsuario(String usuarioId) {
        return listar().stream().filter(e -> e.estaInscrito(usuarioId)).toList();
    }

    public Evento obtener(String eventoId) {
        return eventos.buscarPorId(eventoId)
                .orElseThrow(() -> new ValidacionException("El evento no existe."));
    }

    // ---------------- Inscripciones ----------------

    public void inscribir(String eventoId, String usuarioId) {
        Evento evento = obtener(eventoId);
        if (evento.yaPaso()) {
            throw new ValidacionException("El evento \"" + evento.getNombre() + "\" ya ocurrió.");
        }
        evento.inscribir(usuarioId);
        eventos.actualizar(evento);
    }

    public void darDeBaja(String eventoId, String usuarioId) {
        Evento evento = obtener(eventoId);
        evento.darDeBaja(usuarioId);   // POLIMORFISMO: EventoConDUTS añade su propia regla
        eventos.actualizar(evento);
    }

    // ---------------- Recompensas ----------------

    /** El administrador confirma la participación y el estudiante recibe los DUTS del evento. */
    public RecompensaEvento otorgarRecompensa(String eventoId, Estudiante estudiante) {
        return otorgarRecompensa(eventoId, estudiante, LocalDateTime.now());
    }

    RecompensaEvento otorgarRecompensa(String eventoId, Estudiante estudiante, LocalDateTime fecha) {
        Evento evento = obtener(eventoId);
        if (!(evento instanceof EventoConDUTS conDuts)) {
            throw new ValidacionException("El evento \"" + evento.getNombre() + "\" no da DUTS.");
        }
        conDuts.marcarRecompensado(estudiante.getId());   // valida inscripción y que no se repita
        RecompensaEvento recompensa = new RecompensaEvento(estudiante.getNumeroCuenta(),
                conDuts.getRecompensa(), evento.getId(), evento.getNombre());
        billetera.registrar(recompensa, fecha);
        eventos.actualizar(evento);
        return recompensa;
    }

    // ---------------- CRUD (administrador) ----------------

    public void crear(Evento evento) {
        eventos.guardar(evento);
    }

    public void actualizar(Evento evento) {
        eventos.actualizar(evento);
    }

    public void eliminar(String eventoId) {
        if (!eventos.eliminar(eventoId)) {
            throw new ValidacionException("El evento no existe.");
        }
    }
}
