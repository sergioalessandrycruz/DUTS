package co.edu.uts.sandrypay.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uts.sandrypay.excepciones.SaldoInsuficienteException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.modelo.Administrador;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.Periodo;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.modelo.Usuario;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de persistencia JSON y de los servicios. */
class ServiciosTest {

    private Path carpeta;
    private Sistema sistema;

    @BeforeEach
    void preparar() {
        // Carpeta nueva por prueba dentro de target/ (se borra con "Clean")
        carpeta = Path.of("target", "datos-prueba", UUID.randomUUID().toString());
        sistema = new Sistema(carpeta);
    }

    private Estudiante registrar(String nombre, String doc, String codigo) {
        return sistema.getAutenticacion().registrarEstudiante(nombre, "Prueba", doc,
                nombre.toLowerCase() + "@uts.edu.co", "3001112233", "clave123", "clave123",
                codigo, "Ingeniería de Sistemas", 4);
    }

    @Test
    void registroDaCuentaYBono() {
        Estudiante e = registrar("Ana", "123456789", "1090001");
        assertTrue(e.getNumeroCuenta().startsWith("SP-"));
        assertEquals(0, BilleteraService.BONO_BIENVENIDA
                .compareTo(sistema.getBilletera().cuentaDe(e).getSaldo()));
    }

    @Test
    void noSePermitenCorreosNiDocumentosRepetidos() {
        registrar("Ana", "123456789", "1090001");
        assertThrows(ValidacionException.class, () -> registrar("Ana", "999999999", "1090002"));
        assertThrows(ValidacionException.class, () -> sistema.getAutenticacion().registrarEstudiante(
                "Otra", "Persona", "123456789", "otra@uts.edu.co", "3001112233", "clave123",
                "clave123", "1090003", "Sistemas", 1));
    }

    @Test
    void contrasenasDebenCoincidirEnRegistro() {
        assertThrows(ValidacionException.class, () -> sistema.getAutenticacion().registrarEstudiante(
                "Ana", "Ruiz", "123456789", "ana@uts.edu.co", "3001112233", "clave123", "otra123",
                "1090001", "Sistemas", 1));
    }

    @Test
    void login() {
        registrar("Ana", "123456789", "1090001");
        Usuario u = sistema.getAutenticacion().iniciarSesion("ANA@uts.edu.co ", "clave123");
        assertEquals("Ana", u.getNombres());
        assertThrows(ValidacionException.class,
                () -> sistema.getAutenticacion().iniciarSesion("ana@uts.edu.co", "mala"));
    }

    @Test
    void losDatosSobrevivenAlReiniciar() {
        Estudiante ana = registrar("Ana", "123456789", "1090001");
        Estudiante luis = registrar("Luis", "987654321", "1090002");
        sistema.getBilletera().registrar(new Transferencia(ana.getNumeroCuenta(), luis.getNumeroCuenta(),
                new BigDecimal("5"), "Prueba"));

        // "Reiniciar" la aplicación: un Sistema nuevo leyendo los mismos archivos
        Sistema otro = new Sistema(carpeta);
        Usuario anaLeida = otro.getAutenticacion().iniciarSesion("ana@uts.edu.co", "clave123");
        assertInstanceOf(Estudiante.class, anaLeida);   // el tipo real se conserva (polimorfismo en JSON)
        assertEquals(0, new BigDecimal("15.00").compareTo(
                otro.getBilletera().cuentaDe((Estudiante) anaLeida).getSaldo()));
        Transaccion ultima = otro.getBilletera().movimientosDe(luis.getNumeroCuenta()).get(0);
        assertInstanceOf(Transferencia.class, ultima);
    }

    @Test
    void transferenciaSinSaldoNoCambiaNada() {
        Estudiante ana = registrar("Ana", "123456789", "1090001");
        Estudiante luis = registrar("Luis", "987654321", "1090002");
        assertThrows(SaldoInsuficienteException.class, () -> sistema.getBilletera().registrar(
                new Transferencia(ana.getNumeroCuenta(), luis.getNumeroCuenta(), new BigDecimal("500"), "")));
        assertEquals(1, sistema.getBilletera().movimientosDe(ana.getNumeroCuenta()).size());
    }

    @Test
    void eliminarTransaccionRevierteSaldo() {
        Estudiante ana = registrar("Ana", "123456789", "1090001");
        Estudiante luis = registrar("Luis", "987654321", "1090002");
        Transferencia t = new Transferencia(ana.getNumeroCuenta(), luis.getNumeroCuenta(),
                new BigDecimal("7"), "");
        sistema.getBilletera().registrar(t);
        sistema.getBilletera().eliminar(t.getId());
        assertEquals(0, new BigDecimal("20.00").compareTo(sistema.getBilletera().cuentaDe(ana).getSaldo()));
        assertEquals(0, new BigDecimal("20.00").compareTo(sistema.getBilletera().cuentaDe(luis).getSaldo()));
    }

    @Test
    void promedioConUnSoloPeriodo() {
        Estudiante ana = registrar("Ana", "123456789", "1090001");
        // Solo el bono de hoy: el promedio del periodo actual es el bono completo
        assertEquals(0, new BigDecimal("20.00").compareTo(
                sistema.getBilletera().promedioIngresos(ana.getNumeroCuenta(), Periodo.SEMANA)));
        assertEquals(0, BigDecimal.ZERO.compareTo(
                sistema.getBilletera().promedioGastos(ana.getNumeroCuenta(), Periodo.MES)));
    }

    @Test
    void cambioDeContrasenaYPerfil() {
        Estudiante ana = registrar("Ana", "123456789", "1090001");
        AutenticacionService auth = sistema.getAutenticacion();
        assertThrows(ValidacionException.class, () -> auth.cambiarContrasena(ana, "mala", "nueva123", "nueva123"));
        auth.cambiarContrasena(ana, "clave123", "nueva123", "nueva123");

        // Un estudiante no puede cambiar su nombre, programa ni semestre...
        assertThrows(ValidacionException.class, () -> auth.actualizarPerfil(ana, "Otro Nombre", "Prueba",
                "3009998877", "Ingeniería de Sistemas", 4));
        assertThrows(ValidacionException.class, () -> auth.actualizarPerfil(ana, "Ana", "Prueba",
                "3009998877", "Ingeniería de Sistemas", 9));
        // ...pero sí su teléfono
        auth.actualizarPerfil(ana, "Ana", "Prueba", "3009998877", "Ingeniería de Sistemas", 4);

        Sistema otro = new Sistema(carpeta);
        Estudiante leida = (Estudiante) otro.getAutenticacion().iniciarSesion("ana@uts.edu.co", "nueva123");
        assertEquals("Ana", leida.getNombres());
        assertEquals(4, leida.getSemestre());
        assertEquals("3009998877", leida.getTelefono());
    }

    @Test
    void administradorSiPuedeEditarSuNombre() {
        Administrador admin = new Administrador("Juan", "Díaz", "987654321", "juan@uts.edu.co",
                "3000000001", "secreta2", "Coordinador");
        sistema.getAutenticacion().registrarUsuario(admin);
        sistema.getAutenticacion().actualizarPerfil(admin, "Juan Carlos", "Díaz", "3000000002", null, null);
        assertEquals("Juan Carlos", admin.getNombres());
    }

    @Test
    void datosInicialesYEventos() {
        DatosIniciales.cargarSiVacio(sistema);
        assertFalse(sistema.sinDatos());
        assertTrue(sistema.getEventos().conDUTS().stream().allMatch(Evento::otorgaDUTS));
        assertTrue(sistema.getEventos().conDUTS().stream().anyMatch(e -> e instanceof EventoConDUTS));

        Usuario laura = sistema.getAutenticacion().iniciarSesion("laura@uts.edu.co", "laura123");
        Evento yoga = sistema.getEventos().proximos().stream()
                .filter(e -> e.getNombre().contains("yoga")).findFirst().orElseThrow();
        sistema.getEventos().inscribir(yoga.getId(), laura.getId());
        assertTrue(new Sistema(carpeta).getEventos().obtener(yoga.getId()).estaInscrito(laura.getId()));
        sistema.getEventos().darDeBaja(yoga.getId(), laura.getId());
        assertFalse(sistema.getEventos().obtener(yoga.getId()).estaInscrito(laura.getId()));

        // cargar de nuevo no duplica datos
        int usuarios = sistema.getUsuarios().listar().size();
        DatosIniciales.cargarSiVacio(sistema);
        assertEquals(usuarios, sistema.getUsuarios().listar().size());
    }
}
