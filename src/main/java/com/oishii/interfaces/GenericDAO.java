package com.oishii.interfaces;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acceso a datos (DAO) para operaciones CRUD básicas
 * sobre entidades persistentes.
 *
 * @param <T>  tipo de la entidad gestionada.
 * @param <ID> tipo del identificador único de la entidad.
 */
public interface GenericDAO<T, ID> {

    /**
     * Guarda una nueva entidad o actualiza una existente.
     *
     * @param entidad instancia de la entidad a persistir; no debe ser {@code null}.
     * @return la entidad guardada con su estado o identificador actualizado.
     * @throws IllegalArgumentException si {@code entidad} es {@code null}.
     */
    T guardar(T entidad);

    /**
     * Busca una entidad por su identificador único.
     *
     * @param id identificador de la entidad; no debe ser {@code null}.
     * @return un {@link Optional} con la entidad si existe, o vacío en caso contrario.
     * @throws IllegalArgumentException si {@code id} es {@code null}.
     */
    Optional<T> buscarPorId(ID id);

    /**
     * Recupera todas las entidades disponibles.
     *
     * @return lista con las entidades encontradas (vacía si no hay registros).
     */
    List<T> buscarTodos();

    /**
     * Elimina una entidad a partir de su identificador único.
     *
     * @param id identificador de la entidad a eliminar; no debe ser {@code null}.
     * @return {@code true} si se eliminó algún registro, {@code false} si no existía.
     * @throws IllegalArgumentException si {@code id} es {@code null}.
     */
    boolean eliminarPorId(ID id);
}
