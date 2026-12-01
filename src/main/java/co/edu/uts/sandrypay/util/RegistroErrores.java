package co.edu.uts.sandrypay.util;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * MANTENIMIENTO: captura cualquier error inesperado del programa, lo guarda en
 * datos/errores.log (fecha + detalle técnico) y muestra un mensaje amable al usuario.
 * El equipo revisa ese archivo para encontrar y corregir errores en nuevas versiones.
 */
public final class RegistroErrores {

    private static Path archivo;

    private RegistroErrores() {
    }

    /** Se llama una vez al iniciar la aplicación. */
    public static void instalar(Path carpetaDatos) {
        archivo = carpetaDatos.resolve("errores.log");
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> {
            registrar(error);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Ocurrió un error inesperado y la acción no se pudo completar.\n"
                    + "El detalle se guardó en " + archivo + " para que el equipo lo revise.",
                    "Sandry Pay", JOptionPane.ERROR_MESSAGE));
        });
    }

    /** Escribe el error al final del archivo de registro. */
    public static void registrar(Throwable error) {
        if (archivo == null) {
            return;
        }
        StringWriter detalle = new StringWriter();
        error.printStackTrace(new PrintWriter(detalle));
        String entrada = "==== " + LocalDateTime.now() + " ====" + System.lineSeparator()
                + detalle + System.lineSeparator();
        try {
            Files.createDirectories(archivo.toAbsolutePath().getParent());
            Files.writeString(archivo, entrada, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // Si ni siquiera se puede escribir el registro, no hay nada más que hacer.
        }
    }

    public static Path getArchivo() {
        return archivo;
    }
}
