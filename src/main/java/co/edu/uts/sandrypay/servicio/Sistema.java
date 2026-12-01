package co.edu.uts.sandrypay.servicio;

import co.edu.uts.sandrypay.interfaces.Repositorio;
import co.edu.uts.sandrypay.modelo.Cuenta;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Usuario;
import co.edu.uts.sandrypay.persistencia.RepositorioJson;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.List;

/**
 * Punto central de la aplicación: crea los repositorios (archivos JSON)
 * y los servicios, y se los entrega a las ventanas.
 *
 * Los servicios reciben la INTERFAZ Repositorio, no RepositorioJson:
 * si mañana se cambia a SQLite, solo hay que cambiar esta clase.
 */
public class Sistema {

    private final Repositorio<Usuario> usuarios;
    private final Repositorio<Cuenta> cuentas;
    private final Repositorio<Transaccion> transacciones;
    private final Repositorio<Evento> eventos;

    private final BilleteraService billetera;
    private final AutenticacionService autenticacion;
    private final EventoService eventoService;
    private final RankingService rankingService;

    public Sistema(Path carpetaDatos) {
        usuarios = new RepositorioJson<>(carpetaDatos.resolve("usuarios.json"),
                new TypeToken<List<Usuario>>() { }.getType());
        cuentas = new RepositorioJson<>(carpetaDatos.resolve("cuentas.json"),
                new TypeToken<List<Cuenta>>() { }.getType());
        transacciones = new RepositorioJson<>(carpetaDatos.resolve("transacciones.json"),
                new TypeToken<List<Transaccion>>() { }.getType());
        eventos = new RepositorioJson<>(carpetaDatos.resolve("eventos.json"),
                new TypeToken<List<Evento>>() { }.getType());

        billetera = new BilleteraService(cuentas, transacciones);
        autenticacion = new AutenticacionService(usuarios, billetera);
        eventoService = new EventoService(eventos, billetera);
        rankingService = new RankingService(autenticacion, billetera);
    }

    public RankingService getRanking() {
        return rankingService;
    }

    public boolean sinDatos() {
        return usuarios.listar().isEmpty();
    }

    public Repositorio<Usuario> getUsuarios() {
        return usuarios;
    }

    public BilleteraService getBilletera() {
        return billetera;
    }

    public AutenticacionService getAutenticacion() {
        return autenticacion;
    }

    public EventoService getEventos() {
        return eventoService;
    }
}
