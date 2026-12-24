package com.oishii.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Ingrediente que se puede usar en las recetas. Se guarda una sola vez y
 * varias recetas lo reutilizan a través de {@link RecetaIngrediente}.
 */
@Entity
@Table(name = "ingrediente")
public class Ingrediente extends EntidadBase {

    /** Nombre del ingrediente, único (por ejemplo, "tomate"). */
    @Column(nullable = false, unique = true)
    private String nombre;

    /** Categoría del ingrediente (por ejemplo, "verdura"). */
    private String categoria;

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected Ingrediente() {
        super();
    }

    /**
     * Crea un ingrediente.
     *
     * @param nombre nombre del ingrediente
     * @param categoria categoría a la que pertenece
     */
    public Ingrediente(String nombre, String categoria) {
        this.nombre = nombre;
        this.categoria = categoria;
    }

    /**
     * @return el nombre del ingrediente
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @return la categoría
     */
    public String getCategoria() {
        return categoria;
    }
}
