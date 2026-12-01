package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.util.Validador;
import java.util.List;

/**
 * HERENCIA: un Administrador ES un Usuario que gestiona eventos,
 * usuarios y DUTS de la plataforma.
 */
public class Administrador extends Usuario {

    private String cargo;

    public Administrador(String nombres, String apellidos, String documento, String correo,
                         String telefono, String contrasena, String cargo) {
        super(nombres, apellidos, documento, correo, telefono, contrasena);
        setCargo(cargo);
    }

    @Override
    public Rol getRol() {
        return Rol.ADMINISTRADOR;
    }

    @Override
    public String getDescripcionPerfil() {
        return "Administrador · " + cargo;
    }

    @Override
    public List<String> getOpcionesMenu() {
        return List.of("Inicio", "Eventos UTS", "Gestionar eventos",
                "Gestionar DUTS", "Usuarios", "Ranking", "Mi perfil");
    }

    @Override
    public boolean puedeEditarDatosPersonales() {
        return true;
    }

    public String getCargo() {
        return cargo;
    }

    public final void setCargo(String cargo) {
        this.cargo = Validador.texto(cargo, "Cargo");
    }
}
