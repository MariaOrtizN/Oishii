# Diagrama de clases UML - Paquete `com.oishii.security`

Para proteger la aplicación, guardaremos las contraseñas cifradas con Argon2id y activaremos la verificación en dos pasos 
(contraseña + código temporal de 6 dígitos). Además las sesiones se cierran automáticamente después de 2 horas de inactividad y el usuario puede recuperar la contraseña con un código de recuperación de un solo uso.
Utiliza las entidades definidas en diagrama-model.md y los repositorios de diagrama-repository.md.

**Leyenda de visibilidad:** `+` público · `-` privado. `#` protegido.

**Leyenda de relaciones:** triángulo continuo = herencia (`extends`) ·
triángulo discontinuo = implementa una interfaz (`implements`) ·
rombo negro = composición · flecha continua = asociación ·
flecha discontinua = dependencia (usa, crea, registra, lee o lanza).

```mermaid
classDiagram
    direction TB

    class PasswordHasher {
        <<final>>
        -Argon2 argon2
        +hashear(char[] texto) String
        +verificar(String hash, char[] texto) boolean
    }

    class TotpSecurityUtil {
        <<final>>
        +generarSecreto() String
        +generarQr(String secreto, String email) byte[]
        +verificarCodigo(String secreto, String codigo) boolean
    }

 class GeneradorCodigoRecuperacion {
        <<final>>
        -SecureRandom generador
        +generar() String
    }

    class DatosRegistro {
        -byte[] qr
        -String codigoRecuperacion
    }

    class Sesion {
        -String token
        -Usuario usuario
        -Instant ultimaActividad
        -boolean verificada
        -int intentosFallidos
        +haCaducado(Duration limite) boolean
        +renovar() void
        +marcarVerificada() void
        +registrarIntentoFallido() int
    }

    class GestorSesion {
        -Map~String, Sesion~ sesiones
        -SecureRandom generadorTokens
        -Duration limiteVerificacion
        -Duration limiteInactividad
        -int maxIntentosCodigo
        +crearSesionPendiente(Usuario usuario) String
        +completarSesion(String token) void
        +registrarIntentoFallido(String token) void
        +validarSesion(String token) Usuario
        +cerrarSesion(String token) void
        +cerrarSesionesDeUsuario(Usuario usuario) void
        +eliminarSesionesCaducadas() void
    }

    class AutenticacionService {
        -UsuarioRepository usuarioRepository
        -PasswordHasher passwordHasher
        -TotpSecurityUtil totpSecurityUtil
        -GeneradorCodigoRecuperacion generadorCodigoRecuperacion
        -GestorSesion gestorSesion
        +registrar(String nombre, String email, char[] contrasena) DatosRegistro
        +iniciarSesion(String email, char[] contrasena) String
        +verificarCodigo(String token, String codigo) void
        +recuperarContrasena(String email, char[] codigoRecuperacion, char[] nuevaContrasena) String
        +cerrarSesion(String token) void
    }

    class FiltroToken {
        -GestorSesion gestorSesion
        #doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena) void
    }

    class ConfiguracionSeguridad {
        -FiltroToken filtroToekn
        +cadenaDeFiltros(HttpSecurity http) SecurityFilterChain
    }

    class AutenticacionException {
        +AutenticacionException(String mensaje)
    }

    class OncePerRequestFilter {
        <<abstract>>
    }
 
    class RuntimeException
    class Usuario
    class UsuarioRepository {
        <<interface>>
    }
    class ConfiguracionApp

    
    OncePerRequestFilter <|.. FiltroToken
    RuntimeException <|-- AutenticacionException

    GestorSesion "1" *-- "*" Sesion : sesiones
    Sesion "*" --> "1" Usuario

    AutenticacionService ..> UsuarioRepository : usa
    AutenticacionService ..> PasswordHasher : usa
    AutenticacionService ..> TotpSecurityUtil : usa
    AutenticacionService ..> GeneradorCodigoRecuperacion : usa
    AutenticacionService ..> GestorSesion : usa
    AutenticacionService ..> DatosRegistro : crea
    AutenticacionService ..> AutenticacionException : lanza
    FiltroToken ..> GestorSesion : usa
    ConfiguracioSeguridad ..> FiltroToken : registra
    GestorSesion ..> ConfiguracionApp : lee los tiempos de sesión
```

`Usuario` está definida en el paquete `model`, `UsuarioRepository` en `repository` y
`ConfiguracionApp` en `config`. `HandlerInterceptor` y `WebMvcConfigurer` son
interfaces de Spring.
`ConfiguracionSeguridad` lleva anotaciones `@Configuration` y `@EnableWebSecurity`.
## Flujo de inicio de sesión

1. **Registro:** Al llamar `registrar()` el sistema guarda la contraseña cifrada con Argon2id, genera el secreto TOTP y un código de recuperación. Devuelve `DatosRegistro` con el código QR (para vincularlo con la app de autenticación) y el código de recuperación. Por seguridad, ambos se muestran una sola vez, en ese momento.
2. **Paso 1 – contraseña:** El método `iniciarSesion()` valida el email y la contraseña. Si son correctos, crea una sesión **pendiente** y devuelve su token.
3. **Paso 2 – código:** Con `verificarCodigo()` se comprueba el código temporal de 6 dígitos. Si es correcto, la sesión pasa a **verificada**. Si se fallan 3 intentos o si pasan 5 minutos, la sesión pendiente se descarta y hay que volver al paso 1.
4. **Cada petición:**  `FiltroToken` revisa que el token corresponde a una sesión verificada y activa, renueva el tiempo de su última actividad y le indica a Spring Security quién es el usuario. Las rutas de registro, inicio de sesión, verificación del código y recuperación de contraseña son públicas, el resto necesitan sesión, definido en `ConfiguracionSeguridad`.
5. **Caducidad:** tras 2 horas sin actividad, la sesión deja de ser válida y hay que volver a iniciar sesión.


## Flujo de recuperación de contraseña

1. El usuario introduce su email, su código de recuperación y la nueva contraseña.
2. `recuperarContrasena()` comprueba el código con su hash Argon2. Si no coincide, lanza `AutenticacionException` sin indicar qué dato ha fallado.
3. Si es correcto, guarda la nueva contraseña cifrada, cierra todas las sesiones abiertas del usuario (`cerrarSesionesDeUsuario()`) y genera un código de recuperación nuevo que devuelve para mostrarlo una sola vez. El código usado deja de servir.
4. El usuario inicia sesión con normalidad: contraseña nueva y código de 6 dígitos.


## Decisiones de diseño

| Decisión | ¿Por qué de esta forma? |
|---|---|
| `PasswordHasher` `GeneradorCodigoRecuperacion` y `TotpSecurityUtil` como clases `final` | Nadie puede heredar de ellas para alterar el cifrado |
| Cifrado con Argon2id | Estándar recomendado para proteger contraseñas y evitar guardarlas en texto plano |
| `hashear(char[] texto)` | El mismo método cifra la contraseña y el código de recuperación, por eso el parámetro tiene un nombre general |
| Contraseñas y códigos como `char[]` | A diferencia de un `String`, se pueden borrar de la memoria nada más usarlas |
| Almacenar solo el secreto TOTP | El código de 6 dígitos nunca se guarda: se calcula a partir del secreto y la hora. Al estar cifrada la base de datos, el secreto queda protegido también. |
| Margen de tolerancia en `verificarCodigo()` | Aceptamos los códigos del intervalo anterior y del siguiente para compensar pequeños desfases de hora entre el móvil y el servidor. |
| `registrar()` devuelve `DatosRegistro` | Agrupa el QR y el código de recuperación, que solo se muestran una vez, al registrarse. No existe ningún método para volver a obtenerlos |
| Código de recuperación de un solo uso | Se guarda con hash Argon2 (`codigoRecuperacionHash` en `Usuario`), como la contraseña. Tras usarlo se genera uno nuevo, así un código robado no sirve dos veces |
| `GeneradorCodigoRecuperacion` con `SecureRandom` | El código es aleatorio e impredecible |
| Cerrar las sesiones al recuperar la contraseña | Si alguien había entrado con la contraseña antigua, pierde el acceso al momento |
| Nuevos usuarios como `UsuarioEstandar` | Todo nuevo registro arranca con el rol base del plan gratuito. Si el email ya existe, se lanza `AutenticacionException` |
| Separar Sesión pendiente y sesión verificada | Sin el código de 6 dígitos no se accede, aunque la contraseña sea correcta. No se puede saltar el primer paso |
| Límite de 5 minutos y 3 intentos en sesión pendiente| Frena ataques de fuerza bruta sobre el código de 6 dígitos. Ambos valores se configuran desde `config.properties` |
| Caducidad por inactividad | `renovar()` actualiza la última actividad en cada petición. Si no hay uso durante el tiempo definido en `session.timeout.seconds` (`config.properties`) la sesión caduca a las 2 horas. |
| Generación de tokens con `SecureRandom` | Produce identificadores aleatorios impredecibles para que nadie pueda adivinar la sesión de otro usuario. |
| `GestorSesion` respaldado por `ConcurrentHashMap`| El servidor atiende a 6 clientes a la vez sin conflictos. |
| `eliminarSesionesCaducadas()` | Se ejecuta periódicamente (`@Scheduled`) para liberar memoria |
|  Almacenamiento de sesiones en memoria | Es la opción más práctica para el prototipo: si el servidor se reinicia, es suficiente volver a iniciar sesión |
| `AutenticacionService` en este paquete | Agrupación de toda la lógica de acceso; así todo lo relacionado con la seguridad queda junto |
|Spring Security | Es el estándar actual en proyectos Spring Boot. Se añade la dependencia `spring-boot-starter-security` al `pom.xml` |
| `FiltroToken` hereda de `OncePerRequestFilter`| Comprobación del token en cada petición con `GestorSesion`. Spring Security protege las rutas pero el inicio de sesión en dos pasos sigue siendo nuestro. |
| `ConfiguracionSeguridad`| Define las rutas públicas (registro, inicio de sesión, verificación del código y recuperación de contraseña) y que todas las demás necesitan sesión.|
| Sin Sesiones HTTP ni protección CSRF | `GestorSesion` se encarga de gestionar las sesiones con el token en la cabecera, no en cookies. De esta forma no hace falta las sesiones de HTTP de Spring ni la protección CSRF que es para el ataque con cookies.|
| Respuesta 401 si la sesión no es correcta | El cliente de esta forma sabe que la sesión ha caducado y regresa a la pantalla de inicio de sesión. Los controladores reciben al usuario con `@AuthenticationPrincipal`.|
| `AutenticacionException` | Mensaje claro cuando falla el acceso. Nunca indica si el error está en el email, contraseña o código, para no dar pistas |
| Registro en los logs | Los inicios de sesión, fallos, recuperaciones y cierres se anotan en los logs, sin escribir nunca contraseñas, códigos, secretos ni tokens |
| Comunicación cifrada por HTTPS | Se configura en el servidor con el certificado indicado en `config.properties`, no en una clase |

## Fuera del alcance del prototipo
- **Pérdida de dispositivo**: el código de recuperación permite cambiar la contraseña, pero el segundo paso sigue necesitando el código de 6 dígitos. Restablecer el segundo factor queda para la fase comercial.

## Decisiones del equipo
- **Spring Security frente a interceptor de Spring MVC:** Al principio se propuso un interceptor de Spring MVC pero en equipo se decidió optar por Spring Security al ser más actual. Este diagrama se adaptó eliminando `InterceptorSesion` y `ConfiguracionWeb` en pro de  `FiltroToken` y `ConfiguracionSeguridad`.
