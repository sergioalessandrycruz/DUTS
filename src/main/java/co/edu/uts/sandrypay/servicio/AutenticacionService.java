package co.edu.uts.sandrypay.servicio;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.Repositorio;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.util.Validador;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Login, registro, sesión y perfil de los usuarios.
 */
public class AutenticacionService {

    private final Repositorio<Usuario> usuarios;
    private final BilleteraService billetera;
    private Usuario usuarioActual;

    public AutenticacionService(Repositorio<Usuario> usuarios, BilleteraService billetera) {
        this.usuarios = usuarios;
        this.billetera = billetera;
    }

    // ---------------- Login ----------------

    public Usuario iniciarSesion(String correo, String contrasena) {
        String correoLimpio = correo == null ? "" : correo.trim().toLowerCase();
        Usuario usuario = buscarPorCorreo(correoLimpio)
                .filter(u -> u.verificarContrasena(contrasena))
                .orElseThrow(() -> new ValidacionException("Correo o contraseña incorrectos."));
        if (!usuario.isActivo()) {
            throw new ValidacionException("Tu cuenta está desactivada. Comunícate con Bienestar.");
        }
        usuarioActual = usuario;
        return usuario;
    }

    public void cerrarSesion() {
        usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    // ---------------- Registro ----------------

    public Estudiante registrarEstudiante(String nombres, String apellidos, String documento,
                                          String correo, String telefono, String contrasena,
                                          String confirmacion, String codigo, String programa,
                                          int semestre) {
        return registrarEstudiante(nombres, apellidos, documento, correo, telefono, contrasena,
                confirmacion, codigo, programa, semestre, LocalDateTime.now());
    }

    /** Versión con fecha, usada también para cargar los datos de ejemplo. */
    Estudiante registrarEstudiante(String nombres, String apellidos, String documento,
                                   String correo, String telefono, String contrasena,
                                   String confirmacion, String codigo, String programa,
                                   int semestre, LocalDateTime fecha) {
        if (contrasena == null || !contrasena.equals(confirmacion)) {
            throw new ValidacionException("Las contraseñas no coinciden.");
        }
        // El constructor valida cada dato (correo, documento, teléfono...)
        Estudiante estudiante = new Estudiante(nombres, apellidos, documento, correo, telefono,
                contrasena, codigo, programa, semestre);
        estudiante.setFechaRegistro(fecha);

        validarUnicos(estudiante);
        usuarios.guardar(estudiante);
        billetera.abrirCuenta(estudiante, fecha);
        usuarios.actualizar(estudiante);   // guarda el número de cuenta asignado
        return estudiante;
    }

    /** Guarda un usuario ya creado (lo usa el administrador y los datos de ejemplo). */
    public void registrarUsuario(Usuario usuario) {
        validarUnicos(usuario);
        usuarios.guardar(usuario);
    }

    private void validarUnicos(Usuario nuevo) {
        for (Usuario u : usuarios.listar()) {
            if (u.getCorreo().equalsIgnoreCase(nuevo.getCorreo())) {
                throw new ValidacionException("Ya existe una cuenta con el correo " + nuevo.getCorreo());
            }
            if (u.getDocumento().equals(nuevo.getDocumento())) {
                throw new ValidacionException("Ya existe una cuenta con el documento " + nuevo.getDocumento());
            }
            if (u instanceof Estudiante e && nuevo instanceof Estudiante n
                    && e.getCodigoEstudiantil().equals(n.getCodigoEstudiantil())) {
                throw new ValidacionException("El código estudiantil " + n.getCodigoEstudiantil()
                        + " ya está registrado.");
            }
        }
    }

    // ---------------- Perfil ----------------

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarios.listar().stream()
                .filter(u -> u.getCorreo().equalsIgnoreCase(correo))
                .findFirst();
    }

    /** Actualiza los datos básicos del perfil. Para estudiantes también programa y semestre. */
    public void actualizarPerfil(Usuario usuario, String nombres, String apellidos, String telefono,
                                 String programa, Integer semestre) {
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setTelefono(telefono);
        if (usuario instanceof Estudiante estudiante) {
            estudiante.setPrograma(programa);
            if (semestre != null) {
                estudiante.setSemestre(semestre);
            }
        }
        usuarios.actualizar(usuario);
    }

    public void cambiarContrasena(Usuario usuario, String actual, String nueva, String confirmacion) {
        if (!usuario.verificarContrasena(actual)) {
            throw new ValidacionException("La contraseña actual no es correcta.");
        }
        Validador.contrasena(nueva);
        if (!nueva.equals(confirmacion)) {
            throw new ValidacionException("La nueva contraseña y su confirmación no coinciden.");
        }
        usuario.cambiarContrasena(nueva);
        usuarios.actualizar(usuario);
    }
}
