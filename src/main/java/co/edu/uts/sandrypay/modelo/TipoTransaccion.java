package co.edu.uts.sandrypay.modelo;

/** Tipos de movimiento de DUTS. */
public enum TipoTransaccion {
    DEPOSITO("Depósito"),
    RETIRO("Retiro"),
    TRANSFERENCIA("Transferencia"),
    RECOMPENSA_EVENTO("Recompensa por evento");

    private final String etiqueta;

    TipoTransaccion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
