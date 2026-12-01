package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.interfaces.ProveedorCuentas;
import java.math.BigDecimal;

/** Salida de DUTS de una cuenta (por ejemplo, un pago en la cafetería). */
public class Retiro extends Transaccion {

    public Retiro(String numeroCuenta, BigDecimal monto, String descripcion) {
        super(numeroCuenta, monto, descripcion);
    }

    @Override
    public TipoTransaccion getTipo() {
        return TipoTransaccion.RETIRO;
    }

    @Override
    public void aplicar(ProveedorCuentas cuentas) {
        cuentas.obtenerCuenta(getNumeroCuenta()).retirar(getMonto());
    }

    @Override
    public void revertir(ProveedorCuentas cuentas) {
        cuentas.obtenerCuenta(getNumeroCuenta()).depositar(getMonto());
    }

    @Override
    public BigDecimal efectoSobre(String numeroCuenta) {
        return involucra(numeroCuenta) ? getMonto().negate() : BigDecimal.ZERO;
    }
}
