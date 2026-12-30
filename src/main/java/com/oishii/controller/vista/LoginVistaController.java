package com.oishii.controller.vista;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import com.oishii.controller.vista.conexion.NavegadorVistas;

/**
 * Controlador de la vista de inicio de sesión ({@code login.fxml}).
 */
public class LoginVistaController {

    @FXML
    private AnchorPane panelRaiz;

    @FXML
    private Button botonAlternarTema;

    @FXML
    private TextField campoEmail;

    @FXML
    private PasswordField campoContrasena;

    @FXML
    private Label etiquetaMensaje;

    @FXML
    private Button botonIniciarSesion;

    @FXML
    private void initialize() {
        sincronizarTemaAlAbrir();
    }

    @FXML
    private void alternarTema() {
        boolean oscuroActivo = GestorTemaVista.alternarTema(panelRaiz);
        actualizarTextoBotonTema(oscuroActivo);
    }

    @FXML
    private void iniciarSesion() {
        String email = campoEmail.getText() == null ? "" : campoEmail.getText().trim();
        String contrasena = campoContrasena.getText() == null ? "" : campoContrasena.getText();

        if (email.isEmpty() || contrasena.isEmpty()) {
            mostrarMensaje("Introduce tu correo electrónico y tu contraseña.", "mensaje-aviso");
            return;
        }

        ocultarMensaje();
        NavegadorVistas.getInstancia().mostrar("verificacion");
    }

    @FXML
    private void irARegistro() {
        ocultarMensaje();
        // Pendiente de navegación a registro
    }

    @FXML
    private void irARecuperacion() {
        ocultarMensaje();
        // Pendiente de navegación a recuperación de contraseña
    }

    private void sincronizarTemaAlAbrir() {
        boolean oscuroActivo = GestorTemaVista.isModoOscuroActivo();
        if (oscuroActivo) {
            GestorTemaVista.aplicarTema(panelRaiz);
        }
        actualizarTextoBotonTema(oscuroActivo);
    }

    private void actualizarTextoBotonTema(boolean oscuroActivo) {
        if (botonAlternarTema != null) {
            botonAlternarTema.setText(oscuroActivo ? "Modo claro" : "Modo oscuro");
        }
    }

    private void mostrarMensaje(String texto, String claseEstilo) {
        etiquetaMensaje.getStyleClass().removeAll("mensaje-aviso", "mensaje-error", "mensaje-exito");
        etiquetaMensaje.getStyleClass().add(claseEstilo);
        etiquetaMensaje.setText(texto);
        etiquetaMensaje.setVisible(true);
        etiquetaMensaje.setManaged(true);
    }

    private void ocultarMensaje() {
        etiquetaMensaje.setText("");
        etiquetaMensaje.setVisible(false);
        etiquetaMensaje.setManaged(false);
    }
}