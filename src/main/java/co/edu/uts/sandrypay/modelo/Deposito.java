package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.interfaces.ProveedorCuentas;
import java.math.BigDecimal;

/** Entrada de DUTS a una cuenta (por ejemplo, una carga hecha por el administrador). */
public class Deposito extends Transaccion {

    public Deposito(String numeroCuenta, BigDecimal monto, String descripcion) {
        super(numeroCuenta, monto, descripcion);
    }

    @Override
    public TipoTransaccion getTipo() {
        return TipoTransaccion.DEPOSITO;
    }

    @Override
    public void aplicar(ProveedorCuentas cuentas) {
        cuentas.obtenerCuenta(getNumeroCuenta()).depositar(getMonto());
    }

    @Override
    public void revertir(ProveedorCuentas cuentas) {
        cuentas.obtenerCuenta(getNumeroCuenta()).retirar(getMonto());
    }

    @Override
    public BigDecimal efectoSobre(String numeroCuenta) {
        return involucra(numeroCuenta) ? getMonto() : BigDecimal.ZERO;
    }
}
