package co.edu.uts.sandrypay.persistencia;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Exporta tablas a archivos CSV que se abren directamente en Excel.
 * Usa ";" como separador (configuración regional de Colombia) y UTF-8 con BOM
 * para que las tildes se vean bien.
 */
public final class ExportadorCsv {

    private static final String SEPARADOR = ";";

    private ExportadorCsv() {
    }

    public static void escribir(Path archivo, List<String> encabezados, List<List<String>> filas) {
        try (BufferedWriter salida = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            salida.write('﻿');   // BOM: Excel reconoce UTF-8
            salida.write(linea(encabezados));
            salida.newLine();
            for (List<String> fila : filas) {
                salida.write(linea(fila));
                salida.newLine();
            }
        } catch (IOException e) {
            throw new SandryPayException("No se pudo guardar el archivo " + archivo.getFileName(), e);
        }
    }

    private static String linea(List<String> celdas) {
        return String.join(SEPARADOR, celdas.stream().map(ExportadorCsv::celda).toList());
    }

    /** Pone entre comillas las celdas que contienen el separador, comillas o saltos de línea. */
    static String celda(String valor) {
        String texto = valor == null ? "" : valor;
        if (texto.contains(SEPARADOR) || texto.contains("\"") || texto.contains("\n")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
