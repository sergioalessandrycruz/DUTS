package co.edu.uts.sandrypay.interfaces;

import co.edu.uts.sandrypay.modelo.Periodo;
import java.math.BigDecimal;

/**
 * Contrato para quien puede calcular promedios de DUTS por periodo
 * (semana, mes, semestre, año).
 */
public interface Reportable {

    /** Promedio de DUTS que entran a la cuenta por cada periodo. */
    BigDecimal promedioIngresos(String numeroCuenta, Periodo periodo);

    /** Promedio de DUTS que salen de la cuenta por cada periodo. */
    BigDecimal promedioGastos(String numeroCuenta, Periodo periodo);
}
