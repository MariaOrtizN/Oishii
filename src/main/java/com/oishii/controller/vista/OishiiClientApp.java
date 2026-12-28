package com.oishii.controller.vista;

import com.oishii.controller.vista.conexion.NavegadorVistas;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicación cliente JavaFX de Oishii.
 */
public class OishiiClientApp extends Application {

    private static final String ARCHIVO_CONFIG = "cliente.properties";
    private final Properties propiedadesCliente = new Properties();

    /**
     * Carga la configuración del cliente y abre la ventana de inicio de sesión con tema claro.
     *
     * @param stage escenario principal creado por JavaFX.
     */
    @Override
    public void start(Stage stage) {
        cargarConfiguracionCliente();
        stage.setTitle("Oishii");
        NavegadorVistas.getInstancia().configurarVentana(stage);
        NavegadorVistas.getInstancia().mostrar("login");
    }

    /**
     * Inicia el ciclo de vida de JavaFX.
     *
     * @param args argumentos de línea de comandos.
     */
    public static void main(String[] args) {
        launch(args);
    }

    private void cargarConfiguracionCliente() {
        Path rutaExterna = Path.of(ARCHIVO_CONFIG);
        if (Files.exists(rutaExterna)) {
            try (InputStream in = Files.newInputStream(rutaExterna)) {
                propiedadesCliente.load(in);
                return;
            } catch (IOException ignored) {
                // Se intenta cargar desde recursos si falla el fichero externo
            }
        }

        try (InputStream in = OishiiClientApp.class.getResourceAsStream("/" + ARCHIVO_CONFIG)) {
            if (in != null) {
                propiedadesCliente.load(in);
            }
        } catch (IOException ignored) {
            // Configuración pendiente de la tarea de conexión con servidor
        }
    }
}
