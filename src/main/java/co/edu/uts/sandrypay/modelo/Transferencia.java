package co.edu.uts.sandrypay.modelo;

import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.ProveedorCuentas;
import co.edu.uts.sandrypay.util.Validador;
import java.math.BigDecimal;

/**
 * Envío de DUTS de una cuenta (origen) a otra (destino).
 * Sobrescribe involucra() porque afecta a DOS cuentas.
 */
public class Transferencia extends Transaccion {

    private final String numeroCuentaDestino;

    public Transferencia(String numeroCuentaOrigen, String numeroCuentaDestino,
                         BigDecimal monto, String descripcion) {
        super(numeroCuentaOrigen, monto, descripcion);
        this.numeroCuentaDestino = Validador.texto(numeroCuentaDestino, "Cuenta destino");
        if (numeroCuentaOrigen.equals(numeroCuentaDestino)) {
            throw new ValidacionException("No puedes enviarte DUTS a ti mismo.");
        }
    }

    @Override
    public TipoTransaccion getTipo() {
        return TipoTransaccion.TRANSFERENCIA;
    }

    @Override
    public void aplicar(ProveedorCuentas cuentas) {
        Cuenta origen = cuentas.obtenerCuenta(getNumeroCuenta());
        Cuenta destino = cuentas.obtenerCuenta(numeroCuentaDestino);
        origen.retirar(getMonto());   // si no hay saldo, falla aquí y no se toca el destino
        destino.depositar(getMonto());
    }

    @Override
    public void revertir(ProveedorCuentas cuentas) {
        Cuenta origen = cuentas.obtenerCuenta(getNumeroCuenta());
        Cuenta destino = cuentas.obtenerCuenta(numeroCuentaDestino);
        destino.retirar(getMonto());
        origen.depositar(getMonto());
    }

    @Override
    public BigDecimal efectoSobre(String numeroCuenta) {
        if (getNumeroCuenta().equals(numeroCuenta)) {
            return getMonto().negate();
        }
        if (numeroCuentaDestino.equals(numeroCuenta)) {
            return getMonto();
        }
        return BigDecimal.ZERO;
    }

    @Override
    public boolean involucra(String numero) {
        return super.involucra(numero) || numeroCuentaDestino.equals(numero);
    }

    public String getNumeroCuentaOrigen() {
        return getNumeroCuenta();
    }

    public String getNumeroCuentaDestino() {
        return numeroCuentaDestino;
    }
}
