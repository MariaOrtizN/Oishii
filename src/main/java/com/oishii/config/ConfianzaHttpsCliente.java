package com.oishii.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

public class ConfianzaHttpsCliente {

    private ConfianzaHttpsCliente() {
    }

    public static SSLContext crearSslContext(Path rutaCertificado) {
        if (rutaCertificado == null || !Files.exists(rutaCertificado) || !Files.isRegularFile(rutaCertificado)) {
            throw new IllegalStateException(
                    "No se ha encontrado el certificado publico del servidor en '"
                    + (rutaCertificado != null ? rutaCertificado.toAbsolutePath() : "null")
                    + "'. Exportalo con keytool en certs/oishii.crt sin incluir claves privadas.");
        }

        try (InputStream certStream = Files.newInputStream(rutaCertificado)) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            Certificate certificado = cf.generateCertificate(certStream);

            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null, null);
            trustStore.setCertificateEntry("oishii-server", certificado);

            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(trustStore);

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, tmf.getTrustManagers(), null);
            return sslContext;
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException(
                    "No se ha podido inicializar el contexto HTTPS con el certificado '"
                    + rutaCertificado.toAbsolutePath() + "'.", e);
        }
    }
}
