package com.oishii;

import com.oishii.config.ConfiguracionCliente;
import com.oishii.controller.vista.AplicacionCliente;
import javafx.application.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OishiiClientApp {

    public static void main(String[] args) {
        System.setProperty("logback.configurationFile", "logback-cliente.xml");

        Logger logger = LoggerFactory.getLogger(OishiiClientApp.class);
        logger.info("Iniciando cliente Oishii...");

        ConfiguracionCliente config = ConfiguracionCliente.cargar();
        logger.info("Configuracion de cliente cargada. Servidor HTTPS: {}", config.getServerUrl());

        Application.launch(AplicacionCliente.class, args);
    }
}
