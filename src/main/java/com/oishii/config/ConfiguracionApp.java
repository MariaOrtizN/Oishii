package com.oishii.config;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

/**
 * Configuración externa del servidor de Oishii. Lee los parámetros de
 * {@code config.properties} o de variables de entorno. Los valida cuando
 * arranda y los ofrece al resto de la aplicación pero convertidos a su tipo. Si
 * faltase algún parámetro obligatorio/valor no válido el servidor no arrancará
 * y mostrará que se debe corregir.
 *
 */
@Component
public class ConfiguracionApp {

    private static final Logger LOG = LoggerFactory.getLogger(ConfiguracionApp.class);
    private final Path rutaBaseDatos;
    private final String claveBaseDatos;
    private final Duration limiteInactividad;
    private final Duration limiteVerificacion;
    private final int maxIntentosCodigo;
    private final boolean iaConfigurada;
    private final String urlIa;
    private final String claveIa;
    private final String modeloIa;
    private final Duration tiempoMaximoIa;
    private final Path carpetaLogs;
    private final String nivelLog;

    /**
     * Leer los parámetros de la configuración y los valida. lanza 
     * 
     * @throws IllegalStateException si algún parametro no es válido o falta.
     */
    public ConfiguracionApp(
            @Value("${db.path:}") String rutaBaseDatos,
            @Value("${db.password:}") String claveBaseDatos,
            @Value("${server.ssl.keystore.password:}") String claveCertificado,
            @Value("${session.timeout.seconds:}") String segundosInactividad,
            @Value("${session.verification.seconds:}") String segundosVerificacion,
            @Value("${session.max.code.attempts:}") String intentosCodigo,
            @Value("${ai.api.url:}") String urlIa,
            @Value("${ai.api.key:}") String claveIa,
            @Value("${ai.model:}") String modeloIa,
            @Value("${ai.timeout.seconds:}") String segundosIa,
            @Value("${log.dir:logs}") String carpetaLogs,
            @Value("${log.level:INFO}") String nivelLog) {

        List<String> errores = new ArrayList<>();

        //Parámetros que son obligatorios
        this.rutaBaseDatos = ruta("db.path", rutaBaseDatos, errores);
        this.claveBaseDatos = secreto("db.password", claveBaseDatos, errores);
        secreto("server.ssl.keystore.password", claveCertificado, errores);
        this.limiteInactividad = segundos("session.timeout.seconds", segundosInactividad, errores);
        this.limiteVerificacion = segundos("session.verification.seconds", segundosVerificacion, errores);
        this.maxIntentosCodigo = entero("session.max.code.attempts", intentosCodigo, errores);
        this.carpetaLogs = ruta("log.dir", carpetaLogs, errores);
        this.nivelLog = nivel(nivelLog, errores);

        //Parámetros queu se comprueban si hay una clave real relacionada con IA
        this.iaConfigurada = !estaVacio(claveIa) && !esValorDeEjemplo(claveIa);
        if (iaConfigurada) {
            this.urlIa = direccion("ai.api.url", urlIa, errores);
            this.claveIa = claveIa.trim();
            this.tiempoMaximoIa = segundos("ai.timeout.seconds", segundosIa, errores);
            if (estaVacio(modeloIa)) {
                errores.add("Falta ai.model");
                this.modeloIa = null;
            } else {
                this.modeloIa = modeloIa.trim();
            }
        } else {
            this.urlIa = null;
            this.claveIa = null;
            this.modeloIa = null;
            this.tiempoMaximoIa = null;
        }

        //Si existe un error el servidor no arrancará
        if (!errores.isEmpty()) {
            throw new IllegalStateException("Configuración no válida:\n "
                    + String.join("\n - ", errores)
                    + "\n Revisa config.properties (o las variables de entorno) "
                    + "y vuelve a arrancar.");
        }

        if (!iaConfigurada) {
            LOG.warn("IA no configurada se utilizará el recomendador local");
        }
        LOG.info("Configuración cargada {}", this);
    }

    private static final Set<String> VALORES_DE_EJEMPLO
            = Set.of("changeme", "cambiar_clave", "tu_api_key_aqui", "tu_api_key");

    private static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static boolean esValorDeEjemplo(String valor) {
        return VALORES_DE_EJEMPLO.contains(valor.trim().toLowerCase());
    }

    private static Path ruta(String clave, String valor, List<String> errores) {
        if (estaVacio(valor)) {
            errores.add("Falta " + clave);
            return null;
        }
        try {
            return Path.of(valor.trim());
        } catch (InvalidPathException e) {
            errores.add(clave + " ruta no valida: " + valor);
            return null;
        }
    }

    private static String secreto(String clave, String valor, List<String> errores) {
        if (estaVacio(valor)) {
            errores.add("Falta " + clave);
            return null;
        }
        if (esValorDeEjemplo(valor)) {
            errores.add(clave + " tiene el valor de ejemplo, cambia a clave real");
            return null;
        }
        return valor.trim();
    }

    private static int entero(String clave, String valor, List<String> errores) {
        if (estaVacio(valor)) {
            errores.add("Falta " + clave);
            return 0;
        }
        try {
            int numero = Integer.parseInt(valor.trim());
            if (numero <= 0) {
                errores.add(clave + " debe ser > 0 " + valor);
                return 0;
            }
            return numero;

        } catch (NumberFormatException e) {
            errores.add("La " + clave + " debe ser un número entero " + valor);
            return 0;
        }
    }

    private static Duration segundos(String clave, String valor, List<String> errores) {
        int numero = entero(clave, valor, errores);
        if (numero > 0) {
            return Duration.ofSeconds(numero);
        }
        return null;
    }

    /**
     * Niveles de log aceptados por Logback.
     */
    private static final Set<String> NIVELES_LOG
            = Set.of("TRACE", "DEBUG", "INFO", "WARN", "ERROR");

    private static String direccion(String clave, String valor, List<String> errores) {
        if (estaVacio(valor)) {
            errores.add("Falta la " + clave);
            return null;
        }
        String url = valor.trim();
        if (!url.startsWith("https://")) {
            errores.add(clave + " debe comenzar por https://");
            return null;
        }
        if (url.contains("example.com")) {
            errores.add(clave + " el valor es el de ejemplo, poner dirección real");
            return null;
        }
        return url;
    }

    private static String nivel(String valor, List<String> errores) {
        if (estaVacio(valor)) {
            return "INFO";
        }
        String nivel = valor.trim().toUpperCase();
        if (!NIVELES_LOG.contains(nivel)) {
            errores.add("log.level debe ser igual a TRACE, DEBUG, INFO, WARN o ERROR:" + valor);
        }
        return nivel;
    }

    /**
     * Resumen de configuración para logs. No mostrar nunca las claves.
     *
     * @return texto con configuración con las claves ocultas.
     */
    @Override
    public String toString() {
        return "ConfiguracionApp[rutaBaseDatos=" + rutaBaseDatos
                + ", claveBaseDatos=****"
                + ", limiteInactividad=" + limiteInactividad
                + ", limiteVerificacion=" + limiteVerificacion
                + ", maxIntentosCodigo=" + maxIntentosCodigo
                + ", iaConfigurada=" + iaConfigurada
                + ", urlIa=" + urlIa
                + ", claveIa=****"
                + ", modeloIa=" + modeloIa
                + ", tiempoMaximoIa=" + tiempoMaximoIa
                + ", carpetaLogs=" + carpetaLogs
                + ", nivelLog=" + nivelLog + "]";
    }

    public Path getRutaBaseDatos() {
        return rutaBaseDatos;
    }

    public String getClaveBaseDatos() {
        return claveBaseDatos;
    }

    public Duration getLimiteInactividad() {
        return limiteInactividad;
    }

    public Duration getLimiteVerificacion() {
        return limiteVerificacion;
    }

    public int getMaxIntentosCodigo() {
        return maxIntentosCodigo;
    }

    public boolean isIaConfigurada() {
        return iaConfigurada;
    }

    public String getUrlIa() {
        return urlIa;
    }

    public String getClaveIa() {
        return claveIa;
    }

    public String getModeloIa() {
        return modeloIa;
    }

    public Duration getTiempoMaximoIa() {
        return tiempoMaximoIa;
    }

    public Path getCarpetaLogs() {
        return carpetaLogs;
    }

    public String getNivelLog() {
        return nivelLog;
    }

    public static Set<String> getVALORES_DE_EJEMPLO() {
        return VALORES_DE_EJEMPLO;
    }

    public static Set<String> getNIVELES_LOG() {
        return NIVELES_LOG;
    }

}
