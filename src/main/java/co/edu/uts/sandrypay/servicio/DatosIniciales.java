package co.edu.uts.sandrypay.servicio;

import co.edu.uts.sandrypay.modelo.Administrador;
import co.edu.uts.sandrypay.modelo.CategoriaEvento;
import co.edu.uts.sandrypay.modelo.Deposito;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.EventoGeneral;
import co.edu.uts.sandrypay.modelo.Retiro;
import co.edu.uts.sandrypay.modelo.Transferencia;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Carga datos de ejemplo la primera vez que se abre la aplicación
 * (cuando la carpeta "datos" está vacía), para poder hacer la demostración.
 *
 * Cuentas de prueba:
 *   admin@uts.edu.co  / admin123
 *   laura@uts.edu.co  / laura123
 *   andres@uts.edu.co / andres123
 *   maria@uts.edu.co  / maria123
 */
public final class DatosIniciales {

    private DatosIniciales() {
    }

    public static void cargarSiVacio(Sistema sistema) {
        if (!sistema.sinDatos()) {
            return;
        }
        AutenticacionService auth = sistema.getAutenticacion();
        BilleteraService billetera = sistema.getBilletera();
        EventoService eventos = sistema.getEventos();
        LocalDateTime hoy = LocalDateTime.now();

        // ---------- Usuarios ----------
        Administrador admin = new Administrador("Coordinación", "Bienestar", "1000000001",
                "admin@uts.edu.co", "6076917700", "admin123", "Bienestar Institucional");
        admin.setFechaRegistro(hoy.minusMonths(10));
        auth.registrarUsuario(admin);

        Estudiante laura = auth.registrarEstudiante("Laura", "Gómez Rincón", "1098765432",
                "laura@uts.edu.co", "3001234567", "laura123", "laura123", "1095001",
                "Ingeniería de Sistemas", 5, hoy.minusMonths(8));
        Estudiante andres = auth.registrarEstudiante("Andrés", "Pérez Mantilla", "1098111222",
                "andres@uts.edu.co", "3017654321", "andres123", "andres123", "1095002",
                "Tecnología en Contabilidad Financiera", 3, hoy.minusMonths(7));
        Estudiante maria = auth.registrarEstudiante("María", "Rodríguez Silva", "1097333444",
                "maria@uts.edu.co", "3029876543", "maria123", "maria123", "1095003",
                "Ingeniería Electrónica", 7, hoy.minusMonths(6));

        String cl = laura.getNumeroCuenta();
        String ca = andres.getNumeroCuenta();
        String cm = maria.getNumeroCuenta();

        // ---------- Movimientos de los últimos meses (en orden cronológico) ----------
        for (int mes = 7; mes >= 0; mes--) {
            LocalDateTime base = hoy.minusMonths(mes).withDayOfMonth(3).with(LocalTime.of(9, 0));
            if (base.isAfter(hoy)) {
                base = hoy.minusDays(1);
            }
            billetera.registrar(new Deposito(cl, monto(40 + mes * 2), "Apoyo monitoría académica"), base);
            billetera.registrar(new Retiro(cl, monto(12.5 + mes), "Almuerzo cafetería"), base.plusDays(4));
            if (mes <= 6) {
                billetera.registrar(new Deposito(ca, monto(30), "Recarga en Bienestar"), base.plusDays(1));
                billetera.registrar(new Retiro(ca, monto(9.9), "Fotocopias"), base.plusDays(6));
            }
            if (mes <= 5) {
                billetera.registrar(new Deposito(cm, monto(35), "Apoyo semillero de investigación"), base.plusDays(2));
            }
            if (mes % 2 == 0) {
                billetera.registrar(new Transferencia(cl, ca, monto(8), "Pago de apuntes"), base.plusDays(8));
            }
            if (mes % 3 == 0 && mes <= 5) {
                billetera.registrar(new Transferencia(cm, cl, monto(10), "Préstamo devuelto"), base.plusDays(10));
            }
        }
        // ---------- Eventos pasados que ya entregaron DUTS ----------
        LocalDate dia = LocalDate.now();
        EventoConDUTS hackathonPasado = new EventoConDUTS("Hackathon UTS 2026-1",
                "Primera hackathon del año: soluciones para la movilidad en Bucaramanga.",
                "Edificio B - Laboratorio 301", CategoriaEvento.TECNOLOGIA,
                dia.minusMonths(5).atTime(8, 0), 50, monto(25), "Entregar un prototipo funcional");
        EventoConDUTS jornadaPasada = new EventoConDUTS("Jornada de voluntariado: limpieza del río",
                "Limpieza de la ribera del río de Oro con la Alcaldía.", "Punto de encuentro: portería principal",
                CategoriaEvento.VOLUNTARIADO, dia.minusMonths(2).atTime(7, 0), 30, monto(15),
                "Asistir a toda la jornada");
        eventos.crear(hackathonPasado);
        eventos.crear(jornadaPasada);
        hackathonPasado.inscribir(laura.getId());      // se inscribieron cuando el evento estaba abierto
        jornadaPasada.inscribir(maria.getId());
        eventos.actualizar(hackathonPasado);
        eventos.actualizar(jornadaPasada);
        eventos.otorgarRecompensa(hackathonPasado.getId(), laura, hackathonPasado.getFechaHora().plusHours(26));
        eventos.otorgarRecompensa(jornadaPasada.getId(), maria, jornadaPasada.getFechaHora().plusHours(6));

        // ---------- Eventos próximos ----------
        EventoConDUTS hackathon = new EventoConDUTS("Hackathon UTS 2026-2",
                "24 horas para crear soluciones tecnológicas para Bucaramanga.",
                "Edificio B - Laboratorio 301", CategoriaEvento.TECNOLOGIA,
                dia.plusDays(6).atTime(8, 0), 60, monto(40), "Entregar un prototipo funcional");
        EventoConDUTS voluntariado = new EventoConDUTS("Siembra de árboles en el campus",
                "Jornada ambiental de reforestación con Bienestar.", "Zona verde norte",
                CategoriaEvento.VOLUNTARIADO, dia.plusDays(3).atTime(7, 30), 40, monto(20),
                "Asistir a la jornada completa (4 horas)");
        EventoConDUTS tutorias = new EventoConDUTS("Tutor par en matemáticas",
                "Apoya a estudiantes de primer semestre en cálculo diferencial.", "Biblioteca - Sala 2",
                CategoriaEvento.ACADEMICO, dia.plusDays(9).atTime(14, 0), 15, monto(30),
                "Dictar 3 sesiones de tutoría");
        EventoConDUTS torneo = new EventoConDUTS("Torneo relámpago de fútbol sala",
                "Arma tu equipo y representa a tu programa.", "Coliseo UTS",
                CategoriaEvento.DEPORTIVO, dia.plusDays(12).atTime(16, 0), 80, monto(10),
                "Participar en al menos un partido");
        EventoGeneral feria = new EventoGeneral("Feria de emprendimiento UTS",
                "Muestra de proyectos y emprendimientos estudiantiles.", "Plazoleta central",
                CategoriaEvento.ACADEMICO, dia.plusDays(4).atTime(10, 0), 200);
        EventoGeneral concierto = new EventoGeneral("Concierto de la banda institucional",
                "Noche cultural de fin de semestre.", "Auditorio mayor",
                CategoriaEvento.CULTURAL, dia.plusDays(15).atTime(18, 30), 300);
        EventoGeneral yoga = new EventoGeneral("Pausas activas y yoga",
                "Sesión de bienestar para reducir el estrés de parciales.", "Gimnasio",
                CategoriaEvento.BIENESTAR, dia.plusDays(2).atTime(12, 0), 25);
        EventoGeneral charla = new EventoGeneral("Charla: Inteligencia Artificial en la industria",
                "Invitados del sector tecnológico de Santander.", "Auditorio Edificio A",
                CategoriaEvento.TECNOLOGIA, dia.minusDays(10).atTime(9, 0), 120);

        for (Evento e : List.of(hackathon, voluntariado, tutorias, torneo, feria, concierto, yoga, charla)) {
            eventos.crear(e);
        }
        eventos.inscribir(hackathon.getId(), laura.getId());
        eventos.inscribir(feria.getId(), laura.getId());
        eventos.inscribir(voluntariado.getId(), maria.getId());
        eventos.inscribir(hackathon.getId(), andres.getId());
        charla.inscribir(laura.getId());   // evento ya pasado al que asistió
        eventos.actualizar(charla);

        // ---------- Meta de ahorro de ejemplo ----------
        auth.definirMeta(laura, "Curso de inglés", monto(350));
    }

    private static BigDecimal monto(double valor) {
        return BigDecimal.valueOf(valor);
    }
}
