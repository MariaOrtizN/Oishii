# Diagrama de clases UML - Paquete `com.oishii.service`

**Lógica de la aplicación:** procesa los datos antes de pasarlo a las pantallas y asegura que 
cada usuario solo accede a lo que le corresponde.
Utiliza los repositorios de [diagrama-repository.md] y las entidades de [diagrama-model.md].

**Leyenda de visibilidad:** `+` público · `-` privado · `#` protegido.

**Leyenda de relaciones:** triángulo continuo = herencia (`extends`) ·
triángulo discontinuo = implementa una interfaz (`implements`) ·
flecha discontinua = dependencia (usa, crea o lanza).

```mermaid
classDiagram
    direction TB

    class Filtrable~T~ {
        <<interface>>
        +filtrarPorIngredientes(List~T~ elementos, List~String~ ingredientes) List~T~
        +excluirAlergenos(List~T~ elementos, List~Etiqueta~ alergenos) List~T~
    }

    class RecetaService {
        -RecetaRepository recetaRepository
        -IngredienteRepository ingredienteRepository
        -EtiquetaRepository etiquetaRepository
        +crearReceta(Receta receta, Usuario autor) Receta
        +actualizarReceta(Receta receta, Usuario usuario) Receta
        +eliminarReceta(Long idReceta, Usuario usuario) void
        +buscarPorId(Long idReceta, Usuario usuario) Receta
        +buscarRecetas(Usuario usuario, List~String~ ingredientes, List~Etiqueta~ etiquetas, List~Etiqueta~ alergenos) List~Receta~
        +publicarReceta(Long idReceta, Usuario usuario) void
        +marcarComoPreparada(Long idReceta, Usuario usuario) void
        +obtenerRecordatorios(Usuario usuario, int dias) List~Receta~
        +obtenerEtiquetas(TipoEtiqueta tipo) List~Etiqueta~
        +filtrarPorIngredientes(List~Receta~ elementos, List~String~ ingredientes) List~Receta~
        +excluirAlergenos(List~Receta~ elementos, List~Etiqueta~ alergenos) List~Receta~
    }

    class PlanificadorSemanal {
        -PlanificacionRepository planificacionRepository
        -RecetaService recetaService
        +obtenerMenuSemanal(Usuario usuario, LocalDate inicioSemana) MenuSemanal
        +asignarReceta(Usuario usuario, LocalDate fecha, TipoComida comida, Long idReceta) Planificacion
        +quitarReceta(Long idPlanificacion, Usuario usuario) void
    }

    class GestorPolimorficoService {
        +calcularNivelesAcceso(List~Usuario~ usuarios) Map~Usuario, Integer~
        +filtrarConPermiso(List~Usuario~ usuarios, String accion) List~Usuario~
    }

    class RecursoNoEncontradoException {
        +RecursoNoEncontradoException(String mensaje)
    }

    class PermisoDenegadoException {
        +PermisoDenegadoException(String mensaje)
    }

    class RuntimeException
    class MenuSemanal
    class Usuario
    class RecetaRepository {
        <<interface>>
    }
    class IngredienteRepository {
        <<interface>>
    }
    class EtiquetaRepository {
        <<interface>>
    }
    class PlanificacionRepository {
        <<interface>>
    }

    Filtrable <|.. RecetaService : implementa
    RuntimeException <|-- RecursoNoEncontradoException
    RuntimeException <|-- PermisoDenegadoException

    RecetaService ..> RecetaRepository : usa
    RecetaService ..> IngredienteRepository : usa
    RecetaService ..> EtiquetaRepository : usa
    PlanificadorSemanal ..> PlanificacionRepository : usa
    PlanificadorSemanal ..> RecetaService : usa
    PlanificadorSemanal ..> MenuSemanal : crea
    GestorPolimorficoService ..> Usuario : procesa
    RecetaService ..> RecursoNoEncontradoException : lanza
    RecetaService ..> PermisoDenegadoException : lanza
```

`MenuSemanal` y `Usuario` se definen en el paquete `model`, y los repositorios
en el paquete `repository`.
Aquí solo aparecen sus nombres para mostrar cómo se
relacionan con los servicios. Todas estas clases de servicio están marcadas con la anotación `@Service`.

## Decisiones de diseño

| Decisión | ¿Por qué de esta forma? |
|---|---|
| Todos los métodos reciben el `Usuario` | Cada usuario solo puede ver sus propias recetas y las públicas, y solo puede modificar, eliminar o planificar las suyas. |
| `Filtrable<T>` recibe la lista a filtrar | Permite encadenar filtros, como buscar por ingredientes y después excluir alérgenos. Los alérgenos son etiquetas de tipo `ALERGENO` |
| `buscarRecetas()` | Agrupa la búsqueda multicriterio en una sola llamada: ingredientes, etiquetas (categoría y tipo de comida) y exclusión de alérgenos |
| `crearReceta()` y `actualizarReceta()` | Comprueban que la receta tenga al menos un ingrediente y una imagen de menos de 300 KB . Si un ingrediente no existe, se da de alta |
| `eliminarReceta()` con borrado lógico | Desactiva la receta en lugar de borrarla para no romper los menús que ya la utilicen. Ni la receta ni sus ingredientes vuelven a mostrarse, y el resto de recetas no se ve afectado |
| `publicarReceta()` | Comprueba con `validarPermisos()` del usuario si su rol puede publicar. Los permisos de cada rol los define su subclase en el modelo |
| `marcarComoPreparada()` | Actualiza `ultimaPreparacion` para que funcionen los recordatorios. Solo puede hacerlo el autor |
| `obtenerRecordatorios()` | Calcula la fecha límite (hoy menos `dias`) y devuelve solo las recetas del usuario. Las recetas nunca preparadas se consideran nuevas y no generan recordatorio |
| `obtenerEtiquetas()` | Devuelve las etiquetas agrupadas por tipo (categorías, alérgenos…) para rellenar los filtros en la interfaz|
| `PlanificadorSemanal` usa `RecetaService` | Reutiliza su validación de permisos al asignar recetas, impidiendo planificar una receta privada de otro usuario |
| `inicioSemana` | Se ajusta siempre al lunes de esa semana |
| `RecursoNoEncontradoException` y `PermisoDenegadoException` | Cuando algo no existe o el usuario no tiene permiso, se lanza una excepción clara que la pantalla puede mostrar. Heredan de `RuntimeException` |
| `GestorPolimorficoService` | Procesa listas con distintos tipos de usuario y aplica polimorfismo con `calcularNivelAcceso()` y `validarPermisos()` |
| Transacciones (`@Transactional`) | Se marcan en esta capa: si una operación falla a medias, se deshacen todos sus cambios |

## Impacto en otros apartados
- **Control de calidad ** ("al borrar una receta se borre su lista de ingredientes y etiquetas"):
-  con el borrado lógico en lugar de físico, se comprueba que al eliminar una receta ni ella ni sus ingredientes y etiquetas
-  vuelven a mostrarse y las demás recetas no se ven afectadas.
