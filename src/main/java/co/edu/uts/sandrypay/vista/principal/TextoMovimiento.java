package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.modelo.RecompensaEvento;
import co.edu.uts.sandrypay.modelo.Retiro;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.servicio.AutenticacionService;

/** Textos para mostrar los movimientos en tablas y comprobantes. */
final class TextoMovimiento {

    private TextoMovimiento() {
    }

    /** Desde el punto de vista de una cuenta: "Para Andrés...", "De María...", "Evento", etc. */
    static String detalle(Transaccion t, String numeroCuenta, AutenticacionService auth) {
        if (t instanceof Transferencia tr) {
            boolean salida = tr.getNumeroCuentaOrigen().equals(numeroCuenta);
            String otra = salida ? tr.getNumeroCuentaDestino() : tr.getNumeroCuentaOrigen();
            return (salida ? "Para " : "De ") + auth.nombreDeCuenta(otra);
        }
        if (t instanceof RecompensaEvento) {
            return "Evento UTS";
        }
        if (t instanceof Retiro) {
            return "Pago con DUTS";
        }
        return "Bienestar UTS";
    }

    /** Para el administrador: quién participa en el movimiento. */
    static String participantes(Transaccion t, AutenticacionService auth) {
        if (t instanceof Transferencia tr) {
            return primerNombre(auth.nombreDeCuenta(tr.getNumeroCuentaOrigen())) + " → "
                    + primerNombre(auth.nombreDeCuenta(tr.getNumeroCuentaDestino()));
        }
        return auth.nombreDeCuenta(t.getNumeroCuenta());
    }

    /** Cuentas involucradas: "SP-1001" o "SP-1001 → SP-1002". */
    static String cuentas(Transaccion t) {
        if (t instanceof Transferencia tr) {
            return tr.getNumeroCuentaOrigen() + " → " + tr.getNumeroCuentaDestino();
        }
        return t.getNumeroCuenta();
    }

    private static String primerNombre(String nombreCompleto) {
        String[] partes = nombreCompleto.split(" ");
        return partes.length > 1 ? partes[0] + " " + partes[1] : nombreCompleto;
    }
}
