package co.edu.uts.sandrypay.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uts.sandrypay.excepciones.CupoLlenoException;
import co.edu.uts.sandrypay.excepciones.SaldoInsuficienteException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.ProveedorCuentas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelosTest {

    private Map<String, Cuenta> cuentas;
    private ProveedorCuentas proveedor;

    @BeforeEach
    void preparar() {
        cuentas = new HashMap<>();
        cuentas.put("A", new Cuenta("A", "USR-1"));
        cuentas.put("B", new Cuenta("B", "USR-2"));
        proveedor = cuentas::get;
    }

    private static BigDecimal d(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void contrasenaSeGuardaConHash() {
        Estudiante e = new Estudiante("Ana", "Ruiz", "123456789", "ana@uts.edu.co",
                "3000000000", "secreta1", "1095999", "Sistemas", 2);
        assertTrue(e.verificarContrasena("secreta1"));
        assertFalse(e.verificarContrasena("otra"));
        e.cambiarContrasena("nueva99");
        assertTrue(e.verificarContrasena("nueva99"));
        assertFalse(e.verificarContrasena("secreta1"));
    }

    @Test
    void polimorfismoDeUsuarios() {
        Usuario est = new Estudiante("Ana", "Ruiz", "123456789", "ana@uts.edu.co",
                "3000000000", "secreta1", "1095999", "Sistemas", 2);
        Usuario adm = new Administrador("Juan", "Díaz", "987654321", "juan@uts.edu.co",
                "3000000001", "secreta2", "Coordinador");
        assertEquals(Rol.ESTUDIANTE, est.getRol());
        assertEquals(Rol.ADMINISTRADOR, adm.getRol());
        assertEquals("AR", est.getIniciales());
    }

    @Test
    void validacionesDeIngreso() {
        assertThrows(ValidacionException.class, () -> new Estudiante("Ana", "Ruiz", "12", "correo-malo",
                "3000000000", "secreta1", "1095999", "Sistemas", 2));
        assertThrows(ValidacionException.class, () -> new Estudiante("Ana", "Ruiz", "123456789",
                "ana@uts.edu.co", "3000000000", "123", "1095999", "Sistemas", 2));
        assertThrows(ValidacionException.class, () -> new Deposito("A", d("-5"), "x"));
    }

    @Test
    void transaccionesPolimorficas() {
        new Deposito("A", d("100"), "Carga").aplicar(proveedor);
        new Retiro("A", d("20"), "Compra").aplicar(proveedor);
        Transferencia t = new Transferencia("A", "B", d("30"), "Envío");
        t.aplicar(proveedor);

        assertEquals(0, d("50").compareTo(cuentas.get("A").getSaldo()));
        assertEquals(0, d("30").compareTo(cuentas.get("B").getSaldo()));
        assertEquals(0, d("-30").compareTo(t.efectoSobre("A")));
        assertEquals(0, d("30").compareTo(t.efectoSobre("B")));
        assertTrue(t.involucra("B"));
    }

    @Test
    void revertirTransferencia() {
        new Deposito("A", d("100"), "Carga").aplicar(proveedor);
        Transferencia t = new Transferencia("A", "B", d("40"), "Envío");
        t.aplicar(proveedor);
        t.revertir(proveedor);
        assertEquals(0, d("100").compareTo(cuentas.get("A").getSaldo()));
        assertEquals(0, BigDecimal.ZERO.compareTo(cuentas.get("B").getSaldo()));
    }

    @Test
    void noSePuedeGastarMasDelSaldo() {
        Transferencia t = new Transferencia("A", "B", d("10"), "Sin fondos");
        assertThrows(SaldoInsuficienteException.class, () -> t.aplicar(proveedor));
        assertEquals(0, BigDecimal.ZERO.compareTo(cuentas.get("B").getSaldo()));
    }

    @Test
    void noSePuedeTransferirAUnoMismo() {
        assertThrows(ValidacionException.class, () -> new Transferencia("A", "A", d("5"), ""));
    }

    @Test
    void recompensaEsUnDeposito() {
        Transaccion r = new RecompensaEvento("A", d("25"), "EVT-1", "Hackathon");
        r.aplicar(proveedor);
        assertTrue(r instanceof Deposito);
        assertEquals(TipoTransaccion.RECOMPENSA_EVENTO, r.getTipo());
        assertEquals(0, d("25").compareTo(cuentas.get("A").getSaldo()));
    }

    @Test
    void inscripcionesYCupos() {
        Evento e = new EventoGeneral("Charla", "Charla de IA", "Auditorio",
                CategoriaEvento.ACADEMICO, LocalDateTime.now().plusDays(1), 1);
        e.inscribir("USR-1");
        assertThrows(CupoLlenoException.class, () -> e.inscribir("USR-2"));
        assertThrows(ValidacionException.class, () -> e.inscribir("USR-1"));
        e.darDeBaja("USR-1");
        assertTrue(e.hayCupo());
        assertThrows(ValidacionException.class, () -> e.darDeBaja("USR-1"));
    }

    @Test
    void eventosConYSinDuts() {
        Evento general = new EventoGeneral("Charla", "Charla", "Auditorio",
                CategoriaEvento.ACADEMICO, LocalDateTime.now(), 10);
        Evento conDuts = new EventoConDUTS("Voluntariado", "Siembra de árboles", "Campus",
                CategoriaEvento.VOLUNTARIADO, LocalDateTime.now(), 10, d("15"), "Asistir 4 horas");
        assertFalse(general.otorgaDUTS());
        assertTrue(conDuts.otorgaDUTS());
        assertEquals(0, d("15").compareTo(conDuts.getRecompensa()));
    }

    @Test
    void periodos() {
        LocalDate fecha = LocalDate.of(2026, 11, 26); // jueves
        assertEquals(LocalDate.of(2026, 11, 23), Periodo.SEMANA.inicioDe(fecha));
        assertEquals(LocalDate.of(2026, 11, 1), Periodo.MES.inicioDe(fecha));
        assertEquals(LocalDate.of(2026, 7, 1), Periodo.SEMESTRE.inicioDe(fecha));
        assertEquals(LocalDate.of(2026, 1, 1), Periodo.ANIO.inicioDe(fecha));
        assertEquals(3, Periodo.MES.contarPeriodos(LocalDate.of(2026, 9, 15), fecha));
        assertEquals(2, Periodo.SEMESTRE.contarPeriodos(LocalDate.of(2026, 2, 1), fecha));
    }
}
