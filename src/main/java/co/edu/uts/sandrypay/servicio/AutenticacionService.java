package co.edu.uts.sandrypay.servicio;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.Repositorio;
import co.edu.uts.sandrypay.modelo.Administrador;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.MetaAhorro;
import co.edu.uts.sandrypay.modelo.Usuario;
import java.math.BigDecimal;
import co.edu.uts.sandrypay.util.Validador;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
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

    // ---------------- Búsquedas de estudiantes ----------------

    /** Todos los estudiantes ordenados por nombre. */
    public List<Estudiante> estudiantes() {
        return usuarios.listar().stream()
                .filter(Estudiante.class::isInstance)
                .map(Estudiante.class::cast)
                .sorted(Comparator.comparing(Usuario::getNombreCompleto))
                .toList();
    }

    /** Busca un estudiante por correo, código estudiantil, número de cuenta o documento. */
    public Optional<Estudiante> buscarEstudiante(String texto) {
        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }
        String t = texto.trim();
        return estudiantes().stream()
                .filter(e -> e.getCorreo().equalsIgnoreCase(t)
                        || e.getCodigoEstudiantil().equals(t)
                        || t.equalsIgnoreCase(e.getNumeroCuenta())
                        || e.getDocumento().equals(t))
                .findFirst();
    }

    /** Dueño de una cuenta DUTS. */
    public Optional<Estudiante> estudiantePorCuenta(String numeroCuenta) {
        return estudiantes().stream()
                .filter(e -> numeroCuenta.equals(e.getNumeroCuenta()))
                .findFirst();
    }

    /** Nombre del dueño de la cuenta, o el número si no se encuentra. */
    public String nombreDeCuenta(String numeroCuenta) {
        return estudiantePorCuenta(numeroCuenta).map(Usuario::getNombreCompleto).orElse(numeroCuenta);
    }

    // ---------------- Perfil ----------------

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarios.listar().stream()
                .filter(u -> u.getCorreo().equalsIgnoreCase(correo))
                .findFirst();
    }

    /**
     * Actualiza el perfil. Si el usuario no puede editar sus datos personales (estudiante),
     * solo se permite cambiar el teléfono; cualquier otro cambio se rechaza.
     */
    public void actualizarPerfil(Usuario usuario, String nombres, String apellidos, String telefono,
                                 String programa, Integer semestre) {
        if (!usuario.puedeEditarDatosPersonales()) {
            if (cambiaDatosProtegidos(usuario, nombres, apellidos, programa, semestre)) {
                throw new ValidacionException("Como estudiante solo puedes cambiar tu teléfono. "
                        + "Para corregir tu nombre, programa o semestre comunícate con Bienestar.");
            }
            usuario.setTelefono(telefono);
            usuarios.actualizar(usuario);
            return;
        }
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

    private boolean cambiaDatosProtegidos(Usuario u, String nombres, String apellidos,
                                          String programa, Integer semestre) {
        boolean cambia = !u.getNombres().equals(limpio(nombres)) || !u.getApellidos().equals(limpio(apellidos));
        if (u instanceof Estudiante e) {
            cambia = cambia || !e.getPrograma().equals(limpio(programa))
                    || (semestre != null && semestre != e.getSemestre());
        }
        return cambia;
    }

    private static String limpio(String texto) {
        return texto == null ? "" : texto.trim();
    }

    // ---------------- Gestión de usuarios (administrador) ----------------

    /** El administrador corrige los datos personales y académicos de un estudiante. */
    public void editarEstudianteComoAdmin(Usuario editor, Estudiante estudiante, String nombres,
                                          String apellidos, String telefono, String programa, int semestre) {
        exigirAdministrador(editor);
        estudiante.setNombres(nombres);
        estudiante.setApellidos(apellidos);
        estudiante.setTelefono(telefono);
        estudiante.setPrograma(programa);
        estudiante.setSemestre(semestre);
        usuarios.actualizar(estudiante);
    }

    /** Activa o desactiva una cuenta. Un usuario desactivado no puede iniciar sesión. */
    public void cambiarEstado(Usuario editor, Usuario objetivo, boolean activo) {
        exigirAdministrador(editor);
        if (editor.getId().equals(objetivo.getId())) {
            throw new ValidacionException("No puedes desactivar tu propia cuenta.");
        }
        objetivo.setActivo(activo);
        usuarios.actualizar(objetivo);
    }

    private void exigirAdministrador(Usuario editor) {
        if (!(editor instanceof Administrador)) {
            throw new ValidacionException("Solo un administrador puede hacer esta operación.");
        }
    }

    // ---------------- Metas de ahorro ----------------

    public void definirMeta(Estudiante estudiante, String nombre, BigDecimal objetivo) {
        estudiante.setMetaAhorro(new MetaAhorro(nombre, objetivo));
        usuarios.actualizar(estudiante);
    }

    public void quitarMeta(Estudiante estudiante) {
        estudiante.setMetaAhorro(null);
        usuarios.actualizar(estudiante);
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
