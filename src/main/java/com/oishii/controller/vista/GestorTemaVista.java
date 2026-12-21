package com.oishii.controller.vista;

import java.net.URL;
import java.util.Objects;
import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * Gestiona el tema visual activo de la interfaz JavaFX (claro u oscuro)
 * para mantener coherencia entre las distintas pantallas del cliente.
 */
public final class GestorTemaVista {

    private static final String RUTA_TEMA_CLARO = "/css/oishii-light.css";
    private static final String RUTA_TEMA_OSCURO = "/css/oishii-dark.css";

    private static boolean modoOscuroActivo = false;

    private GestorTemaVista() {
    }

    /**
     * Indica si el tema oscuro está activo actualmente.
     *
     * @return {@code true} si el tema oscuro está activo; {@code false} si está activo el claro.
     */
    public static boolean isModoOscuroActivo() {
        return modoOscuroActivo;
    }

    /**
     * Alterna entre el tema claro y el tema oscuro y lo aplica al nodo raíz indicado.
     *
     * @param raiz nodo raíz de la vista sobre la que actualizar la hoja de estilos.
     * @return {@code true} si tras el cambio queda activo el modo oscuro.
     */
    public static boolean alternarTema(Parent raiz) {
        modoOscuroActivo = !modoOscuroActivo;
        aplicarTema(raiz);
        return modoOscuroActivo;
    }

    /**
     * Aplica el tema activo actualmente al nodo raíz indicado.
     *
     * @param raiz nodo raíz de la vista.
     */
    public static void aplicarTema(Parent raiz) {
        if (raiz == null) {
            return;
        }
        String rutaActiva = modoOscuroActivo ? RUTA_TEMA_OSCURO : RUTA_TEMA_CLARO;
        URL recursoCss = Objects.requireNonNull(
                GestorTemaVista.class.getResource(rutaActiva),
                "No se encontró la hoja de estilos: " + rutaActiva
        );

        raiz.getStylesheets().clear();
        raiz.getStylesheets().add(recursoCss.toExternalForm());
    }

    /**
     * Aplica el tema activo actualmente a una {@link Scene}.
     *
     * @param escena escena de JavaFX.
     */
    public static void aplicarTema(Scene escena) {
        if (escena != null && escena.getRoot() != null) {
            aplicarTema(escena.getRoot());
        }
    }
}

