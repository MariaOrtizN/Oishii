# Diagrama de clases UML – Paquete `com.oishii.model`

Diagrama de referencia del proyecto. 
Los nombres de clases, atributos y métodos
de este documento son los que se usan en el código.

**Leyenda de visibilidad:** 
`+` público · `-` privado · `#` protegido · `*` método abstracto.
Los constructores, getters y setters no se dibujan, salvo los que tienen visibilidad especial.

**Leyenda de relaciones:** 
triángulo = herencia · rombo negro = composición ·
rombo blanco = agregación · flecha simple = asociación.


```mermaid
classDiagram
    direction TB

    class EntidadBase {
        <<abstract>>
        #Long id
        #LocalDateTime fechaCreacion
        #boolean activo
        +equals(Object o) boolean
        +hashCode() int
    }

    class Usuario {
        <<abstract>>
        #String nombre
        #String email
        #String contrasenaHash
        #String secretoTotp
        #String codigoRecuperacionHash
        +calcularNivelAcceso()* int
        +validarPermisos(String accion) boolean
        +toString() String
    }

    class UsuarioEstandar {
        +calcularNivelAcceso() int
        +validarPermisos(String accion) boolean
    }

    class UsuarioPlus {
        +calcularNivelAcceso() int
        +validarPermisos(String accion) boolean
    }

    class ChefCreador {
        +calcularNivelAcceso() int
        +validarPermisos(String accion) boolean
        +publicarReceta(Receta receta) void
    }

    class Receta {
        -String titulo
        -String descripcion
        -String pasos
        -int tiempoMin
        -int raciones
        -int calorias
        -Dificultad dificultad
        -byte[] imagen
        -boolean publica
        -LocalDate ultimaPreparacion
        -Usuario autor
        -List~RecetaIngrediente~ ingredientes
        -Set~Etiqueta~ etiquetas
        +agregarIngrediente(Ingrediente i, double cantidad, String unidad) void
        +ajustarCantidades(int comensales) List~RecetaIngrediente~
        +esOlvidada(int dias) boolean
        +exportar(OutputStream salida) void
        +toString() String
        ~setPublica(boolean publica) void
    }

    class RecetaIngrediente {
        -Long id
        -Receta receta
        -Ingrediente ingrediente
        -double cantidad
        -String unidad
    }

    class Ingrediente {
        -String nombre
        -String categoria
    }

    class Etiqueta {
        -String nombre
        -TipoEtiqueta tipo
    }

    class Planificacion {
        -LocalDate fecha
        -TipoComida comida
        -Usuario usuario
        -Receta receta
    }

    class Dificultad {
        <<enumeration>>
        FACIL
        MEDIA
        DIFICIL
    }

    class TipoComida {
        <<enumeration>>
        DESAYUNO
        COMIDA
        MERIENDA
        CENA
    }

    class TipoEtiqueta {
        <<enumeration>>
        DIETA
        CATEGORIA
        ALERGENO
        DURACION
    }
    class Exportable {
        <<interface>>
        +exportar(OutputStream salida) void
    }

    class MenuSemanal {
        -Usuario usuario
        -LocalDate inicioSemana
        -List~Planificacion~ comidas
        +exportar(OutputStream salida) void
    }

    EntidadBase <|-- Usuario
    EntidadBase <|-- Receta
    EntidadBase <|-- Ingrediente
    EntidadBase <|-- Etiqueta
    EntidadBase <|-- Planificacion

    Usuario <|-- UsuarioEstandar
    Usuario <|-- UsuarioPlus
    Usuario <|-- ChefCreador

    Receta "1" *-- "1..*" RecetaIngrediente : ingredientes
    RecetaIngrediente "*" --> "1" Ingrediente
    Receta "*" --> "1" Usuario : autor
    Receta "*" o-- "*" Etiqueta : etiquetas
    Planificacion "*" --> "1" Usuario
    Planificacion "*" --> "1" Receta

    Receta --> Dificultad
    Planificacion --> TipoComida
    Etiqueta --> TipoEtiqueta


    Exportable <|.. Receta : implementa
    Exportable <|.. MenuSemanal : implementa
    MenuSemanal "1" o-- "*" Planificacion : comidas

```

## Decisiones de diseño

| Decisión | ¿Por qué de esta forma?|
|---|---|
| `EntidadBase` y `Usuario` como clases abstractas con atributos protegidos | Permite evitar código repetido y compartir atributos comunes con las clases hijas sin romper la encapsulación.|
| Jerarquía de usuarios basada en roles | Facilita que el perfil gestione los permisos y niveles de acceso mediante calcularNivelAcceso() y validarPermisos() |
| Composición entre `Receta` y `RecetaIngrediente` | Una línea de ingrediente no tiene sentido sola, si se elimina la receta, sus líneas deben borrarse en cascada. |
| `RecetaIngrediente` como clase propia | Necesaria para guardar información específica de esa unión, como `cantidad` y `unidad` de medida. |
| Agregación entre  `Receta` y `Etiqueta`  | Las etiquetas tienen entidad propia y se reutilizan entre recetas. |
| Atributo `raciones` y  método `ajustarCantidades()` | Permite recalcular dinámicamente las proporciones de los ingredientes dependiendo de los comensales.|
| Método `esOlvidada()` | Recordatorios de recetas no preparadas recientemente (2.h) |
| Atributo `publica` | Controla la visibilidad y privacidad de las recetas. |
| Uso de enumeraciones `Dificultad`, `TipoComida`, `TipoEtiqueta` | Asegura que los filtros de búsqueda trabajen con valores cerrados y consistentes. |
| Interfaz `Exportable` en este paquete | La implementan clases del modelo (`Receta`, `MenuSemanal`). Si estuviera en `service`, el modelo dependería de una capa superior |
| `MenuSemanal` | Agrupa las comidas de una semana para mostrarlas o exportarlas (exportar el menú y compartir recetas con quien no tiene la aplicación). Se construye al momento: no hereda de `EntidadBase` ni se guarda en la base de datos |
| `exportar(OutputStream salida)` | El servidor genera el contenido y lo envía al cliente, que lo guarda donde elija el usuario. Con una ruta de archivo, se guardaría en el disco del servidor. En Java lanza `IOException` si falla la escritura |
| `codigoRecuperacionHash` | Permite recuperar la contraseña con un código de un solo uso que se muestra una vez al registrarse. Se guarda con hash Argon2, como la contraseña, y se sustituye por uno nuevo cada vez que se usa |
| Las entidades no se envían al cliente | El servidor responde con DTO (`controller.api.dto`): sin hashes ni secretos de `Usuario` y sin la referencia `RecetaIngrediente → Receta`, que crearía un bucle infinito al convertir a JSON |
| `RecetaIngrediente` con id propio| JPA necesita una clave primaria en todas las entidades. No hereda de `EntidadBase` porque no tiene sentido desactivarla, se borra junto con su receta. |
| Email de usuario y nombre de ingrediente únicos | Así al utilizar  `findByEmail()` y `findByNombre()` no encuentra dos resultados y no puede haber dos cuentas con el mismo email.|
| `setPublica()` de paquete | Para que nadie fuera pueda saltarse la regla de que solo el chef publica.|
| Getters públicos | Los utilizan capas como servicios, ConversorDTO, recomendador y tests que están en otros paquetes. Lo que viaja al cliente va siempre por DTO.|

## Cambios en la base de datos respecto al modelo relacional
Se mantienen las **7 tablas**, con estas columnas nuevas:
-  Se añade `fecha_creacion` y `activo` en todas las tablas que heredan de `EntidadBase` para llevar auditoría y borrado lógico.
-  Incorporación de columna `tipo` en `usuario` para diferenciar los roles (una sola tabla para la jerarquía).
- Suma de `raciones`, `dificultad` y `publica` en la tabla `receta`.
- Columna de  `codigo_recuperacion_hash` en la tabla `usuario`, para la recuperación de contraseña.
- Clave primaria `id` propia en `receta_ingrediente`
- Restricción de valor único en `usuario.email` e `ingrediente.nombre`.

## Fuera del alcance del prototipo
- **Preferencias del usuario y macronutrientes para la IA reservado para la fase comercial**
- **Recetarios y generación de lista de la compra para fase comercial.**





