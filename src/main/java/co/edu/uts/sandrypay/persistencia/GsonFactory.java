package co.edu.uts.sandrypay.persistencia;

import co.edu.uts.sandrypay.modelo.Administrador;
import co.edu.uts.sandrypay.modelo.Deposito;
import co.edu.uts.sandrypay.modelo.Estudiante;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.EventoGeneral;
import co.edu.uts.sandrypay.modelo.RecompensaEvento;
import co.edu.uts.sandrypay.modelo.Retiro;
import co.edu.uts.sandrypay.modelo.Transaccion;
import co.edu.uts.sandrypay.modelo.Transferencia;
import co.edu.uts.sandrypay.modelo.Usuario;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Function;

/**
 * Crea el objeto Gson configurado para Sandry Pay:
 * fechas en formato ISO y soporte para las jerarquías de clases (herencia).
 */
public final class GsonFactory {

    private GsonFactory() {
    }

    public static Gson crear() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, adaptadorTexto(LocalDateTime::parse))
                .registerTypeAdapter(LocalDate.class, adaptadorTexto(LocalDate::parse))
                .registerTypeAdapter(Usuario.class,
                        new AdaptadorPolimorfico<Usuario>(Estudiante.class, Administrador.class))
                .registerTypeAdapter(Transaccion.class,
                        new AdaptadorPolimorfico<Transaccion>(Deposito.class, Retiro.class,
                                Transferencia.class, RecompensaEvento.class))
                .registerTypeAdapter(Evento.class,
                        new AdaptadorPolimorfico<Evento>(EventoGeneral.class, EventoConDUTS.class))
                .create();
    }

    /** Guarda un valor como texto usando toString() y lo lee con la función dada. */
    private static <T> TypeAdapter<T> adaptadorTexto(Function<String, T> lector) {
        return new TypeAdapter<T>() {
            @Override
            public void write(JsonWriter salida, T valor) throws IOException {
                if (valor == null) {
                    salida.nullValue();
                } else {
                    salida.value(valor.toString());
                }
            }

            @Override
            public T read(JsonReader entrada) throws IOException {
                if (entrada.peek() == JsonToken.NULL) {
                    entrada.nextNull();
                    return null;
                }
                return lector.apply(entrada.nextString());
            }
        }.nullSafe();
    }
}
