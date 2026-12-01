package co.edu.uts.sandrypay.interfaces;

/**
 * Contrato para las entidades que pueden iniciar sesión.
 */
public interface Autenticable {

    /** Correo con el que se inicia sesión. */
    String getCorreo();

    /** Devuelve true si la contraseña escrita coincide con la guardada. */
    boolean verificarContrasena(String contrasenaPlana);

    /** Cambia la contraseña (se guarda cifrada, nunca en texto plano). */
    void cambiarContrasena(String nuevaContrasenaPlana);
}
