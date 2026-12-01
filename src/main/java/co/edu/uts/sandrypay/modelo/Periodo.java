package co.edu.uts.sandrypay.modelo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Periodos para calcular promedios de DUTS.
 * Cada constante sabe calcular en qué periodo cae una fecha (POLIMORFISMO en enums).
 * Los semestres académicos UTS: enero-junio (1) y julio-diciembre (2).
 */
public enum Periodo {

    SEMANA("Semana") {
        @Override
        public LocalDate inicioDe(LocalDate fecha) {
            return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }

        @Override
        public LocalDate siguiente(LocalDate inicio) {
            return inicio.plusWeeks(1);
        }
    },
    MES("Mes") {
        @Override
        public LocalDate inicioDe(LocalDate fecha) {
            return fecha.withDayOfMonth(1);
        }

        @Override
        public LocalDate siguiente(LocalDate inicio) {
            return inicio.plusMonths(1);
        }
    },
    SEMESTRE("Semestre") {
        @Override
        public LocalDate inicioDe(LocalDate fecha) {
            int mesInicio = fecha.getMonthValue() <= 6 ? 1 : 7;
            return LocalDate.of(fecha.getYear(), mesInicio, 1);
        }

        @Override
        public LocalDate siguiente(LocalDate inicio) {
            return inicio.plusMonths(6);
        }
    },
    ANIO("Año") {
        @Override
        public LocalDate inicioDe(LocalDate fecha) {
            return fecha.withDayOfYear(1);
        }

        @Override
        public LocalDate siguiente(LocalDate inicio) {
            return inicio.plusYears(1);
        }
    };

    private final String etiqueta;

    Periodo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Primer día del periodo en el que cae la fecha. */
    public abstract LocalDate inicioDe(LocalDate fecha);

    /** Primer día del periodo siguiente. */
    public abstract LocalDate siguiente(LocalDate inicio);

    /** Cuántos periodos hay entre dos fechas, contando ambos extremos (mínimo 1). */
    public long contarPeriodos(LocalDate desde, LocalDate hasta) {
        long cantidad = 0;
        LocalDate actual = inicioDe(desde);
        LocalDate fin = inicioDe(hasta);
        while (!actual.isAfter(fin)) {
            cantidad++;
            actual = siguiente(actual);
        }
        return Math.max(1, cantidad);
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
