package co.edu.uts.sandrypay.persistencia;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Permite guardar y leer en JSON listas de una clase abstracta (por ejemplo Usuario)
 * sin perder el tipo real de cada objeto (Estudiante o Administrador).
 *
 * Al guardar agrega el campo "tipo" con el nombre de la clase; al leer usa ese
 * campo para crear el objeto de la subclase correcta.
 */
public class AdaptadorPolimorfico<T> implements JsonSerializer<T>, JsonDeserializer<T> {

    private static final String CAMPO_TIPO = "tipo";
    private final Map<String, Class<? extends T>> subtipos = new HashMap<>();

    @SafeVarargs
    public AdaptadorPolimorfico(Class<? extends T>... clases) {
        for (Class<? extends T> clase : clases) {
            subtipos.put(clase.getSimpleName(), clase);
        }
    }

    @Override
    public JsonElement serialize(T objeto, Type tipo, JsonSerializationContext contexto) {
        JsonObject json = contexto.serialize(objeto, objeto.getClass()).getAsJsonObject();
        json.addProperty(CAMPO_TIPO, objeto.getClass().getSimpleName());
        return json;
    }

    @Override
    public T deserialize(JsonElement json, Type tipo, JsonDeserializationContext contexto) {
        JsonElement campo = json.getAsJsonObject().get(CAMPO_TIPO);
        if (campo == null) {
            throw new JsonParseException("Falta el campo \"tipo\" en el JSON");
        }
        Class<? extends T> clase = subtipos.get(campo.getAsString());
        if (clase == null) {
            throw new JsonParseException("Tipo desconocido: " + campo.getAsString());
        }
        return contexto.deserialize(json, clase);
    }
}
