package co.edu.uts.sandrypay.modelo;

/** Categorías de eventos UTS. */
public enum CategoriaEvento {
    ACADEMICO("Académico"),
    CULTURAL("Cultural"),
    DEPORTIVO("Deportivo"),
    TECNOLOGIA("Tecnología"),
    VOLUNTARIADO("Voluntariado"),
    BIENESTAR("Bienestar");

    private final String etiqueta;

    CategoriaEvento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
