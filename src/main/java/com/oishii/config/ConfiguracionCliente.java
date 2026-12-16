package com.oishii.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class ConfiguracionCliente {

    public static final String ARCHIVO_POR_DEFECTO = "cliente.properties";
    public static final String CERTIFICADO_POR_DEFECTO = "certs/oishii.crt";

    private final String serverUrl;
    private final Path rutaCertificado;

    public ConfiguracionCliente(String serverUrl, Path rutaCertificado) {
        this.serverUrl = serverUrl;
        this.rutaCertificado = rutaCertificado;
    }

    public static ConfiguracionCliente cargar() {
        return cargarDesde(Paths.get(ARCHIVO_POR_DEFECTO));
    }

    public static ConfiguracionCliente cargarDesde(Path rutaArchivo) {
        if (rutaArchivo == null) {
            throw new IllegalArgumentException("La ruta de configuracion del cliente no puede ser nula.");
        }

        if (!Files.exists(rutaArchivo) || !Files.isRegularFile(rutaArchivo)) {
            throw new IllegalStateException(
                    "No se ha encontrado el archivo de configuracion '" + rutaArchivo.toAbsolutePath()
                    + "'. Copia 'cliente.properties.example' como 'cliente.properties' y revisa su contenido.");
        }

        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(rutaArchivo)) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se ha podido leer el archivo de configuracion '" + rutaArchivo.toAbsolutePath() + "'.", e);
        }

        String url = props.getProperty("server.url");
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException(
                    "Falta la propiedad obligatoria 'server.url' en '" + rutaArchivo.getFileName()
                    + "' (ejemplo: https://localhost:8443).");
        }
        url = url.trim();
        validarUrlHttps(url, rutaArchivo.getFileName().toString());

        String certProp = props.getProperty("server.cert.path");
        String certValor = (certProp == null || certProp.isBlank())
                ? CERTIFICADO_POR_DEFECTO
                : certProp.trim();

        return new ConfiguracionCliente(url, Paths.get(certValor));
    }

    private static void validarUrlHttps(String url, String nombreArchivo) {
        try {
            URI uri = new URI(url);
            String esquema = uri.getScheme();
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(esquema) || host == null || host.isBlank()) {
                throw new IllegalArgumentException(
                        "La propiedad 'server.url' en '" + nombreArchivo
                        + "' debe ser una URL HTTPS valida con host (ejemplo: https://localhost:8443). Valor actual: '"
                        + url + "'.");
            }
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException(
                    "La propiedad 'server.url' en '" + nombreArchivo
                    + "' no tiene un formato de URL valido. Valor actual: '" + url + "'.", e);
        }
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public Path getRutaCertificado() {
        return rutaCertificado;
    }
}
