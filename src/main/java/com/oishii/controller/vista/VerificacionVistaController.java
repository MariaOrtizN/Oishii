package com.oishii.controller.vista;

import com.oishii.controller.vista.conexion.NavegadorVistas;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;

/**
 * Controlador de la vista de verificación en dos pasos ({@code verificacion.fxml}).
 */
public class VerificacionVistaController {

    @FXML
    private AnchorPane panelRaiz;

    @FXML
    private Button botonAlternarTema;

    @FXML
    private TextField campoCodigo;

    @FXML
    private Label etiquetaMensaje;

    @FXML
    private Button botonVerificar;

    @FXML
    private Button botonVolver;

    @FXML
    private void initialize() {
        sincronizarTemaAlAbrir();
    }

    @FXML
    private void alternarTema() {
        boolean oscuroActivo = GestorTemaVista.alternarTema(panelRaiz);
        actualizarTextoBotonTema(oscuroActivo);
    }

    /**
     * Valida que el código introducido tenga exactamente 6 dígitos numéricos.
     * Si no cumple el formato, muestra un aviso; si es válido, queda listo para enviarse al servidor.
     */
    @FXML
    public void verificar() {
        String codigo = campoCodigo.getText() == null ? "" : campoCodigo.getText().trim();

        if (!codigo.matches("\\d{6}")) {
            mostrarMensaje("Introduce un código válido de 6 números.", "mensaje-aviso");
            return;
        }

        ocultarMensaje();
        // TODO: conectar con ClienteServidor (/auth/verificar) cuando esté listo el login del servidor
    }

    /**
     * Vuelve a la pantalla de inicio de sesión.
     */
    @FXML
    public void volver() {
        ocultarMensaje();
        NavegadorVistas.getInstancia().mostrar("login");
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