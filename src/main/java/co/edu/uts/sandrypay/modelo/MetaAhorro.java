package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Meta de ahorro de un estudiante (ej: "Curso de inglés" por 150 DUTS). */
public class MetaAhorro {

    private String nombre;
    private BigDecimal objetivo;
    private final LocalDateTime fechaCreacion;

    public MetaAhorro(String nombre, BigDecimal objetivo) {
        this.nombre = Validador.texto(nombre, "Nombre de la meta");
        this.objetivo = Validador.montoPositivo(objetivo);
        this.fechaCreacion = LocalDateTime.now();
    }

    /** Porcentaje alcanzado (0 a 100) según el saldo actual. */
    public int porcentaje(BigDecimal saldo) {
        if (saldo.compareTo(objetivo) >= 0) {
            return 100;
        }
        return saldo.multiply(BigDecimal.valueOf(100)).divide(objetivo, 0, RoundingMode.DOWN).intValue();
    }

    /** DUTS que faltan para cumplir la meta (cero si ya se cumplió). */
    public BigDecimal faltante(BigDecimal saldo) {
        BigDecimal falta = objetivo.subtract(saldo);
        return falta.signum() > 0 ? falta : BigDecimal.ZERO;
    }

    public boolean cumplida(BigDecimal saldo) {
        return saldo.compareTo(objetivo) >= 0;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getObjetivo() {
        return objetivo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
