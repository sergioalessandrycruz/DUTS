package co.edu.uts.sandrypay.interfaces;

import co.edu.uts.sandrypay.modelo.Cuenta;

/**
 * Contrato que usan las transacciones para encontrar las cuentas
 * sobre las que deben aplicarse.
 */
public interface ProveedorCuentas {

    /**
     * Devuelve la cuenta con ese número.
     *
     * @throws co.edu.uts.sandrypay.excepciones.ValidacionException si no existe
     */
    Cuenta obtenerCuenta(String numeroCuenta);
}
