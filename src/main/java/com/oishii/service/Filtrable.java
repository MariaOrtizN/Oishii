package com.oishii.service;

import com.oishii.model.Etiqueta;
import java.util.List;

/**
 * Contrato para servicios que aplican filtros encadenables sobre colecciones.
 *
 * @param <T> tipo de elemento a filtrar
 */
public interface Filtrable<T> {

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
     * @param alergenos etiquetas de alérgeno a excluir
     * @return lista resultante tras excluir alérgenos
     */
    List<T> excluirAlergenos(List<T> elementos, List<Etiqueta> alergenos);
}