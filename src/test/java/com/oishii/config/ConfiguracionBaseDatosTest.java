package com.oishii.config;

import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas del cifrado de BD con SQLCipher
 */
public class ConfiguracionBaseDatosTest {

    /**
     * Carpeta temporal que JUnit crea para cada test y borra al terminar.
     */
    @TempDir
    Path carpeta;

    /**
     * Abre la base de datos de la ruta indicada con la clave indicada.
     */
    private HikariDataSource abrir(Path ruta, String clave) throws IOException {
        ConfiguracionApp configuracion = new ConfiguracionApp(ruta.toString(), clave,
                "claveCertificado", "7200", "300", "3", "https://api.proveedor-ia.com/v1",
                "claveIa", "modelo", "5", "logs", "INFO");

        return (HikariDataSource) new ConfiguracionBaseDatos().dataSource(configuracion);
    }

    /**
     * Crea una base de datos cifrada con una tabla y dato de prueba.
     */
    private Path crearBaseDatosDePrueba() throws Exception {
        Path ruta = carpeta.resolve("prueba.db");
        try (HikariDataSource dataSource = abrir(ruta, "claveCorrecta"); Connection conexion = dataSource.getConnection(); Statement sentencia = conexion.createStatement()) {
            sentencia.execute("CREATE TABLE prueba (texto TEXT)");
            sentencia.execute("INSERT INTO prueba VALUES ('hola')");
        }
        return ruta;
    }

    @Test
    void conClaveCorrectaSeLeenDatos() throws Exception {
        Path ruta = crearBaseDatosDePrueba();

        try (HikariDataSource dataSource = abrir(ruta, "claveCorrecta"); Connection conexion = dataSource.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery("SELECT texto FROM prueba")) {

            resultado.next();
            assertEquals("hola", resultado.getString("texto"));
        }
    }

    @Test
    void conOtraClaveNoAbre() throws Exception {
        Path ruta = crearBaseDatosDePrueba();

        assertThrows(Exception.class, () -> {
            try (HikariDataSource dataSource = abrir(ruta, "claveIncorrecta"); Connection conexion = dataSource.getConnection(); Statement sentencia = conexion.createStatement()) {
                sentencia.executeQuery("SELECT texto FROM prueba");
            }
        });
    }

    @Test
    void elArchivoNoSeGuardaEnTextoPlano() throws Exception {
        Path ruta = crearBaseDatosDePrueba();
        byte[] contenido = Files.readAllBytes(ruta);
        assertTrue(contenido.length >= 15, "El archivo de la BD está casi vacío");
        String inicio = new String(contenido, 0, 15, StandardCharsets.US_ASCII);
        assertFalse(inicio.equals("SQLite format 3"));
    }
}
