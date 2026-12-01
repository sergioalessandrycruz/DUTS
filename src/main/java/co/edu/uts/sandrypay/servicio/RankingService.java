package co.edu.uts.sandrypay.servicio;

import co.edu.uts.sandrypay.modelo.Estudiante;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Ranking de estudiantes según los DUTS que han ganado participando en eventos.
 * En caso de empate, va primero quien tiene más saldo.
 */
public class RankingService {

    /** Una fila del ranking. */
    public record Posicion(int puesto, Estudiante estudiante, BigDecimal ganadosEnEventos, BigDecimal saldo) {
    }

    private final AutenticacionService autenticacion;
    private final BilleteraService billetera;

    public RankingService(AutenticacionService autenticacion, BilleteraService billetera) {
        this.autenticacion = autenticacion;
        this.billetera = billetera;
    }

    public List<Posicion> ranking() {
        record Fila(Estudiante e, BigDecimal ganados, BigDecimal saldo) {
        }
        List<Fila> filas = new ArrayList<>();
        for (Estudiante e : autenticacion.estudiantes()) {
            if (e.isActivo() && e.getNumeroCuenta() != null) {
                filas.add(new Fila(e, billetera.totalRecompensas(e.getNumeroCuenta()),
                        billetera.cuentaDe(e).getSaldo()));
            }
        }
        filas.sort(Comparator.comparing(Fila::ganados).thenComparing(Fila::saldo).reversed());

        List<Posicion> ranking = new ArrayList<>();
        for (int i = 0; i < filas.size(); i++) {
            Fila f = filas.get(i);
            ranking.add(new Posicion(i + 1, f.e(), f.ganados(), f.saldo()));
        }
        return ranking;
    }

    /** Puesto de un estudiante (0 si no aparece). */
    public int puestoDe(Estudiante estudiante) {
        return ranking().stream()
                .filter(p -> p.estudiante().getId().equals(estudiante.getId()))
                .mapToInt(Posicion::puesto)
                .findFirst()
                .orElse(0);
    }
}
