package com.oishii.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import org.hibernate.Hibernate;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Superclase abstracta de las entidades persistentes de Oishii.
 * Reúne los atributos comunes: identificador, fecha de creación y el
 * indicador de borrado lógico ({@code activo}).
 * <p>
 * Los atributos son {@code protected} para que las subclases los usen
 * directamente sin romper la encapsulación hacia el exterior.
 */
@MappedSuperclass
public abstract class EntidadBase {

    /** Identificador generado por la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    /** Momento en que se creó el registro. Hibernate lo rellena al guardarlo. */
    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    protected LocalDateTime fechaCreacion;

    /** Borrado lógico: {@code false} significa que el registro está desactivado. */
    @Column(nullable = false)
    protected boolean activo = true;

    /**
     * El nombre {@code isActivo()} lo necesita Spring Data para
     * encontrar el campo en consultas como {@code findByActivoTrue()}.
     *
     * @return {@code true} si el registro está activo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * @param activo {@code false} para desactivar (borrado lógico) el registro
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Dos entidades son iguales si son de la misma clase y tienen el mismo
     * identificador. Una entidad aún sin guardar solo es igual a sí misma.
     *
     * @param o objeto a comparar
     * @return {@code true} si representan el mismo registro
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) {
            return false;
        }
        EntidadBase otra = (EntidadBase) o;
        return id != null && id.equals(otra.id);
    }

    /**
     * Se basa solo en la clase para que el valor no cambie cuando la
     * entidad recibe su identificador al guardarse.
     *
     * @return el código hash de la clase real de la entidad
     */
    @Override
    public final int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

    /**
     * @return el identificador, o {@code null} si no se ha guardado
     */
    public Long getId() {
        return id;
    }

    /**
     * @return la fecha de creación
     */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
