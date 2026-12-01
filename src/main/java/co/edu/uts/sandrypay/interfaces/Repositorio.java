package co.edu.uts.sandrypay.interfaces;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Contrato genérico de persistencia (CRUD).
 * Cualquier forma de guardar datos (JSON, SQLite, memoria...) debe implementarlo,
 * así el resto del sistema no depende de cómo se guardan los datos.
 *
 * @param <T> tipo de entidad que se guarda
 */
public interface Repositorio<T extends Identificable> {

    /** C - Crear: guarda una entidad nueva. */
    void guardar(T entidad);

    /** R - Leer: busca una entidad por su id. */
    Optional<T> buscarPorId(String id);

    /** R - Leer: devuelve todas las entidades. */
    List<T> listar();

    /** U - Actualizar: reemplaza la entidad que tenga el mismo id. */
    void actualizar(T entidad);

    /** D - Eliminar: borra la entidad con ese id. Devuelve true si existía. */
    boolean eliminar(String id);

    /** Búsqueda con filtro. Implementación por defecto usando listar(). */
    default List<T> buscar(Predicate<T> filtro) {
        return listar().stream().filter(filtro).toList();
    }

    /** Indica si existe una entidad con ese id. */
    default boolean existe(String id) {
        return buscarPorId(id).isPresent();
    }
}
