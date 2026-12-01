package co.edu.uts.sandrypay.excepciones;

/** Se lanza al intentar inscribirse en un evento sin cupos disponibles. */
public class CupoLlenoException extends SandryPayException {

    public CupoLlenoException(String nombreEvento) {
        super("El evento \"" + nombreEvento + "\" no tiene cupos disponibles.");
    }
}
