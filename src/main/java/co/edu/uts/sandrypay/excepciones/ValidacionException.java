package co.edu.uts.sandrypay.excepciones;

/** Se lanza cuando un dato ingresado no es válido. */
public class ValidacionException extends SandryPayException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
