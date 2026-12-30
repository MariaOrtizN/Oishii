package com.oishii.controller.vista;

import com.oishii.controller.vista.conexion.NavegadorVistas;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Punto de entrada de la interfaz JavaFX del cliente Oishii.
 * Registra el escenario principal en {@link NavegadorVistas} y muestra la pantalla de acceso.
 */
public class AplicacionCliente extends Application {

    /**
     * Inicializa la ventana principal del cliente y delega la carga del login en {@link NavegadorVistas}.
     *
     * @param primaryStage escenario principal proporcionado por el runtime de JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Oishii - Acceso");

        NavegadorVistas navegador = NavegadorVistas.getInstancia();
        navegador.configurarVentana(primaryStage);
        navegador.mostrar("login");
    }
}
