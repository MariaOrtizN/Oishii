# Diagrama de clases UML – Oishii

Diagrama de referencia del proyecto. 
Los nombres de clases, atributos y métodos
de este documento son los que se usan en el código.

**Leyenda de visibilidad:** 
`+` público · `-` privado · `#` protegido · `*` método abstracto.

**Leyenda de relaciones:** 
triángulo = herencia · rombo negro = composición ·
rombo blanco = agregación · flecha simple = asociación.

## 1. Paquete `com.oishii.model`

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
        +toString() String
    }

    class RecetaIngrediente {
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
```

### Decisiones de diseño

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

### Cambios en la base de datos respecto al modelo relacional (2.h)
Se mantienen las **7 tablas**, con estas columnas nuevas:
-  Se añade `fecha_creacion` y `activo` en todas las tablas que heredan de `EntidadBase` para llevar auditoría y borrado lógico.
-  Incorporación de columna `tipo` en `usuario` para diferenciar los roles (una sola tabla para la jerarquía).
- Suma de `raciones`, `dificultad` y `publica` en la tabla `receta`.

### Fuera del alcance del prototipo
- **Preferencias del usuario y macronutrientes para la IA reservado para la fase comercial**
- **Recetarios y generación de lista de la compra para fase comercial.**

## Resto de capas
En otro apartado: repository, service, security, ai, config y controller.



