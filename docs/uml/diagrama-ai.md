# Diagrama de clases UML - Paquete `com.oishii.ai`

Recomendador de recetas a partir de ingredientes disponibles.
Si la IA está configurada se utilizará, si no está, tarda mucho o falla --> recomendador local que busca recetas con más 
ingredientes en común.
De esta forma la aplicación da siempre una respuesta (incluso sin acceso a internet).

Utiliza las recetas de diagrama-service.md y los parámetros de diagrama-config.md

**Leyenda de visibilidad:** `+` público · `-` privado.

**Leyenda de relaciones:** triángulo discontinuo = implementa una interfaz (`implements`) ·
flecha discontinua = dependencia (usa, lee, busca o comprueba).

```mermaid
classDiagram
    direction TB

    class Recomendador {
        <<interface>>
        +recomendar(List~String~ ingredientes, List~Receta~ candidatas) List~Receta~
    }

    class RecomendadorLocal {
        +recomendar(List~String~ ingredientes, List~Receta~ candidatas) List~Receta~
        -contarCoincidencias(Receta receta, List~String~ ingredientes) int
    }

    class RecomendadorIA {
        -ClienteIA clienteIA
        +recomendar(List~String~ ingredientes, List~Receta~ candidatas) List~Receta~
        -crearPregunta(List~String~ ingredientes, List~Receta~ candidatas) String
        -leerRespuesta(String respuesta, List~Receta~ candidatas) List~Receta~
    }

    class ClienteIA {
        -HttpClient http
        -ConfiguracionApp configuracion
        +preguntar(String pregunta) String
    }

    class RecomendadorIAService {
        -RecomendadorIA recomendadorIA
        -RecomendadorLocal recomendadorLocal
        -RecetaService recetaService
        -ConfiguracionApp configuracion
        +recomendar(Usuario usuario, List~String~ ingredientes) List~Receta~
    }

    class RecetaService
    class ConfiguracionApp

    Recomendador <|.. RecomendadorLocal : implementa
    Recomendador <|.. RecomendadorIA : implementa
    RecomendadorIA ..> ClienteIA : usa
    ClienteIA ..> ConfiguracionApp : lee los parámetros de IA
    RecomendadorIAService ..> RecomendadorIA : usa
    RecomendadorIAService ..> RecomendadorLocal : usa si falla la IA
    RecomendadorIAService ..> RecetaService : busca las candidatas
    RecomendadorIAService ..> ConfiguracionApp : comprueba si hay IA
```

`RecetaService` está definido en el paquete `service` y `ConfiguracionApp` en `config`.
`RecomendadorIAService` lleva la anotación `@Service` y lo usa `RecomendacionRestController` ( diagrama-controller.md).

## Flujo de una recomendación

1. El usuario escribe los ingredientes que tiene y pulsa `Recomiéndame`.
2. `RecomendadorIAService` busca con `RecetaService` las recetas activas que puede ver el usuario (las suyas y las públicas) y que tienen alguno de esos ingredientes. Las recetas desactivadas nunca son candidatas.
3. Si la IA está configurada `RecomendadorIA` le envía los ingredientes y los títulos de las candidatas, y le pide que elija las que mejor encajan.
4. Al recibir la respuesta: el servidor comprueba que todas las recetas elegidas estén entre las candidatas y descarta las demás.
5. Si la IA no está configurada, tarda más de 5 segundos, da un error o su respuesta no sirve --> usa `RecomendadorLocal` y se anota un aviso en el log.
6. El usuario recibe las recetas recomendadas sin notar qué recomendador se ha usado.

## Decisiones de diseño

| Decisión | ¿Por qué de esta forma? |
|---|---|
| Interfaz `Recomendador` con dos implementaciones (patrón Strategy) | El servicio puede usar la IA o el recomendador local sin cambiar nada más. Si algún día añadimos otra forma de recomendar bastará con crear otra clase |
| La IA solo elige entre recetas que ya existen | Así no se inventa recetas  y el servidor revisa su respuesta antes de enviarla al usuario |
| Recomendador local como alternativa | La aplicación sigue recomendando sin internet o sin clave de IA, y nadie del equipo necesita una clave de pago para trabajar |
| Tiempo máximo de 5 segundos | El usuario no se queda esperando si la IA va lenta. El tiempo se cambia en `config.properties` (`ai.timeout.seconds`) |
| A la IA solo se le envían ingredientes y títulos | Nunca se envían datos personales del usuario (cumplimiento de RGPD) |
| `ClienteIA` separado de `RecomendadorIA` | Toda la conexión con la API está en una sola clase: si cambiamos de proveedor de IA, solo hay que tocar esa |

## Fuera del alcance del prototipo
- **Preferencias del usuario y macronutrientes:** si no da tiempo la IA podría tenerlos en cuenta al recomendar, pero queda para la fase comercial (como se indica en diagrama-model.md).
