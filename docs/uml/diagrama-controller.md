# Diagrama de clases UML - Paquete `com.oishii.controller`

Comunicación entre cliente JavaFX y el servidor.
El paquete se divide en 4:
- controller.api, Servidor, Controladores REST: reciben las peticiones HTTPS, llaman a los servicios y responden en JSON
- controller.api.dto, Servidor y cliente, DTO: los datos que viajan por la red
- controller.vista, Cliente, Controladores de las pantallas de JavaFX (FXML)
- controller.vista.conexion, Cliente, Conexión HTTPS con el servidor y sesión del usuario

Utiliza los servicios de diagrama-service.md, autenticación del diagrama-security.md y las
entidades de diagrama-model.md

**Leyenda de visibilidad:** `+` público · `-` privado · subrayado = estático (`static`).
Los `record` no llevan símbolo: sus datos son privados y se leen con los métodos que Java genera automáticamente.
**Leyenda de relaciones:** triángulo continuo = herencia (`extends`) · rombo negro = composición ·
flecha discontinua = dependencia (usa, lee, añade o lanza).

## 1. Servidor: controladores REST (`controller.api`)

```mermaid
classDiagram
    direction TB

    class AutenticacionRestController {
        -AutenticacionService autenticacionService
        +registrar(RegistroPeticion peticion) RegistroRespuesta
        +iniciarSesion(LoginPeticion peticion) TokenRespuesta
        +verificarCodigo(VerificacionPeticion peticion) void
        +recuperarContrasena(RecuperacionPeticion peticion) CodigoRecuperacionRespuesta
        +obtenerUsuario(Usuario usuario) UsuarioDTO
        +cerrarSesion(String autorizacion) void
    }

    class RecetaRestController {
        -RecetaService recetaService
        +buscar(List~String~ ingredientes, List~Long~ idsEtiquetas, List~Long~ idsAlergenos, Usuario usuario) List~RecetaResumenDTO~
        +obtener(Long id, Integer comensales, Usuario usuario) RecetaDTO
        +crear(RecetaPeticion peticion, Usuario usuario) RecetaDTO
        +actualizar(Long id, RecetaPeticion peticion, Usuario usuario) RecetaDTO
        +eliminar(Long id, Usuario usuario) void
        +publicar(Long id, Usuario usuario) void
        +marcarComoPreparada(Long id, Usuario usuario) void
        +obtenerRecordatorios(int dias, Usuario usuario) List~RecetaResumenDTO~
        +obtenerEtiquetas(TipoEtiqueta tipo) List~EtiquetaDTO~
        +exportar(Long id, Usuario usuario) ResponseEntity~byte[]~
    }

    class PlanificadorRestController {
        -PlanificadorSemanal planificadorSemanal
        +obtenerMenu(LocalDate semana, Usuario usuario) MenuSemanalDTO
        +asignar(PlanificacionPeticion peticion, Usuario usuario) PlanificacionDTO
        +quitar(Long id, Usuario usuario) void
        +exportarMenu(LocalDate semana, Usuario usuario) ResponseEntity~byte[]~
    }

    class RecomendacionRestController {
        -RecomendadorIAService recomendadorIAService
        +recomendar(RecomendacionPeticion peticion, Usuario usuario) List~RecetaResumenDTO~
    }

    class ConversorDTO {
        <<final>>
        +aDTO(Usuario usuario)$ UsuarioDTO
        +aResumen(Receta receta)$ RecetaResumenDTO
        +aDTO(Receta receta, Integer comensales)$ RecetaDTO
        +aDTO(Etiqueta etiqueta)$ EtiquetaDTO
        +aDTO(Planificacion planificacion)$ PlanificacionDTO
        +aDTO(MenuSemanal menu)$ MenuSemanalDTO
        +aReceta(RecetaPeticion peticion)$ Receta
    }

    class ManejadorErrores {
        +recursoNoEncontrado(RecursoNoEncontradoException e) ErrorDTO
        +permisoDenegado(PermisoDenegadoException e) ErrorDTO
        +autenticacionFallida(AutenticacionException e) ErrorDTO
        +datosNoValidos(MethodArgumentNotValidException e) ErrorDTO
        +peticionIncorrecta(IllegalArgumentException e) ErrorDTO
        +errorInesperado(Exception e) ErrorDTO
    }

    class AutenticacionService
    class RecetaService
    class PlanificadorSemanal
    class RecomendadorIAService

    AutenticacionRestController ..> AutenticacionService : usa
    RecetaRestController ..> RecetaService : usa
    PlanificadorRestController ..> PlanificadorSemanal : usa
    RecomendacionRestController ..> RecomendadorIAService : usa
    AutenticacionRestController ..> ConversorDTO : usa
    RecetaRestController ..> ConversorDTO : usa
    PlanificadorRestController ..> ConversorDTO : usa
    RecomendacionRestController ..> ConversorDTO : usa
```

`RecetaService` y `PlanificadorSemanal` están definidos en el paquete `service`, `AutenticacionService` en `security` y `RecomendadorIAService` en `ai`.
Los controladores REST llevan la anotación `@RestController`, y `ManejadorErrores`, `@RestControllerAdvice`.
El parámetro `Usuario usuario` lo dará Spring Security con `@AuthenticationPrincipal` después de que `FiltroToken` compruebe el token.

## 2. Datos que viajan por la red (`controller.api.dto`)

```mermaid
classDiagram
    direction LR

    class RegistroPeticion {
        <<record>>
        String nombre
        String email
        char[] contrasena
    }
    class LoginPeticion {
        <<record>>
        String email
        char[] contrasena
    }
    class VerificacionPeticion {
        <<record>>
        String token
        String codigo
    }
    class RecuperacionPeticion {
        <<record>>
        String email
        char[] codigoRecuperacion
        char[] nuevaContrasena
    }
    class RecetaPeticion {
        <<record>>
        String titulo
        String descripcion
        String pasos
        int tiempoMin
        int raciones
        int calorias
        Dificultad dificultad
        byte[] imagen
        List~RecetaIngredienteDTO~ ingredientes
        List~Long~ idsEtiquetas
    }
    class PlanificacionPeticion {
        <<record>>
        LocalDate fecha
        TipoComida comida
        Long idReceta
    }
    class RecomendacionPeticion {
        <<record>>
        List~String~ ingredientes
    }

    class RegistroRespuesta {
        <<record>>
        byte[] qr
        String codigoRecuperacion
    }
    class TokenRespuesta {
        <<record>>
        String token
    }
    class CodigoRecuperacionRespuesta {
        <<record>>
        String codigoRecuperacion
    }
    class UsuarioDTO {
        <<record>>
        Long id
        String nombre
        String email
        String tipo
    }
    class RecetaResumenDTO {
        <<record>>
        Long id
        String titulo
        int tiempoMin
        Dificultad dificultad
        boolean publica
        String autor
    }
    class RecetaDTO {
        <<record>>
        Long id
        String titulo
        String descripcion
        String pasos
        int tiempoMin
        int raciones
        int calorias
        Dificultad dificultad
        byte[] imagen
        boolean publica
        LocalDate ultimaPreparacion
        String autor
        List~RecetaIngredienteDTO~ ingredientes
        List~EtiquetaDTO~ etiquetas
    }
    class RecetaIngredienteDTO {
        <<record>>
        String ingrediente
        double cantidad
        String unidad
    }
    class EtiquetaDTO {
        <<record>>
        Long id
        String nombre
        TipoEtiqueta tipo
    }
    class PlanificacionDTO {
        <<record>>
        Long id
        LocalDate fecha
        TipoComida comida
        Long idReceta
        String tituloReceta
    }
    class MenuSemanalDTO {
        <<record>>
        LocalDate inicioSemana
        List~PlanificacionDTO~ comidas
    }
    class ErrorDTO {
        <<record>>
        int estado
        String mensaje
    }

    RecetaPeticion "1" *-- "1..*" RecetaIngredienteDTO
    RecetaDTO "1" *-- "1..*" RecetaIngredienteDTO
    RecetaDTO "1" *-- "*" EtiquetaDTO
    MenuSemanalDTO "1" *-- "*" PlanificacionDTO
```

`Dificultad`, `TipoComida` y `TipoEtiqueta` son las enumeraciones del paquete `model`.

## 3. Cliente: pantallas y conexión (`controller.vista` y `controller.vista.conexion`)

```mermaid
classDiagram
    direction TB

    class ClienteServidor {
        -HttpClient http
        -ObjectMapper json
        -URI direccionServidor
        -SesionCliente sesion
        +getInstancia()$ ClienteServidor
        +get(String ruta, TypeReference~T~ tipo) CompletableFuture~T~
        +post(String ruta, Object cuerpo, TypeReference~T~ tipo) CompletableFuture~T~
        +put(String ruta, Object cuerpo, TypeReference~T~ tipo) CompletableFuture~T~
        +delete(String ruta) CompletableFuture~Void~
        +descargar(String ruta) CompletableFuture~byte[]~
    }

    class SesionCliente {
        -String token
        -UsuarioDTO usuario
        +getInstancia()$ SesionCliente
        +iniciar(String token) void
        +setUsuario(UsuarioDTO usuario) void
        +getToken() String
        +getUsuario() UsuarioDTO
        +estaIniciada() boolean
        +cerrar() void
    }

    class NavegadorVistas {
        -Stage ventana
        +getInstancia()$ NavegadorVistas
        +mostrar(String vista) void
    }

    class ErrorServidorException {
        -int estado
        +ErrorServidorException(int estado, String mensaje)
        +getEstado() int
    }

    class LoginVistaController {
        +iniciarSesion() void
        +irARegistro() void
        +irARecuperacion() void
    }
    class VerificacionVistaController {
        +verificar() void
        +volver() void
    }
    class RegistroVistaController {
        +registrar() void
        -mostrarDatosRegistro(RegistroRespuesta datos) void
    }
    class RecuperacionVistaController {
        +recuperar() void
    }
    class ExploradorRecetasVistaController {
        +initialize() void
        +buscar() void
        +recomendar() void
        +limpiarFiltros() void
        +abrirReceta() void
        +nuevaReceta() void
        +irAPlanificador() void
        +cerrarSesion() void
    }
    class RecetaVistaController {
        +cargar(Long idReceta) void
        +ajustarRaciones() void
        +guardar() void
        +eliminar() void
        +publicar() void
        +marcarComoPreparada() void
        +exportar() void
    }
    class PlanificadorVistaController {
        +initialize() void
        +semanaAnterior() void
        +semanaSiguiente() void
        +asignarReceta() void
        +quitarReceta() void
        +exportarMenu() void
    }

    class RuntimeException
    class ConfiguracionCliente

    RuntimeException <|-- ErrorServidorException
    ClienteServidor ..> SesionCliente : añade el token
    ClienteServidor ..> ConfiguracionCliente : lee la dirección
    ClienteServidor ..> ErrorServidorException : lanza

    LoginVistaController ..> ClienteServidor : usa
    VerificacionVistaController ..> ClienteServidor : usa
    RegistroVistaController ..> ClienteServidor : usa
    RecuperacionVistaController ..> ClienteServidor : usa
    ExploradorRecetasVistaController ..> ClienteServidor : usa
    RecetaVistaController ..> ClienteServidor : usa
    PlanificadorVistaController ..> ClienteServidor : usa
```

Todas las pantallas usan también `NavegadorVistas` para cambiar de pantalla. `ConfiguracionCliente` está en el paquete `config` de la tarea  #10.

## Rutas de la API

Todas las rutas empiezan por `https://servidor:8443/api`. Para usar las que necesitan sesión,
el cliente envía su token en la cabecera `Authorization: Bearer <token>`.

| Método | Ruta | ¿Necesita sesión? | Para qué sirve |
|---|---|---|---|
| POST | `/auth/registro` | No | Crear una cuenta |
| POST | `/auth/login` | No | Paso 1: email y contraseña |
| POST | `/auth/verificar` | No (ver nota) | Paso 2: código de 6 dígitos |
| POST | `/auth/recuperar` | No | Recuperar la contraseña con el código de recuperación |
| GET | `/auth/usuario` | Sí | Datos del usuario que ha iniciado sesión |
| POST | `/auth/logout` | Sí | Cerrar sesión |
| GET | `/recetas?ingredientes=&etiquetas=&alergenos=` | Sí | Buscar recetas con filtros |
| GET | `/recetas/{id}?comensales=` | Sí | Ver una receta (con las cantidades ajustadas si se indican los comensales) |
| POST | `/recetas` | Sí | Crear una receta |
| PUT | `/recetas/{id}` | Sí | Editar una receta |
| DELETE | `/recetas/{id}` | Sí | Eliminar una receta (borrado lógico) |
| POST | `/recetas/{id}/publicar` | Sí | Publicar una receta |
| POST | `/recetas/{id}/preparada` | Sí | Marcar una receta como preparada hoy |
| GET | `/recetas/recordatorios?dias=` | Sí | Recetas que hace tiempo que no se preparan |
| GET | `/recetas/etiquetas?tipo=` | Sí | Etiquetas para los filtros (categorías, alérgenos…) |
| GET | `/recetas/{id}/exportar` | Sí | Descargar una receta para compartirla |
| GET | `/planificador?semana=` | Sí | Ver el menú de una semana |
| POST | `/planificador` | Sí | Añadir una receta a un día y una comida |
| DELETE | `/planificador/{id}` | Sí | Quitar una receta del menú |
| GET | `/planificador/exportar?semana=` | Sí | Descargar el menú de la semana |
| POST | `/recomendaciones` | Sí | Pedir recetas a partir de los ingredientes que tienes |

Nota sobre `/auth/verificar`: cuando el usuario llega al paso 2 ya tiene un token pero su sesión todavía
está pendiente y `FiltroToken` solo acepta sesiones verificadas. Por eso esta ruta es pública en `ConfiguracionSeguridad`. 
Será `AutenticacionService` quien comprueba el token y el código (mismo límite de 3 intentos y 5 minutos).

## Flujo de una petición

Por ejemplo, cuando el usuario escribe "tomate" y pulsa **Buscar**:

1. La pantalla le pide la búsqueda a `ClienteServidor` que la envía al servidor por HTTPS junto con el token.
   Lo hace en segundo plano de esta forma la ventana no se queda congelada mientras espera la respuesta.
2. En el servidor `FiltroToken` comprueba que el token es válido y le indica a Spring Security quién es el usuario. Si no es válido, el servidor responde con un 401.
3. `RecetaRestController` revisa que los datos estén bien. También le pide las recetas a `RecetaService` y las convierte en DTO.
4. Si algo falla (por ejemplo: la receta no existe o no es del usuario) `ManejadorErrores` responde con el error
   y un mensaje claro.
5. En cliente si la sesión ha caducado se vuelve a la pantalla de inicio de sesión. Si hay otro error
   se muestra el mensaje al usuario.
6. Si todo ok la pantalla muestra las recetas. Esto se hace con `Platform.runLater()` porque JavaFX
   solo deja cambiar la pantalla desde su propio hilo.

## Decisiones de diseño

| Decisión | ¿Por qué de esta forma? |
|---|---|
| Cuatro subpaquetes con nombres acabados en `RestController` o `VistaController` | El servidor y el cliente están en el mismo proyecto y así se ve a simple vista qué código va en cada uno |
| Enviar DTO y no entidades | Si enviáramos un `Usuario` tal cual viajarían también el hash de la contraseña y el secreto TOTP. Además `RecetaIngrediente` apunta a su `Receta` y al pasarlo a JSON se crearía un bucle infinito |
| DTO como `record` | Solo transportan datos así que no necesitan más. Java genera el resto del código y nadie puede modificarlos por el camino |
| Un resumen de receta para las búsquedas | Las búsquedas no envían la imagen ni los pasos (cada imagen puede pesar hasta 300 KB). La receta completa solo se pide al abrirla |
| Etiquetas por `id` e ingredientes por nombre | Las etiquetas ya existen en la base de datos así que basta con su número. Los ingredientes van por nombre porque si no existen el servicio los da de alta |
| Un único `ManejadorErrores` | Así no hay que poner un `try-catch` en cada método y cada error devuelve siempre el mismo código (404, 403, 401, 400 o 500). Si el error es inesperado el usuario solo ve un mensaje general y el detalle se guarda en el log |
| Peticiones en segundo plano con `HttpClient` | La ventana no se queda congelada mientras espera al servidor y no hace falta ninguna librería más porque viene con Java |
| Una sola instancia de `ClienteServidor`, `SesionCliente` y `NavegadorVistas` | Todas las pantallas comparten la misma conexión y la misma sesión. Si cada una tuviera la suya al cambiar de pantalla se perdería el inicio de sesión |

## Nota para el servicio

Como el cliente envía las etiquetas y los alérgenos por su `id`, al programar `RecetaService` los métodos
`crearReceta()`, `actualizarReceta()` y `buscarRecetas()` recibirán `List<Long>` en lugar de `List<Etiqueta>`.



   
