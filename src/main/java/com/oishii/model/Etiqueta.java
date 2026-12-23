package com.oishii.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * Etiqueta para clasificar recetas (dieta, categoría, alérgeno o duración).
 * Tiene entidad propia porque varias recetas la reutilizan.
 */
@Entity
@Table(name = "etiqueta")
public class Etiqueta extends EntidadBase {

    /** Nombre de la etiqueta (por ejemplo, "sin gluten"). */
    @Column(nullable = false)
    private String nombre;

    /** Clase de etiqueta, guardada como texto. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEtiqueta tipo;

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected Etiqueta() {
        super();
    }

    /**
     * Crea una etiqueta.
     *
     * @param nombre nombre de la etiqueta
     * @param tipo clase de etiqueta
     */
    public Etiqueta(String nombre, TipoEtiqueta tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }

    /**
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @return la clase de etiqueta
     */
    public TipoEtiqueta getTipo() {
        return tipo;
    }
}
