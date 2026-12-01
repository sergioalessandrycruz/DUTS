package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.util.Validador;
import java.util.List;

/**
 * HERENCIA: un Estudiante ES un Usuario, y además tiene datos académicos
 * y una cuenta de DUTS.
 */
public class Estudiante extends Usuario {

    private String codigoEstudiantil;
    private String programa;
    private int semestre;
    private String numeroCuenta;
    private MetaAhorro metaAhorro;   // opcional

    public Estudiante(String nombres, String apellidos, String documento, String correo,
                      String telefono, String contrasena,
                      String codigoEstudiantil, String programa, int semestre) {
        super(nombres, apellidos, documento, correo, telefono, contrasena);
        setCodigoEstudiantil(codigoEstudiantil);
        setPrograma(programa);
        setSemestre(semestre);
    }

    // POLIMORFISMO: implementación propia de los métodos abstractos

    @Override
    public Rol getRol() {
        return Rol.ESTUDIANTE;
    }

    @Override
    public String getDescripcionPerfil() {
        return programa + " · Semestre " + semestre + " · Código " + codigoEstudiantil;
    }

    @Override
    public List<String> getOpcionesMenu() {
        return List.of("Inicio", "Mi billetera", "Enviar DUTS", "Eventos UTS",
                "Gana DUTS", "Mis eventos", "Ranking", "Mi perfil");
    }

    /** Nombre, programa y semestre los gestiona la universidad: el estudiante solo cambia su teléfono. */
    @Override
    public boolean puedeEditarDatosPersonales() {
        return false;
    }

    public String getCodigoEstudiantil() {
        return codigoEstudiantil;
    }

    public final void setCodigoEstudiantil(String codigoEstudiantil) {
        this.codigoEstudiantil = Validador.numerico(codigoEstudiantil, "Código estudiantil", 6, 12);
    }

    public String getPrograma() {
        return programa;
    }

    public final void setPrograma(String programa) {
        this.programa = Validador.texto(programa, "Programa");
    }

    public int getSemestre() {
        return semestre;
    }

    public final void setSemestre(int semestre) {
        if (semestre < 1 || semestre > 12) {
            throw new ValidacionException("El semestre debe estar entre 1 y 12.");
        }
        this.semestre = semestre;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public MetaAhorro getMetaAhorro() {
        return metaAhorro;
    }

    /** Define o quita (null) la meta de ahorro. */
    public void setMetaAhorro(MetaAhorro metaAhorro) {
        this.metaAhorro = metaAhorro;
    }

    /** Se asigna cuando se le abre la cuenta al registrarse. */
    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }
}
