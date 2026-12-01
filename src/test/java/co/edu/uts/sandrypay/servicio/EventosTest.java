package co.edu.uts.sandrypay.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uts.sandrypay.excepciones.CupoLlenoException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.modelo.CategoriaEvento;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.EventoGeneral;
import co.edu.uts.sandrypay.modelo.RecompensaEvento;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de la Fase 4: eventos, inscripciones y recompensas en DUTS. */
class EventosTest {

    private Path carpeta;
    private Sistema sistema;
    private EventoService eventos;
    private Estudiante ana;
    private Estudiante luis;

    @BeforeEach
    void preparar() {
        carpeta = Path.of("target", "datos-prueba", UUID.randomUUID().toString());
        sistema = new Sistema(carpeta);
        eventos = sistema.getEventos();
        ana = sistema.getAutenticacion().registrarEstudiante("Ana", "Ruiz", "123456789", "ana@uts.edu.co",
                "3001112233", "clave123", "clave123", "1090001", "Ingeniería de Sistemas", 4);
        luis = sistema.getAutenticacion().registrarEstudiante("Luis", "Mora", "987654321", "luis@uts.edu.co",
                "3001112234", "clave123", "clave123", "1090002", "Contaduría Pública", 2);
    }

    private EventoConDUTS eventoConDuts(int cupo) {
        EventoConDUTS e = new EventoConDUTS("Voluntariado", "Siembra de árboles", "Campus",
                CategoriaEvento.VOLUNTARIADO, LocalDateTime.now().plusDays(3), cupo,
                new BigDecimal("15"), "Asistir 4 horas");
        eventos.crear(e);
        return e;
    }

    @Test
    void crudDeEventosPersiste() {
        EventoGeneral charla = new EventoGeneral("Charla", "IA en la industria", "Auditorio",
                CategoriaEvento.TECNOLOGIA, LocalDateTime.now().plusDays(5), 100);
        eventos.crear(charla);
        charla.setNombre("Charla de IA");
        charla.setCupoMaximo(150);
        eventos.actualizar(charla);

        Evento leido = new Sistema(carpeta).getEventos().obtener(charla.getId());
        assertEquals("Charla de IA", leido.getNombre());
        assertEquals(150, leido.getCupoMaximo());

        eventos.eliminar(charla.getId());
        assertThrows(ValidacionException.class, () -> new Sistema(carpeta).getEventos().obtener(charla.getId()));
    }

    @Test
    void inscripcionYBajaPersisten() {
        EventoConDUTS e = eventoConDuts(10);
        eventos.inscribir(e.getId(), ana.getId());
        assertTrue(new Sistema(carpeta).getEventos().obtener(e.getId()).estaInscrito(ana.getId()));
        assertEquals(1, eventos.deUsuario(ana.getId()).size());

        eventos.darDeBaja(e.getId(), ana.getId());
        assertFalse(new Sistema(carpeta).getEventos().obtener(e.getId()).estaInscrito(ana.getId()));
    }

    @Test
    void respetaCupos() {
        EventoConDUTS e = eventoConDuts(1);
        eventos.inscribir(e.getId(), ana.getId());
        assertThrows(CupoLlenoException.class, () -> eventos.inscribir(e.getId(), luis.getId()));
    }

    @Test
    void noSePuedeInscribirEnEventoPasado() {
        EventoGeneral pasado = new EventoGeneral("Pasado", "Ya fue", "Aula", CategoriaEvento.CULTURAL,
                LocalDateTime.now().minusDays(1), 10);
        eventos.crear(pasado);
        assertThrows(ValidacionException.class, () -> eventos.inscribir(pasado.getId(), ana.getId()));
        assertFalse(eventos.proximos().contains(pasado));
    }

    @Test
    void recompensaLlegaALaBilletera() {
        EventoConDUTS e = eventoConDuts(10);
        eventos.inscribir(e.getId(), ana.getId());
        RecompensaEvento r = eventos.otorgarRecompensa(e.getId(), ana);

        assertEquals(0, new BigDecimal("35.00").compareTo(sistema.getBilletera().cuentaDe(ana).getSaldo()));
        assertEquals(e.getId(), r.getEventoId());
        // no se puede dar dos veces ni darse de baja después
        assertThrows(ValidacionException.class, () -> eventos.otorgarRecompensa(e.getId(), ana));
        assertThrows(ValidacionException.class, () -> eventos.darDeBaja(e.getId(), ana.getId()));
        // persiste
        EventoConDUTS leido = (EventoConDUTS) new Sistema(carpeta).getEventos().obtener(e.getId());
        assertTrue(leido.fueRecompensado(ana.getId()));
    }

    @Test
    void soloInscritosYSoloEventosConDuts() {
        EventoConDUTS conDuts = eventoConDuts(10);
        assertThrows(ValidacionException.class, () -> eventos.otorgarRecompensa(conDuts.getId(), luis));

        EventoGeneral general = new EventoGeneral("Feria", "Muestra", "Plazoleta", CategoriaEvento.ACADEMICO,
                LocalDateTime.now().plusDays(2), 50);
        eventos.crear(general);
        eventos.inscribir(general.getId(), luis.getId());
        assertThrows(ValidacionException.class, () -> eventos.otorgarRecompensa(general.getId(), luis));
        assertFalse(eventos.conDUTS().contains(general));
        assertTrue(eventos.conDUTS().contains(conDuts));
    }
}
