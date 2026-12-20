package com.oishii.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Usuario con permisos extra de publicación: puede hacer públicas sus recetas
 * para el resto de usuarios.
 */
@Entity
@DiscriminatorValue("CHEF")
public class ChefCreador extends Usuario {

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected ChefCreador() {
        super();
    }

    /**
     * Crea un chef creador.
     *
     * @param nombre nombre del usuario
     * @param email correo electrónico
     * @param contrasenaHash hash de la contraseña
     * @param secretoTotp secreto para el código TOTP
     * @param codigoRecuperacionHash hash del código de recuperación
     */
    public ChefCreador(String nombre, String email, String contrasenaHash,
            String secretoTotp, String codigoRecuperacionHash) {
        super(nombre, email, contrasenaHash, secretoTotp, codigoRecuperacionHash);
    }

    /**
     * @return 3, el nivel más alto
     */
    @Override
    public int calcularNivelAcceso() {
        return 3;
    }

    /**
     * Permisos del chef creador.
     *
     * @param accion nombre de la acción que se quiere realizar
     * @return {@code true} si la acción está permitida
     */
    @Override
    public boolean validarPermisos(String accion) {
        return false;
    }

    /**
     * Hace pública una receta para que la vean el resto de usuarios.
     *
     * @param receta receta que se publica
     */
    public void publicarReceta(Receta receta) {
        receta.setPublica(true);
    }
}
