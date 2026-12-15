package com.oishii;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 *
 * Clase de arranque del servidor.
 */
@SpringBootApplication
public class OishiiServerApp {
    /**
     * Arrancar el servidor
     * 
     * @param args argumentos de la linea de comandos
     */
    public static void main(String[]args){
        SpringApplication.run(OishiiServerApp.class, args);
    }
}
