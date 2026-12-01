package co.edu.uts.sandrypay.vista.principal;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Ventana para elegir dónde guardar un archivo de Excel. */
final class SelectorArchivoExcel {

    private SelectorArchivoExcel() {
    }

    /** Devuelve la ruta elegida (con extensión .xlsx) o null si se canceló. */
    static Path elegir(Component padre, String nombreSugerido) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar como archivo de Excel");
        selector.setFileFilter(new FileNameExtensionFilter("Libro de Excel (*.xlsx)", "xlsx"));
        selector.setSelectedFile(new File(nombreSugerido));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".xlsx");
        }
        return archivo.toPath();
    }
}
