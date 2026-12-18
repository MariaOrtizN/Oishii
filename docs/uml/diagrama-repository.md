# Diagrama de clases UML - Paquete `com.oishii.repository`

Gestión del acceso a la base de datos siguiendo el patrón DAO.
Es el único punto de la app donde se ejecuta SQL, las otras capas piden la información a través de este paquete.
Las entidades que se utilizan aquí están definidas en [diagrama-model.md].

**Leyenda de visibilidad:** `+` público · `-` privado · `#` protegido.

**Leyenda de relaciones:** triángulo continuo = herencia entre interfaces (`extends`).

```mermaid
classDiagram
    direction TB

    class JpaRepository~T, ID~ {
        <<interface>>
        +save(T entidad) T
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +deleteById(ID id) void
    }

    class GenericDAO~T~ {
        <<interface>>
        +findByActivoTrue() List~T~
        +desactivar(Long id) void
    }

    class UsuarioRepository {
        <<interface>>
        +findByEmail(String email) Optional~Usuario~
    }

    class RecetaRepository {
        <<interface>>
        +findByEtiquetasContaining(Etiqueta etiqueta) List~Receta~
        +findByAutorAndUltimaPreparacionBefore(Usuario autor, LocalDate fecha) List~Receta~
        +buscarPorIngredientes(List~String~ nombres) List~Receta~
    }

    class IngredienteRepository {
        <<interface>>
        +findByNombre(String nombre) Optional~Ingrediente~
    }

    class EtiquetaRepository {
        <<interface>>
        +findByTipo(TipoEtiqueta tipo) List~Etiqueta~
    }

    class PlanificacionRepository {
        <<interface>>
        +findByUsuarioAndFechaBetween(Usuario usuario, LocalDate desde, LocalDate hasta) List~Planificacion~
    }

    JpaRepository <|-- GenericDAO : ID = Long
    GenericDAO <|-- UsuarioRepository
    GenericDAO <|-- RecetaRepository
    GenericDAO <|-- IngredienteRepository
    GenericDAO <|-- EtiquetaRepository
    GenericDAO <|-- PlanificacionRepository
```

`JpaRepository` es una interfaz de Spring Data: no se programa, se hereda.
`T` es siempre una clase que hereda de `EntidadBase` (`T extends EntidadBase`),
por eso todos los identificadores son `Long`.

## Decisiones de diseño

| Decisión | ¿Por qué de esta forma? |
|---|---|
| Repositorios de Spring Data JPA | Spring genera automáticamente la implementación de los repositorios al arrancar. Nos ahorra código y sigue el estándar en proyectos Spring Boot |
| `GenericDAO<T>` como interfaz común (`@NoRepositoryBean`) | Permite desacoplar la capa de persistencia para que el resto de la app trabaje contra interfaces sin depender de cómo se accede a los datos. `@NoRepositoryBean` avisa a Spring que no debe crear un repositorio para ella, solo para sus hijas |
| Herencia de `JpaRepository<T, Long>` | Aporta sin programarlas las operaciones de guardar, buscar y borrar |
| `findByActivoTrue()` y `desactivar()` | Borrado lógico mediante el atributo `activo` de `EntidadBase`: los datos no se pierden |
| Consultas derivadas del nombre del método (`findBy…`) | Spring construye la consulta a partir del nombre, por eso van en inglés |
| `buscarPorIngredientes()` con `@Query` | Búsqueda demasiado compleja para el nombre del método; la consulta se escribe de forma manual |
| `findByEmail()` | Necesario para localizar al usuario durante el inicio de sesión |
| `buscarPorIngredientes()` y `findByEtiquetasContaining()` | Permiten realizar búsquedas multicriterio, filtrando por ingredientes, etiquetas... |
