package co.edu.uts.sandrypay.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilidades de seguridad: las contraseñas NUNCA se guardan en texto plano.
 * Se guarda un hash SHA-256 de (sal + contraseña). La "sal" es un valor
 * aleatorio distinto para cada usuario.
 */
public final class SeguridadUtil {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private SeguridadUtil() {
        // Clase de utilidades: no se instancia
    }

    /** Genera una sal aleatoria de 16 bytes en Base64. */
    public static String generarSal() {
        byte[] bytes = new byte[16];
        ALEATORIO.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    /** Calcula el hash SHA-256 de la sal + contraseña. */
    public static String hash(String contrasena, String sal) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] resultado = digest.digest((sal + contrasena).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(resultado);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
