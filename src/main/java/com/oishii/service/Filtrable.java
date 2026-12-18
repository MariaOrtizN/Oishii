package com.oishii.service;

import java.util.List;

/**
 * Contrato para servicios que aplican filtros encadenables sobre colecciones.
 *
 * <p>TODO: fijar el tipo de alérgeno a {@code Etiqueta} cuando entre el paquete
 * definitivo del modelo.</p>
 *
 * @param <T> tipo de elemento a filtrar
 * @param <E> tipo que representa el criterio de alérgeno
 */
public interface Filtrable<T, E> {

    /**
     * Filtra los elementos según los ingredientes indicados.
     *
     * @param elementos lista base a filtrar
     * @param ingredientes nombres de ingredientes buscados
     * @return lista filtrada por ingredientes
     */
    List<T> filtrarPorIngredientes(List<T> elementos, List<String> ingredientes);

    /**
     * Excluye de la lista los elementos asociados a los alérgenos indicados.
     *
     * @param elementos lista base a filtrar
     * @param alergenos elementos o etiquetas de alérgeno a excluir
     * @return lista resultante tras excluir alérgenos
     */
    List<T> excluirAlergenos(List<T> elementos, List<E> alergenos);
}
