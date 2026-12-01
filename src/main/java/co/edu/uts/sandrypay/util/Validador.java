package co.edu.uts.sandrypay.util;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Validaciones de la información que ingresa el usuario.
 * Cada método lanza ValidacionException con un mensaje claro si el dato no sirve.
 */
public final class Validador {

    private static final Pattern CORREO =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern SOLO_DIGITOS = Pattern.compile("^\\d+$");

    private Validador() {
    }

    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        return valor.trim();
    }

    public static String correo(String valor) {
        String limpio = texto(valor, "Correo").toLowerCase();
        if (!CORREO.matcher(limpio).matches()) {
            throw new ValidacionException("El correo \"" + limpio + "\" no es válido.");
        }
        return limpio;
    }

    public static String numerico(String valor, String campo, int minimo, int maximo) {
        String limpio = texto(valor, campo);
        if (!SOLO_DIGITOS.matcher(limpio).matches()
                || limpio.length() < minimo || limpio.length() > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" debe tener entre "
                    + minimo + " y " + maximo + " dígitos.");
        }
        return limpio;
    }

    public static void contrasena(String valor) {
        if (valor == null || valor.length() < 6) {
            throw new ValidacionException("La contraseña debe tener al menos 6 caracteres.");
        }
    }

    /** Convierte lo que escribe el usuario (ej: "15,50" o "15.50") en un monto válido. */
    public static BigDecimal montoDesdeTexto(String texto) {
        String limpio = texto(texto, "Monto").replace(" ", "").replace(",", ".");
        try {
            return montoPositivo(new BigDecimal(limpio));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El monto \"" + texto.trim() + "\" no es un número válido.");
        }
    }

    public static BigDecimal montoPositivo(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new ValidacionException("El monto debe ser mayor que cero.");
        }
        return monto.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
