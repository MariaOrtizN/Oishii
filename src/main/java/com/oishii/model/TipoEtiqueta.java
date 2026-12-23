package com.oishii.model;

/**
 * Clases de etiquetas con las que se clasifican las recetas.
 */
public enum TipoEtiqueta {

    /** Tipo de dieta (vegana, sin gluten...). */
    DIETA,

    /** Categoría de la receta (postre, ensalada...). */
    CATEGORIA,

    /** Alérgeno que contiene la receta. */
    ALERGENO,

    /** Duración de la preparación (rápida, larga...). */
    DURACION
}
