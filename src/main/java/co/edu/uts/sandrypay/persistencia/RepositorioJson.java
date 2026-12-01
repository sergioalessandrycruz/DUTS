package co.edu.uts.sandrypay.persistencia;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.interfaces.Identificable;
import co.edu.uts.sandrypay.interfaces.Repositorio;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * PERSISTENCIA: implementación de Repositorio que guarda las entidades en un archivo JSON.
 *
 * Mantiene los datos en memoria (para que sea rápido) y reescribe el archivo
 * cada vez que algo cambia, así nada se pierde al cerrar el programa.
 *
 * @param <T> tipo de entidad
 */
public class RepositorioJson<T extends Identificable> implements Repositorio<T> {

    private final Path archivo;
    private final Type tipoLista;
    private final Gson gson;
    private final Map<String, T> datos = new LinkedHashMap<>();

    /**
     * @param archivo   ruta del archivo .json
     * @param tipoLista tipo de la lista, por ejemplo {@code new TypeToken<List<Usuario>>(){}.getType()}
     */
    public RepositorioJson(Path archivo, Type tipoLista) {
        this.archivo = archivo;
        this.tipoLista = tipoLista;
        this.gson = GsonFactory.crear();
        cargar();
    }

    private void cargar() {
        if (!Files.exists(archivo)) {
            return;
        }
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            List<T> lista = gson.fromJson(lector, tipoLista);
            if (lista != null) {
                for (T entidad : lista) {
                    datos.put(entidad.getId(), entidad);
                }
            }
        } catch (IOException | JsonParseException e) {
            throw new SandryPayException("No se pudo leer el archivo " + archivo.getFileName(), e);
        }
    }

    /** Escribe primero en un archivo temporal y luego lo reemplaza, para no dañar los datos si algo falla. */
    private void escribir() {
        try {
            Path carpeta = archivo.toAbsolutePath().getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }
            Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
            try (Writer escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                gson.toJson(new ArrayList<>(datos.values()), tipoLista, escritor);
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SandryPayException("No se pudo guardar el archivo " + archivo.getFileName(), e);
        }
    }

    @Override
    public void guardar(T entidad) {
        if (datos.containsKey(entidad.getId())) {
            throw new ValidacionException("Ya existe un registro con id " + entidad.getId());
        }
        datos.put(entidad.getId(), entidad);
        escribir();
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public List<T> listar() {
        return List.copyOf(datos.values());
    }

    @Override
    public void actualizar(T entidad) {
        if (!datos.containsKey(entidad.getId())) {
            throw new ValidacionException("No existe un registro con id " + entidad.getId());
        }
        datos.put(entidad.getId(), entidad);
        escribir();
    }

    @Override
    public boolean eliminar(String id) {
        boolean existia = datos.remove(id) != null;
        if (existia) {
            escribir();
        }
        return existia;
    }

    public Path getArchivo() {
        return archivo;
    }
}
