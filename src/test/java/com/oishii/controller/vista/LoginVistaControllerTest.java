package com.oishii.controller.vista;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de interfaz para el controlador de inicio de sesión
 */


@ExtendWith(ApplicationExtension.class)
class LoginVistaControllerTest {

    @Start
    void iniciar(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.show();
    }

    @Test
    void iniciarSesionConCamposVaciosDebeMostrarAviso(FxRobot robot) {
        Label etiquetaMensaje = robot.lookup("#etiquetaMensaje").queryAs(Label.class);
        assertFalse(etiquetaMensaje.isVisible());
        assertFalse(etiquetaMensaje.isManaged());

        robot.clickOn("#botonIniciarSesion");

        assertTrue(etiquetaMensaje.isVisible());
        assertTrue(etiquetaMensaje.isManaged());
        assertFalse(etiquetaMensaje.getText().isBlank());
    }

    @Test
    void iniciarSesionSoloConEmailDebeMostrarAviso(FxRobot robot) {
        TextField campoEmail = robot.lookup("#campoEmail").queryAs(TextField.class);
        Label etiquetaMensaje = robot.lookup("#etiquetaMensaje").queryAs(Label.class);

        robot.clickOn(campoEmail).write("usuario@oishii.com");
        robot.clickOn("#botonIniciarSesion");

        assertTrue(etiquetaMensaje.isVisible());
        assertTrue(etiquetaMensaje.isManaged());
    }

    @Test
    void alternarTemaDebeActualizarEstiloYTextoBoton(FxRobot robot) {
        Button botonTema = robot.lookup("#botonAlternarTema").queryAs(Button.class);
        String textoInicial = botonTema.getText();

        robot.clickOn(botonTema);

        assertNotEquals(textoInicial, botonTema.getText());
        assertTrue(GestorTemaVista.isModoOscuroActivo());

        // Volver a modo claro para no afectar otros tests
        robot.clickOn(botonTema);
        assertFalse(GestorTemaVista.isModoOscuroActivo());
    }

    @Test
    void botonesSecundariosDebenEstarDisponibles(FxRobot robot) {
        assertDoesNotThrow(() -> robot.lookup("Crear cuenta").queryButton());
        assertDoesNotThrow(() -> robot.lookup("Recuperar contraseña").queryButton());
    }
}
