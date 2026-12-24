package com.oishii.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Superclase abstracta de los usuarios de Oishii.
 * <p>
 * Toda la jerarquía se guarda en una sola tabla {@code usuario}; la columna
 * {@code tipo} indica el rol de cada fila (estándar, plus o chef creador).
 * Los atributos son {@code protected} para que las subclases los usen
 * directamente.
 */
@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Usuario extends EntidadBase {

    /** Nombre del usuario. */
    @Column(nullable = false)
    protected String nombre;

    /** Correo electrónico, único: se usa para iniciar sesión. */
    @Column(nullable = false, unique = true)
    protected String email;

    /** Hash Argon2 de la contraseña. Nunca se guarda en vacio. */
    @Column(name = "contrasena_hash", nullable = false)
    protected String contrasenaHash;

    /** Secreto TOTP para la verificación en dos pasos. */
    @Column(name = "secreto_totp")
    protected String secretoTotp;

    /** Hash Argon2 del código de un solo uso para recuperar la contraseña. */
    @Column(name = "codigo_recuperacion_hash")
    protected String codigoRecuperacionHash;

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected Usuario() {
    }

    /**
     * Crea un usuario con todos sus datos.
     *
     * @param nombre nombre del usuario
     * @param email correo electrónico
     * @param contrasenaHash hash de la contraseña
     * @param secretoTotp secreto para el código TOTP
     * @param codigoRecuperacionHash hash del código de recuperación
     */
    protected Usuario(String nombre, String email, String contrasenaHash,
            String secretoTotp, String codigoRecuperacionHash) {
        this.nombre = nombre;
        this.email = email;
        this.contrasenaHash = contrasenaHash;
        this.secretoTotp = secretoTotp;
        this.codigoRecuperacionHash = codigoRecuperacionHash;
    }

    /**
     * Calcula el nivel de acceso según el rol del usuario.
     * Cada subclase devuelve el suyo.
     *
     * @return el nivel de acceso (a mayor número, más permisos)
     */
    public abstract int calcularNivelAcceso();

    /**
     * Indica si el usuario puede realizar una acción. Por defecto no tiene
     * ningún permiso; las subclases lo sobrescriben con los de su rol.
     *
     * @param accion nombre de la acción que se quiere realizar
     * @return {@code true} si la acción está permitida
     */
    public boolean validarPermisos(String accion) {
        return false;
    }

    /**
     * Texto con los datos públicos del usuario. No incluye el hash de la
     * contraseña ni los secretos, para que no acaben en los logs.
     *
     * @return una descripción corta del usuario
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id
                + ", nombre=" + nombre + ", email=" + email + "}";
    }

    /**
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @return el correo electrónico
     */
    public String getEmail() {
        return email;
    }

    /**
     * @return el hash de la contraseña
     */
    public String getContrasenaHash() {
        return contrasenaHash;
    }

    /**
     * @return el secreto TOTP
     */
    public String getSecretoTotp() {
        return secretoTotp;
    }

    /**
     * @return el hash del código de recuperación
     */
    public String getCodigoRecuperacionHash() {
        return codigoRecuperacionHash;
    }
}
