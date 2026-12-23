package com.oishii.config;

import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import javax.sql.DataSource;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.sqlite.mc.SQLiteMCSqlCipherConfig;


/**
 * Conexión a la base de datos SQLite cifrada con SQLCipher,con la ruta y la clave de configuración externa.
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
        
        /*La clave va en las  propiedades de la conexión, no en la URL,
        para que no aparezca en los logs ni en los mensajes de error.
        */
        
        Properties cifrado = SQLiteMCSqlCipherConfig.getV4Defaults()
                .withKey(configuracion.getClaveBaseDatos())
                .build()
                .toProperties();
        
        HikariDataSource dataSource = DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .driverClassName("org.sqlite.JDBC")
                .url("jdbc:sqlite:" + ruta)
                .build();
        
        dataSource.setDataSourceProperties(cifrado);
        return dataSource;
        
    }
}
