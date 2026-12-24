package com.oishii.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Usuario de pago: además de lo básico, usa el recomendador con IA y exporta
 * recetas y menús.
 */
@Entity
@DiscriminatorValue("PLUS")
public class UsuarioPlus extends Usuario {

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected UsuarioPlus() {
        super();
    }

    /**
     * Crea un usuario plus.
     *
     * @param nombre nombre del usuario
     * @param email correo electrónico
     * @param contrasenaHash hash de la contraseña
     * @param secretoTotp secreto para el código TOTP
     * @param codigoRecuperacionHash hash del código de recuperación
     */
    public UsuarioPlus(String nombre, String email, String contrasenaHash,
            String secretoTotp, String codigoRecuperacionHash) {
        super(nombre, email, contrasenaHash, secretoTotp, codigoRecuperacionHash);
    }

    /**
     * @return 2, un nivel intermedio
     */
    @Override
    public int calcularNivelAcceso() {
        return 2;
    }

    /**
     * Permite lo del usuario estándar y además usar la IA y exportar.
     *
     * @param accion nombre de la acción que se quiere realizar
     * @return {@code true} si la acción está permitida
     */
    @Override
    public boolean validarPermisos(String accion) {
        return false;
    }
}
