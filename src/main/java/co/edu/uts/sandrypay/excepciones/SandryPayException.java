package co.edu.uts.sandrypay.excepciones;

/**
 * Excepción base del sistema. Todas las excepciones propias heredan de ella,
 * así la interfaz gráfica puede capturarlas en un solo lugar y mostrar el mensaje.
 */
public class SandryPayException extends RuntimeException {

    public SandryPayException(String mensaje) {
        super(mensaje);
    }

    public SandryPayException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
