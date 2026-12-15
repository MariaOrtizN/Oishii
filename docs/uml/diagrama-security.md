#Diagrama de clases UML - Paquete `com.oishii.security`

Para proteger la aplicación, guardaremos las contraseñas cifradas con Argon2id y activaremos la verificación en dos pasos 
(contraseña + código temporal de 6 dígitos). Además las sesiones se cierran automáticamente después de 2 horas de inactividad.
Utiliza las entidades definidas en diagrama-model.md y los repositorios de diagrama-repository.md.

**Leyenda de visibilidad:** `+` público · `-` privado.

**Leyenda de relaciones:** triángulo continuo = herencia (`extends`) ·
triángulo discontinuo = implementa una interfaz (`implements`) ·
rombo negro = composición · flecha continua = asociación ·
flecha discontinua = dependencia (usa, registra, lee o lanza).

```mermaid
classDiagram
    direction TB

    class PasswordHasher {
        <<final>>
        -Argon2 argon2
        +hashear(char[] contrasena) String
        +verificar(String hash, char[] contrasena) boolean
    }

    class TotpSecurityUtil {
        <<final>>
        +generarSecreto() String
        +generarQr(String secreto, String email) byte[]
        +verificarCodigo(String secreto, String codigo) boolean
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
        +eliminarSesionesCaducadas() void
    }

    class AutenticacionService {
        -UsuarioRepository usuarioRepository
        -PasswordHasher passwordHasher
        -TotpSecurityUtil totpSecurityUtil
        -GestorSesion gestorSesion
        +registrar(String nombre, String email, char[] contrasena) byte[]
        +iniciarSesion(String email, char[] contrasena) String
        +verificarCodigo(String token, String codigo) void
        +cerrarSesion(String token) void
    }

    class InterceptorSesion {
        -GestorSesion gestorSesion
        +preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object controlador) boolean
    }

    class ConfiguracionWeb {
        -InterceptorSesion interceptorSesion
        +addInterceptors(InterceptorRegistry registro) void
    }

    class AutenticacionException {
        +AutenticacionException(String mensaje)
    }

    class HandlerInterceptor {
        <<interface>>
    }
    class WebMvcConfigurer {
        <<interface>>
    }
    class RuntimeException
    class Usuario
    class UsuarioRepository {
        <<interface>>
    }
    class ConfiguracionApp

    HandlerInterceptor <|.. InterceptorSesion : implementa
    WebMvcConfigurer <|.. ConfiguracionWeb : implementa
    RuntimeException <|-- AutenticacionException

    GestorSesion "1" *-- "*" Sesion : sesiones
    Sesion "*" --> "1" Usuario

    AutenticacionService ..> UsuarioRepository : usa
    AutenticacionService ..> PasswordHasher : usa
    AutenticacionService ..> TotpSecurityUtil : usa
    AutenticacionService ..> GestorSesion : usa
    AutenticacionService ..> AutenticacionException : lanza
    InterceptorSesion ..> GestorSesion : usa
    ConfiguracionWeb ..> InterceptorSesion : registra
    GestorSesion ..> ConfiguracionApp : lee los tiempos de sesión
```

`Usuario` está definida en el paquete `model`, `UsuarioRepository` en `repository` y
`ConfiguracionApp` en `config`. `HandlerInterceptor` y `WebMvcConfigurer` son
interfaces de Spring.

## Flujo de inicio de sesión

1. **Registro:** Al llamar `registrar()` el sistema guarda la contraseña cifrada con Argon2id, genera el secreto TOTP y devuelve un código QR para vincularlo con la app. Por seguridad este QR solo se muestra una vez en ese momento.
2. **Paso 1 – contraseña:** El método `iniciarSesion()` valida el email y la contraseña. Si son correctos, crea una sesión **pendiente** y devuelve su token.
3. **Paso 2 – código:** Con `verificarCodigo()` se comprueba el código temporal de 6 dígitos. Si es correcto, la sesión pasa a **verificada**. Si se fallan 3 intento o si pasan 5 minutos, la sesión pendiente se descarta y hay que volver al paso 1.
4. **Cada petición:**  `InterceptorSesion`revisa que el token corresponde a una sesión verificada y activa, renovando el tiempo de su última actividad. Las rutas de registro e inicio de sesión no se protegen.
5. **Caducidad:** tras 2 horas sin actividad, la sesión deja de ser válida y hay que volver a iniciar sesión.

## Decisiones de diseño

| Decisión | ¿Por qué de esta forma? |
|---|---|
| `PasswordHasher` y `TotpSecurityUtil` como clases `final` | Nadie puede heredar de ellas para alterar el cifrado |
| Cifrado con Argon2id | Estándar recomendado para proteger contraseñas y evitar guardarlas en texto plano |
| Contraseñas como `char[]` | A diferencia de un `String`, se pueden borrar de la memoria nada más usarlas |
| Almacenar solo el secreto TOTP | El código de 6 dígitos nunca se guarda: se calcula a partir del secreto y la hora. Al estar cifrada la base de datos, el secreto queda protegido también. |
| Margen de tolerancia en `verificarCodigo()` | Aceptamos los códigos del intervalo anterior y del siguiente para compensar pequeños desfases de hora entre el móvil y el servidor. |
| `registrar()` devuelve el QR | El secreto TOTP solo se muestra una vez, al registrarse. No existe ningún método para volver a obtenerlo |
| Nuevos usuarios como `UsuarioEstandar` | Todo nuevo registro arranca con el rol base del plan gratuito. Si el email ya existe, se lanza `AutenticacionException` |
| Separar Sesión pendiente y sesión verificada | Sin el código de 6 dígitos no se accede, aunque la contraseña sea correcta. No se puede saltar el paso 1 |
| Límite de 5 minutos y 3 intentos en sesión pendiente| Frena ataques de fuerza bruta sobre el código de 6 dígitos. Ambos valores se configuran desde `config.properties` |
| Caducidad por inactividad | `renovar()` actualiza la última actividad en cada petición. Si no hay uso durante el tiempo definido en `session.timeout.seconds` (`config.properties`) la sesión caduca a las 2 horas. |
| Generación de tokens con `SecureRandom` | Produce identificadores aleatorios impredecibles para que nadie pueda adivinar la sesión de otro usuario. |
| `GestorSesion` respaldado por `ConcurrentHashMap`| El servidor atiende a 6 clientes a la vez sin conflictos. |
| `eliminarSesionesCaducadas()` | Se ejecuta periódicamente (`@Scheduled`) para liberar memoria |
|  Almacenamiento de sesiones en memoria | Es la opción más práctica para el prototipo: si el servidor se reinicia, es suficiente volver a iniciar sesión |
| `AutenticacionService` en este paquete | Agrupación de toda la lógica de acceso; así todo lo relacionado conla seguridad queda junto |
| `InterceptorSesion` (Spring MVC) en lugar de Spring Security | Protege todas las peticiones sin añadir dependencias al `pom.xml` y es más sencillo de programar. Pendiente de confirmar por el equipo (ver abajo) |
| `ConfiguracionWeb` | Registra el interceptor en Spring y define qué rutas como registro e inicio de sesión quedam abiertas al público. |
|  `Usuario` en la petición | El interceptor adjunta el usuario autenticado a la request para que los controladores y servicios puedan validar permisos fácilmente. |
| `AutenticacionException` | Mensaje claro cuando falla el acceso. Nunca indica si el error está en el email o en la contraseña, para no dar pistas |
| Registro en los logs | Los inicios de sesión, fallos y cierres se anotan en los logs, sin escribir nunca contraseñas, códigos, secretos ni tokens |
| Comunicación cifrada por HTTPS | Se configura en el servidor con el certificado indicado en `config.properties`, no en una clase |

## Fuera del alcance del prototipo
- **Recuperación de contraseña**: para fase comercial o si diera tiempo podríamos poner código de recuperación en caso de no recordar la contraseña.

## Pendiente de confirmar
- **Spring Security frente a interceptor de Spring MVC:** He propuesto el interceptor ; si preferiis Spring Security ( lo que comentamos en el punto 3h), 
haré un par de modificaciones ( añadir la dependencia y adaptar este diseño.) pero creo que será más sencillo para programar con el interceptor propio.
