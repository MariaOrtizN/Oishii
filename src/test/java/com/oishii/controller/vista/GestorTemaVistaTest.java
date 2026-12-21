package com.oishii.controller.vista;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 *Pruebas de validación de configuración extenra.
 */

class GestorTemaVistaTest {

    @AfterEach
    void restaurarTemaPorDefecto() {
        while (GestorTemaVista.isModoOscuroActivo()) {
            GestorTemaVista.alternarTema((Pane) null);
        }
    }

    @Test
    void estadoInicialDebeSerModoClaro() {
        assertFalse(GestorTemaVista.isModoOscuroActivo());
    }

    @Test
    void alternarTemaDebeCambiarEstadoYAplicarCss() {
        StackPane raiz = new StackPane();

        boolean oscuro = GestorTemaVista.alternarTema(raiz);

        assertTrue(oscuro);
        assertTrue(GestorTemaVista.isModoOscuroActivo());
        assertEquals(1, raiz.getStylesheets().size());
        assertTrue(raiz.getStylesheets().get(0).endsWith("/css/oishii-dark.css"));

        boolean claro = GestorTemaVista.alternarTema(raiz);

        assertFalse(claro);
        assertFalse(GestorTemaVista.isModoOscuroActivo());
        assertEquals(1, raiz.getStylesheets().size());
        assertTrue(raiz.getStylesheets().get(0).endsWith("/css/oishii-light.css"));
    }

    @Test
    void aplicarTemaConNulosNoDebeLanzarExcepcion() {
        assertDoesNotThrow(() -> GestorTemaVista.aplicarTema((Parent) null));
        assertDoesNotThrow(() -> GestorTemaVista.aplicarTema((Scene) null));
    }

    @Test
    void aplicarTemaDebeReemplazarHojasPreviasDelNodo() {
        StackPane raiz = new StackPane();
        raiz.getStylesheets().add("data:text/css,");

        GestorTemaVista.aplicarTema(raiz);

        assertEquals(1, raiz.getStylesheets().size());
        assertTrue(raiz.getStylesheets().get(0).endsWith("/css/oishii-light.css"));
    }
}
