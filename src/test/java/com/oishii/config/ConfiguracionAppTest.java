package com.oishii.config;

import java.time.Duration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 *Pruebas de validación de configuración extenra.
 */
class ConfiguracionAppTest {
      /** Crea una configuración con valores válidos, cambiando solo los que se indican. */
    private ConfiguracionApp crear(String claveBaseDatos, String claveIa, String segundosSesion) {
        return new ConfiguracionApp("data/oishii.db", claveBaseDatos, "claveCertificado",
                segundosSesion, "300", "3",
                "https://api.proveedor-ia.com/v1", claveIa, "modelo", "5",
                "logs", "INFO");
    }

    @Test
    void configuracionValidaSeCargaConSusTipos() {
        ConfiguracionApp configuracion = crear("claveReal", "claveIaReal", "7200");

        assertEquals(Duration.ofHours(2), configuracion.getLimiteInactividad());
        assertEquals(3, configuracion.getMaxIntentosCodigo());
        assertTrue(configuracion.isIaConfigurada());
    }
    
        @Test
    void claveDeEjemploImpideArrancar() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> crear("changeme", "claveIaReal", "7200"));

        assertTrue(error.getMessage().contains("db.password"));
    }

    @Test
    void tiempoNoNumericoSeRechaza() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> crear("claveReal", "claveIaReal", "dos horas"));

        assertTrue(error.getMessage().contains("session.timeout.seconds"));
    }

    @Test
    void sinClaveDeIaSeUsaElRecomendadorLocal() {
        ConfiguracionApp configuracion = crear("claveReal", "tu_api_key_aqui", "7200");

        assertFalse(configuracion.isIaConfigurada());
    }

    @Test
    void elResumenNoMuestraLasClaves() {
        ConfiguracionApp configuracion = crear("claveReal", "claveIaReal", "7200");

        assertFalse(configuracion.toString().contains("claveReal"));
        assertFalse(configuracion.toString().contains("claveIaReal"));
    }
}
