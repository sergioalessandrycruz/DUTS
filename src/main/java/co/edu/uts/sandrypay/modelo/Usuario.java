package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.interfaces.Autenticable;
import co.edu.uts.sandrypay.interfaces.Identificable;
import co.edu.uts.sandrypay.util.GeneradorId;
import co.edu.uts.sandrypay.util.SeguridadUtil;
import co.edu.uts.sandrypay.util.Validador;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * ABSTRACCIÓN: clase base de todos los usuarios del sistema.
 * No se puede instanciar directamente; se crean Estudiante o Administrador.
 * Implementa dos INTERFACES: Identificable y Autenticable.
 */
public abstract class Usuario implements Identificable, Autenticable {

    // ENCAPSULAMIENTO: todos los atributos son privados
    private final String id;
    private String nombres;
    private String apellidos;
    private String documento;
    private String correo;
    private String telefono;
    private String hashContrasena;
    private String sal;
    private LocalDateTime fechaRegistro;
    private boolean activo;

    protected Usuario(String nombres, String apellidos, String documento,
                      String correo, String telefono, String contrasenaPlana) {
        this.id = GeneradorId.nuevo("USR");
        setNombres(nombres);
        setApellidos(apellidos);
        setDocumento(documento);
        setCorreo(correo);
        setTelefono(telefono);
        cambiarContrasena(contrasenaPlana);
        this.fechaRegistro = LocalDateTime.now();
        this.activo = true;
    }

    // ---------- Métodos abstractos (POLIMORFISMO) ----------

    /** Cada tipo de usuario dice cuál es su rol. */
    public abstract Rol getRol();

    /** Texto corto que describe al usuario según su tipo (se muestra en el perfil). */
    public abstract String getDescripcionPerfil();

    /** Opciones del menú que puede ver este tipo de usuario. */
    public abstract List<String> getOpcionesMenu();

    /**
     * Indica si el usuario puede cambiar por sí mismo su nombre y datos académicos.
     * Los estudiantes no (los gestiona la universidad); el administrador sí.
     */
    public abstract boolean puedeEditarDatosPersonales();

    // ---------- Autenticable ----------

    @Override
    public boolean verificarContrasena(String contrasenaPlana) {
        if (contrasenaPlana == null) {
            return false;
        }
        return hashContrasena.equals(SeguridadUtil.hash(contrasenaPlana, sal));
    }

    @Override
    public final void cambiarContrasena(String nuevaContrasenaPlana) {
        Validador.contrasena(nuevaContrasenaPlana);
        this.sal = SeguridadUtil.generarSal();
        this.hashContrasena = SeguridadUtil.hash(nuevaContrasenaPlana, sal);
    }

    // ---------- Métodos comunes ----------

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    /** Iniciales para el avatar (ej: "Laura Gómez" -> "LG"). */
    public String getIniciales() {
        return ("" + nombres.charAt(0) + apellidos.charAt(0)).toUpperCase();
    }

    // ---------- Getters y setters con validación ----------

    @Override
    public String getId() {
        return id;
    }

    public String getNombres() {
        return nombres;
    }

    public final void setNombres(String nombres) {
        this.nombres = Validador.texto(nombres, "Nombres");
    }

    public String getApellidos() {
        return apellidos;
    }

    public final void setApellidos(String apellidos) {
        this.apellidos = Validador.texto(apellidos, "Apellidos");
    }

    public String getDocumento() {
        return documento;
    }

    public final void setDocumento(String documento) {
        this.documento = Validador.numerico(documento, "Documento", 6, 12);
    }

    @Override
    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) {
        this.correo = Validador.correo(correo);
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) {
        this.telefono = Validador.numerico(telefono, "Teléfono", 7, 10);
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    /** Permite registrar la fecha real de ingreso (datos importados o de ejemplo). */
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro == null ? LocalDateTime.now() : fechaRegistro;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    // ---------- equals / hashCode / toString ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario otro)) {
            return false;
        }
        return id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + getRol().getEtiqueta() + ")";
    }
}
