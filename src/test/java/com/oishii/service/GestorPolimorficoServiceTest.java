package com.oishii.service;

import com.oishii.model.Usuario;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GestorPolimorficoServiceTest {

    private GestorPolimorficoService service;

    @BeforeEach
    void setUp() {
        // TODO: adaptar constructor si GestorPolimorficoService requiere dependencias tras mergear #27
        service = new GestorPolimorficoService();
    }

    @Test
    @DisplayName("calcularNivelesAcceso con lista vacía devuelve mapa vacío")
    void calcularNivelesAcceso_listaVacia_devuelveVacio() {
        Map<Usuario, Integer> niveles = service.calcularNivelesAcceso(Collections.emptyList());
        assertNotNull(niveles);
        assertTrue(niveles.isEmpty());
    }

    @Test
    @DisplayName("filtrarConPermiso con lista vacía devuelve lista vacía")
    void filtrarConPermiso_listaVacia_devuelveVacio() {
        List<Usuario> filtrados = service.filtrarConPermiso(Collections.emptyList(), "LEER");
        assertNotNull(filtrados);
        assertTrue(filtrados.isEmpty());
    }

    @Test
    @DisplayName("calcularNivelesAcceso con null lanza excepción controlada o devuelve vacío según contrato")
    void calcularNivelesAcceso_null_controlado() {
        assertThrows(Exception.class, () -> service.calcularNivelesAcceso(null));
    }

    // TODO tras mergear #27:
    // - Añadir subclases reales de Usuario (estándar / plus / chef) y comprobar 1, 2, 3.
    // - Añadir caso con elementos null dentro de la lista.
    // - Actualizar firma de acción si se sustituye String por enum en issue aparte.
}
