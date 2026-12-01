package co.edu.uts.sandrypay.persistencia;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Exporta tablas a un archivo de Excel (.xlsx) con formato:
 * título, encabezado verde, cuadrícula con bordes, montos numéricos (negativos en rojo),
 * filtros y la fila de encabezados fija al desplazarse.
 */
public final class ExportadorExcel {

    private static final byte[] VERDE = {(byte) 0x3D, (byte) 0x6B, (byte) 0x4F};
    private static final byte[] VERDE_CLARO = {(byte) 0xE4, (byte) 0xEE, (byte) 0xE7};
    private static final byte[] GRIS_BORDE = {(byte) 0xBF, (byte) 0xBF, (byte) 0xBF};

    private ExportadorExcel() {
    }

    /**
     * @param archivo     ruta del .xlsx
     * @param hoja        nombre de la hoja
     * @param titulo      título que va en la primera fila
     * @param encabezados nombres de las columnas
     * @param filas       cada fila es una lista de valores: String o número (BigDecimal, Integer...)
     */
    public static void escribir(Path archivo, String hoja, String titulo,
                                List<String> encabezados, List<List<Object>> filas) {
        try (XSSFWorkbook libro = new XSSFWorkbook()) {
            XSSFSheet sheet = libro.createSheet(hoja);
            int columnas = encabezados.size();

            // ---- Estilos ----
            XSSFFont fuenteTitulo = libro.createFont();
            fuenteTitulo.setBold(true);
            fuenteTitulo.setFontHeightInPoints((short) 14);
            fuenteTitulo.setColor(new XSSFColor(VERDE, null));
            XSSFCellStyle estiloTitulo = libro.createCellStyle();
            estiloTitulo.setFont(fuenteTitulo);

            XSSFFont fuenteEncabezado = libro.createFont();
            fuenteEncabezado.setBold(true);
            fuenteEncabezado.setColor(new XSSFColor(new byte[]{(byte) 255, (byte) 255, (byte) 255}, null));
            XSSFCellStyle estiloEncabezado = conBordes(libro);
            estiloEncabezado.setFont(fuenteEncabezado);
            estiloEncabezado.setFillForegroundColor(new XSSFColor(VERDE, null));
            estiloEncabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            estiloEncabezado.setAlignment(HorizontalAlignment.CENTER);

            XSSFCellStyle estiloTexto = conBordes(libro);
            XSSFCellStyle estiloTextoAlterno = conBordes(libro);
            sombrear(estiloTextoAlterno);

            short formatoMonto = libro.createDataFormat().getFormat("#,##0.00;[Red]-#,##0.00");
            XSSFCellStyle estiloNumero = conBordes(libro);
            estiloNumero.setDataFormat(formatoMonto);
            XSSFCellStyle estiloNumeroAlterno = conBordes(libro);
            estiloNumeroAlterno.setDataFormat(formatoMonto);
            sombrear(estiloNumeroAlterno);

            // ---- Título ----
            Row filaTitulo = sheet.createRow(0);
            Cell celdaTitulo = filaTitulo.createCell(0);
            celdaTitulo.setCellValue(titulo);
            celdaTitulo.setCellStyle(estiloTitulo);
            if (columnas > 1) {
                sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, columnas - 1));
            }

            // ---- Encabezados (fila 3) ----
            int filaEncabezado = 2;
            Row encabezado = sheet.createRow(filaEncabezado);
            encabezado.setHeightInPoints(22);
            for (int c = 0; c < columnas; c++) {
                Cell celda = encabezado.createCell(c);
                celda.setCellValue(encabezados.get(c));
                celda.setCellStyle(estiloEncabezado);
            }

            // ---- Datos: cada valor en su propia celda ----
            for (int f = 0; f < filas.size(); f++) {
                Row fila = sheet.createRow(filaEncabezado + 1 + f);
                boolean alterna = f % 2 == 1;
                List<Object> valores = filas.get(f);
                for (int c = 0; c < columnas; c++) {
                    Cell celda = fila.createCell(c);
                    Object valor = c < valores.size() ? valores.get(c) : "";
                    if (valor instanceof Number numero) {
                        celda.setCellValue(numero instanceof BigDecimal bd ? bd.doubleValue() : numero.doubleValue());
                        celda.setCellStyle(alterna ? estiloNumeroAlterno : estiloNumero);
                    } else {
                        celda.setCellValue(valor == null ? "" : valor.toString());
                        celda.setCellStyle(alterna ? estiloTextoAlterno : estiloTexto);
                    }
                }
            }

            // ---- Ajustes de lectura ----
            sheet.createFreezePane(0, filaEncabezado + 1);
            if (!filas.isEmpty()) {
                sheet.setAutoFilter(new CellRangeAddress(filaEncabezado, filaEncabezado + filas.size(), 0, columnas - 1));
            }
            for (int c = 0; c < columnas; c++) {
                sheet.autoSizeColumn(c);
                sheet.setColumnWidth(c, Math.min(sheet.getColumnWidth(c) + 1200, 60 * 256));
            }

            try (OutputStream salida = Files.newOutputStream(archivo)) {
                libro.write(salida);
            }
        } catch (IOException e) {
            throw new SandryPayException("No se pudo guardar el archivo " + archivo.getFileName()
                    + ". ¿Está abierto en Excel?", e);
        }
    }

    private static XSSFCellStyle conBordes(XSSFWorkbook libro) {
        XSSFCellStyle estilo = libro.createCellStyle();
        estilo.setBorderTop(BorderStyle.THIN);
        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBorderLeft(BorderStyle.THIN);
        estilo.setBorderRight(BorderStyle.THIN);
        XSSFColor gris = new XSSFColor(GRIS_BORDE, null);
        estilo.setTopBorderColor(gris);
        estilo.setBottomBorderColor(gris);
        estilo.setLeftBorderColor(gris);
        estilo.setRightBorderColor(gris);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        return estilo;
    }

    private static void sombrear(CellStyle estilo) {
        ((XSSFCellStyle) estilo).setFillForegroundColor(new XSSFColor(VERDE_CLARO, null));
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    }
}
