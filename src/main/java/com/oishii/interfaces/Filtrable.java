package com.oishii.interfaces;

import java.util.List;

/**
 * Contrato para componentes o servicios capaces de filtrar colecciones de
 * elementos según un criterio determinado.
 *
 * @param <T> tipo de los elementos a filtrar.
 * @param <C> tipo del criterio o filtro aplicado (por ejemplo, texto, categoría
 *            o conjunto de ingredientes/alérgenos).
 */
public interface Filtrable<T, C> {

    /**
     * Filtra una lista de elementos aplicando el criterio indicado.
     *
     * @param elementos lista de origen sobre la que aplicar el filtro; no debe ser {@code null}.
     * @param criterio  criterio de filtrado a aplicar.
     * @return nueva lista con los elementos que cumplen el criterio.
     * @throws IllegalArgumentException si {@code elementos} es {@code null}.
     */
    List<T> filtrar(List<T> elementos, C criterio);
}

