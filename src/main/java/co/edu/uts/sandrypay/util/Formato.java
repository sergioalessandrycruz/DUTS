package co.edu.uts.sandrypay.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos de fechas y montos en español (Colombia). */
public final class Formato {

    private static final Locale ES_CO = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd MMM yyyy", ES_CO);
    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", ES_CO);

    private Formato() {
    }

    public static String duts(BigDecimal valor) {
        return numero(valor) + " DUTS";
    }

    public static String numero(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(ES_CO));
        return formato.format(valor);
    }

    public static String conSigno(BigDecimal valor) {
        return (valor.signum() > 0 ? "+" : "") + numero(valor);
    }

    /** Muestra un ingreso con "+" (sin signo si es cero). */
    public static String ingreso(BigDecimal valor) {
        return (valor.signum() == 0 ? "" : "+") + numero(valor.abs());
    }

    /** Muestra un gasto con "-" (sin signo si es cero). */
    public static String gasto(BigDecimal valor) {
        return (valor.signum() == 0 ? "" : "-") + numero(valor.abs());
    }

    public static String fechaHora(LocalDateTime fecha) {
        return fecha.format(FECHA_HORA);
    }

    public static String fecha(LocalDateTime fecha) {
        return fecha.format(FECHA);
    }

    public static String fechaLarga(LocalDate fecha) {
        String texto = fecha.format(FECHA_LARGA);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
