# Diagrama de clases UML - Paquete `com.oishii.config`

Configuración externa del servidor, los parámetros se leen de `config.properties` o de variables de entorno. 
Se validan al arrancar y se ofrecen al resto de la aplicación ya convertidos a su tipo. Así se pueden cambiar sin recompilar el programa.
La usan `GestorSesion` (ver diagrama-security.md) , `RecomendadorIAService` y 'ClienteIA'(paquete `ai`) .
Incluye también `OishiiServerApp`, la clase de arranque del servidor, que está en el paquete raíz `com.oishii`.

**Leyenda de visibilidad:** `+` público · `-` privado · subrayado = estático (`static`).

**Leyenda de relaciones:** flecha discontinua = dependencia (crea o lee).

```mermaid
classDiagram
    direction TB

    class OishiiServerApp {
        +main(String[] args)$ void
    }

    class ConfiguracionApp {
        -Set~String~ VALORES_DE_EJEMPLO$
        -Set~String~ NIVELES_LOG$
        -Path rutaBaseDatos
        -String claveBaseDatos
        -Duration limiteInactividad
        -Duration limiteVerificacion
        -int maxIntentosCodigo
        -boolean iaConfigurada
        -String urlIa
        -String claveIa
        -String modeloIa
        -Duration tiempoMaximoIa
        -Path carpetaLogs
        -String nivelLog
        +ConfiguracionApp(12 valores leídos con @Value)
        -ruta(String clave, String valor, List~String~ errores)$ Path
        -secreto(String clave, String valor, List~String~ errores)$ String
        -segundos(String clave, String valor, List~String~ errores)$ Duration
        -entero(String clave, String valor, List~String~ errores)$ int
        -direccion(String clave, String valor, List~String~ errores)$ String
        -nivel(String valor, List~String~ errores)$ String
        +getRutaBaseDatos() Path
        +getClaveBaseDatos() String
        +getLimiteInactividad() Duration
        +getLimiteVerificacion() Duration
        +getMaxIntentosCodigo() int
        +isIaConfigurada() boolean
        +getUrlIa() String
        +getClaveIa() String
        +getModeloIa() String
        +getTiempoMaximoIa() Duration
        +getCarpetaLogs() Path
        +getNivelLog() String
        +toString() String
    }

    class ConfiguracionBaseDatos {
        +dataSource(ConfiguracionApp configuracion) DataSource
    }

    class DataSource {
        <<interface>>
    }
    class GestorSesion
    class RecomendadorIAService
    class ClienteIA

    OishiiServerApp ..> ConfiguracionApp : Spring la crea al arrancar
    ConfiguracionBaseDatos ..> ConfiguracionApp : lee la ruta de la BD
    ConfiguracionBaseDatos ..> DataSource : crea
    GestorSesion ..> ConfiguracionApp : lee los tiempos de sesión
    RecomendadorIAService ..> ConfiguracionApp : comprueba si hay IA
    ClienteIA ..> ConfiguracionApp : lee los parámetros de IA
```

`GestorSesion` está definida en el paquete `security`, y `RecomendadorIAService` y `ClienteIA`, en `ai`.
`DataSource` es una interfaz de Java que representa la conexión a la base de datos.
`OishiiServerApp` está en el paquete raíz `com.oishii`, porque Spring busca las clases a partir de su paquete.

## Flujo de arranque del servidor

1. **Carga de configuración:** Spring lee `application.properties` que a su vez importa `config.properties`. Si existe una variable de entorno definida  (por ejemplo, `DB_PASSWORD`), tiene prioridad sobre el archivo.
2. **Conexión segura HTTPS:** Se prepara el cifrado con el certificado indicado. Si no existe o la contraseña no coincide, el servidor no arranca.
3. **Revisión de parámetros:**  `ConfiguracionApp` comprueba todos los parámetros. Si falta alguno, no es válido o tiene el valor de ejemplo (`changeme`), el servidor no arranca y muestra todos los errores a la vez.
4. **IA:** si no hay una clave de IA real, lanza un aviso en consola y activa el recomendador local.
5. **Base de datos:** `ConfiguracionBaseDatos` se encarga de crear la carpeta `data/` si no la encuentra y abre la conexión.
6. **Funcionamiento:** Una vez todo preparado, el servidor empieza a recibir peticiones por HTTPS y guarda la actividad en la carpeta `logs/`.

## Decisiones de diseño

| Decisión | ¿Por qué de esta forma? |
|---|---|
| Archivo externo `config.properties` importado con `spring.config.import` | Permite ajustar la configuración sin recompilar  |
| Variables de entorno con prioridad sobre el archivo | En producción las contraseñas nunca se deben guardar en archivos. Spring lo admite sin programar nada: `DB_PASSWORD` sustituye a `db.password` |
| Validación al arrancar (*fail-fast*) | Es mejor que el servidor no arranque y diga qué falta, a que falle más tarde sin explicación |
| Rechazo de los valores de ejemplo | Nadie puede arrancar el servidor con la plantilla tal cual por descuido |
| Los valores se reciben como texto | Mensajes claros ("debe ser un número entero") en lugar de errores técnicos de Spring |
| Tipos `Duration` y `Path` en los *getters* | Evita confusiones al usar la configuración en el código (por ejemplo, mezclar segundos o milisegundos) |
| Atributos `final` | La configuración no cambia mientras el servidor funciona |
| Ocultar las claves en `toString()`con `****` | Los secretos nunca aparecen en los logs |
| La IA es opcional | Sin clave de IA, el servidor arranca y usa el recomendador local |
| `ConfiguracionBaseDatos` crea la carpeta de la base de datos | SQLite crea el archivo, pero no las carpetas. El cifrado SQLCipher se activa en la tarea de la base de datos |

## Archivos de configuración

No son clases, pero forman parte de este paquete:

| Archivo | Ubicación | ¿Se sube al repositorio? | Contenido |
|---|---|---|---|
| `config.properties.example` | Raíz del proyecto | Sí | Plantilla con valores de ejemplo |
| `config.properties` | Junto al programa | No | Valores reales y claves |
| `application.properties` | `src/main/resources` | Sí | Conecta `config.properties` con Spring; sin claves |
| `logback-spring.xml` | `src/main/resources` | Sí | Logs del servidor: consola, archivo rotativo y auditoría |
| `logback-cliente.xml` | `src/main/resources` | Sí | Logs del cliente JavaFX |

## Pendiente
- **Configuración del cliente** (`cliente.properties` y `ConfiguracionCliente`): se añadirá a este diagrama con la tarea #10.
