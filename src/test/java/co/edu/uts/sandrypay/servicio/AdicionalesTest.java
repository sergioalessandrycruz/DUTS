package co.edu.uts.sandrypay.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.modelo.Administrador;
import co.edu.uts.sandrypay.modelo.CategoriaEvento;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.MetaAhorro;
import co.edu.uts.sandrypay.persistencia.ExportadorExcel;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de las funcionalidades adicionales: gráfica mensual, ranking, metas, usuarios y Excel. */
class AdicionalesTest {

    private Path carpeta;
    private Sistema sistema;
    private Estudiante ana;
    private Estudiante luis;
    private Administrador admin;

    @BeforeEach
    void preparar() {
        carpeta = Path.of("target", "datos-prueba", UUID.randomUUID().toString());
        sistema = new Sistema(carpeta);
        ana = sistema.getAutenticacion().registrarEstudiante("Ana", "Ruiz", "123456789", "ana@uts.edu.co",
                "3001112233", "clave123", "clave123", "1090001", "Ingeniería de Sistemas", 4);
        luis = sistema.getAutenticacion().registrarEstudiante("Luis", "Mora", "987654321", "luis@uts.edu.co",
                "3001112234", "clave123", "clave123", "1090002", "Contaduría Pública", 2);
        admin = new Administrador("Juan", "Díaz", "1000000002", "juan@uts.edu.co", "3000000001",
                "secreta2", "Coordinador");
        sistema.getAutenticacion().registrarUsuario(admin);
    }

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    @Test
    void resumenMensualIncluyeMesActual() {
        sistema.getBilletera().transferir(ana, luis, d("5"), "Prueba");
        List<BilleteraService.ResumenMes> resumen = sistema.getBilletera().resumenMensual(ana.getNumeroCuenta(), 6);
        assertEquals(6, resumen.size());
        BilleteraService.ResumenMes actual = resumen.get(5);
        assertEquals(YearMonth.now(), actual.mes());
        assertEquals(0, d("20.00").compareTo(actual.ingresos()));   // bono de bienvenida
        assertEquals(0, d("5.00").compareTo(actual.gastos()));
    }

    @Test
    void rankingOrdenaPorDutsGanadosEnEventos() {
        EventoConDUTS evento = new EventoConDUTS("Voluntariado", "Siembra", "Campus",
                CategoriaEvento.VOLUNTARIADO, LocalDateTime.now().plusDays(2), 10, d("30"), "Asistir");
        sistema.getEventos().crear(evento);
        sistema.getEventos().inscribir(evento.getId(), luis.getId());
        sistema.getEventos().otorgarRecompensa(evento.getId(), luis);

        List<RankingService.Posicion> ranking = sistema.getRanking().ranking();
        assertEquals(luis.getId(), ranking.get(0).estudiante().getId());
        assertEquals(0, d("30.00").compareTo(ranking.get(0).ganadosEnEventos()));
        assertEquals(2, sistema.getRanking().puestoDe(ana));
    }

    @Test
    void metaDeAhorroPersisteYCalculaProgreso() {
        sistema.getAutenticacion().definirMeta(ana, "Curso de inglés", d("80"));
        Estudiante leida = (Estudiante) new Sistema(carpeta).getAutenticacion()
                .iniciarSesion("ana@uts.edu.co", "clave123");
        MetaAhorro meta = leida.getMetaAhorro();
        assertEquals("Curso de inglés", meta.getNombre());
        assertEquals(25, meta.porcentaje(d("20")));
        assertEquals(0, d("60").compareTo(meta.faltante(d("20"))));
        assertTrue(meta.cumplida(d("80")));

        sistema.getAutenticacion().quitarMeta(ana);
        assertNull(ana.getMetaAhorro());
    }

    @Test
    void adminEditaEstudianteYDesactivaCuenta() {
        AutenticacionService auth = sistema.getAutenticacion();
        auth.editarEstudianteComoAdmin(admin, ana, "Ana María", "Ruiz", "3009998877", "Contaduría Pública", 6);
        assertEquals("Ana María", ana.getNombres());
        assertEquals(6, ana.getSemestre());

        // un estudiante no puede usar las funciones de administrador
        assertThrows(ValidacionException.class,
                () -> auth.editarEstudianteComoAdmin(luis, ana, "X", "Y", "3000000000", "Sistemas", 1));
        assertThrows(ValidacionException.class, () -> auth.cambiarEstado(admin, admin, false));

        auth.cambiarEstado(admin, ana, false);
        assertFalse(ana.isActivo());
        assertThrows(ValidacionException.class, () -> auth.iniciarSesion("ana@uts.edu.co", "clave123"));
        assertEquals(1, sistema.getRanking().ranking().size());   // los desactivados no aparecen
    }

    @Test
    void exportarExcelPoneCadaDatoEnSuCelda() throws IOException {
        Path archivo = carpeta.resolve("prueba.xlsx");
        ExportadorExcel.escribir(archivo, "Movimientos", "Prueba", List.of("Fecha", "Descripción", "Monto"),
                List.of(List.of("29/11/2026", "Pago; con punto y coma", d("-12.5")),
                        List.of("30/11/2026", "Almuerzo", d("40"))));
        try (XSSFWorkbook libro = new XSSFWorkbook(Files.newInputStream(archivo))) {
            Sheet hoja = libro.getSheet("Movimientos");
            assertEquals("Prueba", hoja.getRow(0).getCell(0).getStringCellValue());
            Row encabezado = hoja.getRow(2);
            assertEquals("Fecha", encabezado.getCell(0).getStringCellValue());
            assertEquals("Monto", encabezado.getCell(2).getStringCellValue());
            Row primera = hoja.getRow(3);
            assertEquals("Pago; con punto y coma", primera.getCell(1).getStringCellValue());
            assertEquals(CellType.NUMERIC, primera.getCell(2).getCellType());   // número, no texto
            assertEquals(-12.5, primera.getCell(2).getNumericCellValue(), 0.001);
            assertEquals(BorderStyle.THIN, primera.getCell(0).getCellStyle().getBorderBottom());   // cuadrícula
        }
    }
}
