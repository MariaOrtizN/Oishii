package com.oishii.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Línea de una receta: un ingrediente con su cantidad y unidad de medida.
 * Une {@link Receta} e {@link Ingrediente} y guarda los datos propios de esa
 * unión. No tiene sentido sin su receta: si esta se borra, sus líneas también.
 */
@Entity
@Table(name = "receta_ingrediente")
public class RecetaIngrediente {

    /** Identificador de la línea, generado por la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Receta a la que pertenece la línea. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    /** Ingrediente de la línea. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;

    /** Cantidad del ingrediente, en la unidad indicada. */
    @Column(nullable = false)
    private double cantidad;

    /** Unidad de medida (por ejemplo, "g", "ml" o "cucharadas"). */
    private String unidad;

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected RecetaIngrediente() {
    }

    /**
     * Crea una línea de receta.
     *
     * @param receta receta a la que pertenece
     * @param ingrediente ingrediente de la línea
     * @param cantidad cantidad del ingrediente
     * @param unidad unidad de medida
     */
    public RecetaIngrediente(Receta receta, Ingrediente ingrediente,
            double cantidad, String unidad) {
        this.receta = receta;
        this.ingrediente = ingrediente;
        this.cantidad = cantidad;
        this.unidad = unidad;
    }

    /**
     * @return el ingrediente de la línea
     */
    public Ingrediente getIngrediente() {
        return ingrediente;
    }

    /**
     * @return la cantidad del ingrediente
     */
    public double getCantidad() {
        return cantidad;
    }

    /**
     * @return la unidad de medida
     */
    public String getUnidad() {
        return unidad;
    }

    /**
     * @return el identificador de la línea
     */
    public Long getId() {
        return id;
    }

    /**
     * @return la receta de la línea
     */
    public Receta getReceta() {
        return receta;
    }
}
