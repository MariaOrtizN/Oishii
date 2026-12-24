package com.oishii.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Usuario con el perfil básico: consulta recetas, crea las suyas privadas y
 * planifica sus menús.
 */
@Entity
@DiscriminatorValue("ESTANDAR")
public class UsuarioEstandar extends Usuario {

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected UsuarioEstandar() {
        super();
    }

    /**
     * Crea un usuario estándar.
     *
     * @param nombre nombre del usuario
     * @param email correo electrónico
     * @param contrasenaHash hash de la contraseña
     * @param secretoTotp secreto para el código TOTP
     * @param codigoRecuperacionHash hash del código de recuperación
     */
    public UsuarioEstandar(String nombre, String email, String contrasenaHash,
            String secretoTotp, String codigoRecuperacionHash) {
        super(nombre, email, contrasenaHash, secretoTotp, codigoRecuperacionHash);
    }

    /**
     * @return 1, el nivel más bajo
     */
    @Override
    public int calcularNivelAcceso() {
        return 1;
    }

    /**
     * Permite ver recetas, crear recetas propias y planificar menús.
     *
     * @param accion nombre de la acción que se quiere realizar
     * @return {@code true} si la acción está permitida
     */
    @Override
    public boolean validarPermisos(String accion) {
        return false;
    }
}
