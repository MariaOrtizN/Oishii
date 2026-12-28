package com.oishii.controller.vista.conexion;

import com.oishii.controller.vista.GestorTemaVista;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Gestiona la navegación entre pantallas JavaFX dentro de la misma ventana,
 * conservando el tema visual activo (claro u oscuro).
 */
public final class NavegadorVistas {

    private static final NavegadorVistas INSTANCIA = new NavegadorVistas();

    private static final Map<String, String> RUTAS_VISTAS = Map.of(
            "login", "/fxml/login.fxml",
            "verificacion", "/fxml/verificacion.fxml"
    );

    private Stage ventana;

    private NavegadorVistas() {
    }

    /**
     * Devuelve la instancia única del navegador de vistas.
     *
     * @return instancia singleton de {@code NavegadorVistas}.
     */
    public static NavegadorVistas getInstancia() {
        return INSTANCIA;
    }

    /**
     * Asocia la ventana principal de JavaFX sobre la que se cargarán las vistas.
     *
     * @param ventana escenario principal ({@link Stage}).
     */
    public void configurarVentana(Stage ventana) {
        this.ventana = ventana;
    }

    /**
     * Cambia la pantalla actual en la misma ventana manteniendo el tema activo.
     *
     * @param vista nombre lógico ({@code "login"}, {@code "verificacion"}) o ruta FXML completa.
     */
    public void mostrar(String vista) {
        if (ventana == null) {
            return;
        }

        String rutaFxml = RUTAS_VISTAS.getOrDefault(vista, vista);
        URL recurso = Objects.requireNonNull(
                NavegadorVistas.class.getResource(rutaFxml),
                "No se encontró la vista FXML: " + rutaFxml
        );

        try {
            Parent raiz = FXMLLoader.load(recurso);
            GestorTemaVista.aplicarTema(raiz);

            if (ventana.getScene() == null) {
                ventana.setScene(new Scene(raiz));
            } else {
                ventana.getScene().setRoot(raiz);
            }

            if (!ventana.isShowing()) {
                ventana.show();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error al cargar la vista: " + rutaFxml, e);
        }
    }
}