package co.edu.uts.sandrypay.modelo;

/** Roles de usuario dentro de la plataforma. */
public enum Rol {
    ESTUDIANTE("Estudiante"),
    ADMINISTRADOR("Administrador");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
