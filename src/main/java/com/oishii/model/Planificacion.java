package com.oishii.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Comida planificada: indica qué receta prepara un usuario en una fecha y en
 * un momento del día concretos.
 */
@Entity
@Table(name = "planificacion")
public class Planificacion extends EntidadBase {

    /** Día en que se planifica la comida. */
    @Column(nullable = false)
    private LocalDate fecha;

    /** Momento del día (desayuno, comida, merienda o cena), guardado como texto. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoComida comida;

    /** Usuario que planifica la comida. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** Receta que se prepara. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected Planificacion() {
        super();
    }

    /**
     * Crea una comida planificada.
     *
     * @param fecha día de la comida
     * @param comida momento del día
     * @param usuario usuario que la planifica
     * @param receta receta que se prepara
     */
    public Planificacion(LocalDate fecha, TipoComida comida, Usuario usuario,
            Receta receta) {
        this.fecha = fecha;
        this.comida = comida;
        this.usuario = usuario;
        this.receta = receta;
    }

    /**
     * @return el día de la comida
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * @return el momento del día
     */
    public TipoComida getComida() {
        return comida;
    }

    /**
     * @return la receta planificada
     */
    public Receta getReceta() {
        return receta;
    }

    /**
     * @return el usuario
     */
    public Usuario getUsuario() {
        return usuario;
    }
}
