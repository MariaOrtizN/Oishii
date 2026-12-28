package com.oishii.controller.vista;

import com.oishii.config.ConfiguracionCliente;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AplicacionCliente extends Application {

    private static final Logger LOGGER = LoggerFactory.getLogger(AplicacionCliente.class);
    private static final String RUTA_LOGIN_FXML = "/fxml/login.fxml";

    @Override
    public void start(Stage primaryStage) throws Exception {
        ConfiguracionCliente config = ConfiguracionCliente.cargar();
        LOGGER.info("Arrancando interfaz cliente contra {}", config.getServerUrl());

        URL fxmlUrl = getClass().getResource(RUTA_LOGIN_FXML);
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se ha encontrado el recurso FXML: " + RUTA_LOGIN_FXML);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Scene scene = new Scene(root);
        GestorTemaVista.aplicarTema(scene);

        primaryStage.setTitle("Oishii - Acceso");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}

