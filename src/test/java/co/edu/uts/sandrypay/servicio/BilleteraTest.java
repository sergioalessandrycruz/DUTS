package co.edu.uts.sandrypay.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uts.sandrypay.excepciones.SaldoInsuficienteException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.modelo.Deposito;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de la Fase 3: transferencias, pagos, búsqueda y CRUD de DUTS. */
class BilleteraTest {

    private Sistema sistema;
    private Path carpeta;
    private Estudiante ana;
    private Estudiante luis;

    @BeforeEach
    void preparar() {
        carpeta = Path.of("target", "datos-prueba", UUID.randomUUID().toString());
        sistema = new Sistema(carpeta);
        ana = sistema.getAutenticacion().registrarEstudiante("Ana", "Ruiz", "123456789", "ana@uts.edu.co",
                "3001112233", "clave123", "clave123", "1090001", "Ingeniería de Sistemas", 4);
        luis = sistema.getAutenticacion().registrarEstudiante("Luis", "Mora", "987654321", "luis@uts.edu.co",
                "3001112234", "clave123", "clave123", "1090002", "Contaduría Pública", 2);
    }

    private BigDecimal saldo(Estudiante e) {
        return sistema.getBilletera().cuentaDe(e).getSaldo();
    }

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    @Test
    void buscarEstudiantePorCorreoCodigoOCuenta() {
        AutenticacionService auth = sistema.getAutenticacion();
        assertEquals(luis.getId(), auth.buscarEstudiante("LUIS@uts.edu.co").orElseThrow().getId());
        assertEquals(luis.getId(), auth.buscarEstudiante("1090002").orElseThrow().getId());
        assertEquals(luis.getId(), auth.buscarEstudiante(luis.getNumeroCuenta().toLowerCase()).orElseThrow().getId());
        assertTrue(auth.buscarEstudiante("nadie@uts.edu.co").isEmpty());
        assertEquals("Luis Mora", auth.nombreDeCuenta(luis.getNumeroCuenta()));
    }

    @Test
    void transferirMueveSaldos() {
        Transferencia t = sistema.getBilletera().transferir(ana, luis, d("7.5"), "Apuntes");
        assertEquals(0, d("12.50").compareTo(saldo(ana)));
        assertEquals(0, d("27.50").compareTo(saldo(luis)));
        assertEquals("Apuntes", t.getDescripcion());
    }

    @Test
    void noSePuedeTransferirAUnoMismoNiSinDestino() {
        assertThrows(ValidacionException.class, () -> sistema.getBilletera().transferir(ana, ana, d("1"), ""));
        assertThrows(ValidacionException.class, () -> sistema.getBilletera().transferir(ana, null, d("1"), ""));
    }

    @Test
    void registrarPagoDescuentaSaldo() {
        sistema.getBilletera().registrarPago(ana, d("5"), "Fotocopias");
        assertEquals(0, d("15.00").compareTo(saldo(ana)));
        assertThrows(SaldoInsuficienteException.class,
                () -> sistema.getBilletera().registrarPago(ana, d("100"), "Muy caro"));
    }

    @Test
    void editarMontoAjustaSaldos() {
        Transferencia t = sistema.getBilletera().transferir(ana, luis, d("10"), "Inicial");
        sistema.getBilletera().editar(t.getId(), d("4"), "Corregido");
        assertEquals(0, d("16.00").compareTo(saldo(ana)));
        assertEquals(0, d("24.00").compareTo(saldo(luis)));
        assertEquals("Corregido", sistema.getBilletera().obtenerTransaccion(t.getId()).getDescripcion());

        // Un monto imposible no cambia nada
        assertThrows(SaldoInsuficienteException.class,
                () -> sistema.getBilletera().editar(t.getId(), d("500"), "Imposible"));
        assertEquals(0, d("16.00").compareTo(saldo(ana)));
        assertEquals(0, d("4.00").compareTo(sistema.getBilletera().obtenerTransaccion(t.getId()).getMonto()));
    }

    @Test
    void crudDelAdministradorPersiste() {
        Deposito carga = new Deposito(ana.getNumeroCuenta(), d("30"), "Monitoría");
        sistema.getBilletera().registrar(carga);
        sistema.getBilletera().editar(carga.getId(), d("35"), "Monitoría ajustada");

        Sistema reiniciado = new Sistema(carpeta);
        assertEquals(0, d("55.00").compareTo(reiniciado.getBilletera().cuentaDe(ana).getSaldo()));
        reiniciado.getBilletera().eliminar(carga.getId());
        assertEquals(0, d("20.00").compareTo(new Sistema(carpeta).getBilletera().cuentaDe(ana).getSaldo()));
    }

    @Test
    void conLaMismaFechaVaPrimeroElUltimoRegistrado() {
        LocalDateTime misma = LocalDateTime.of(2026, 11, 20, 10, 0);
        Deposito primero = new Deposito(ana.getNumeroCuenta(), d("1"), "Primero");
        Deposito segundo = new Deposito(ana.getNumeroCuenta(), d("2"), "Segundo");
        sistema.getBilletera().registrar(primero, misma);
        sistema.getBilletera().registrar(segundo, misma);
        for (Sistema s : new Sistema[]{sistema, new Sistema(carpeta)}) {   // también tras reiniciar
            var movimientos = s.getBilletera().movimientosDe(ana.getNumeroCuenta());
            int iSegundo = indice(movimientos, segundo.getId());
            int iPrimero = indice(movimientos, primero.getId());
            assertTrue(iSegundo < iPrimero);
        }
    }

    private static int indice(java.util.List<co.edu.uts.sandrypay.modelo.Transaccion> lista, String id) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    @Test
    void montoDesdeTexto() {
        assertEquals(0, d("15.50").compareTo(Validador.montoDesdeTexto("15,5")));
        assertEquals(0, d("8.00").compareTo(Validador.montoDesdeTexto(" 8 ")));
        assertThrows(ValidacionException.class, () -> Validador.montoDesdeTexto("abc"));
        assertThrows(ValidacionException.class, () -> Validador.montoDesdeTexto("0"));
    }
}
