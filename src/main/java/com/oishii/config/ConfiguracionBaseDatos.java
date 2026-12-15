package com.oishii.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sql.DataSource;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Conexión a la base de datos SQLite con la ruta de configuración externa.
 */
@Configuration
public class ConfiguracionBaseDatos {
    /**
     * Crear la conexión a la base de datos. Si la carpeta no existe se crea.
     * 
     * @param configuracion es la configuración del servidor
     * @return la configuración usada por Hibernate
     * @throws IOException si no se puede crear la carpeta de la base de datos.
     */
    
    @Bean
    public DataSource dataSource(ConfiguracionApp configuracion) throws IOException{
        Path ruta = configuracion.getRutaBaseDatos().toAbsolutePath();
        Files.createDirectories(ruta.getParent());
        /*Pendiente Natalia: activar cifrado con SQLCipher con 
        configuracion.getClaveBaseDatos() */
        return DataSourceBuilder.create()
                .driverClassName("org.sqlite.JDBC")
                .url("jdbc;sqlite:" + ruta)
                .build();
    }
}
