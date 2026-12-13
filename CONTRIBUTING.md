# Guía de contribución
Normas de trabajo. Leer antes del primer cambio.

## Ramas permanentes

`main` | Versiones estables y entregas. No se trabaja directamente en ella. |
`develop` | Integración del trabajo del equipo. Rama por defecto. |

## Ramas de trabajo (temporales)

Cada miembro crea una rama desde  `develop` al empezar un Issue.
Al fusionar su  Pull Request, la rama se borra automáticamente.

`feature/` | Nueva funcionalidad |
`fix/` | Corrección de un error |
`docs` | Documentación | 

Nombres en minúsculas y con guiones. Ej: `feature/login.mfa.`.

## Flujo de trabajo

1. **Issue**: toda tarea o error tiene su Issue, creado con la plantilla
   *Tarea* o *Reporte de incidencia*. Asígnatelo y muévelo a *En progreso* en el tablero.
2. **Rama**: crea tu rama de trabajo desde `develop` actualizada.
3. **Commits**: pequeños y siguiendo la convención de abajo.
4. **Pull Request**: ábrela hacia `develop` y rellena la plantilla.
   Incluye `Closes #número` para enlazar el Issue.
5. **Revisión**: un compañero revisa y aprueba (mínimo 1 aprobación).
6. **Fusión**: tras la aprobación se fusiona. El Issue se cierra
   y la rama de trabajo se borra automáticamente.

## Versiones estables

Al cerrar un sprint o antes de una entrega, si `develop` está estable
(compila y los tests pasan), se abre una Pull Request de `develop` a `main`.
Tras fusionarla, se crea una Release con su etiqueta de versión (por ejemplo, `v1.0`).

## Convención de commits

Formato: `tipo: descripción en minúsculas`

| Tipo | Uso |
| `feat` | Nueva funcionalidad |
| `fix` | Corrección de error |
| `docs` | Documentación o plantillas |
| `refactor` | Reorganización sin cambiar funcionalidad |
| `test` | Pruebas |
| `chore` | Configuración y mantenimiento |

Ejemplo: `feat: añadir filtro de recetas por alérgenos`

## Incidencias

1. **Registro**: quien detecta el error abre un Issue con la plantilla
   *Reporte de incidencia* y propone una severidad.
2. **Clasificación**: se confirma la severidad con la etiqueta `sev:`
   y se asigna un responsable.
3. **Solución**: el responsable crea una rama `fix/` y abre una Pull Request.
4. **Cierre**: al fusionar la PR, el Issue se cierra automáticamente.

### Criterios de severidad

| Severidad | Etiqueta | Criterio |
|---|---|---|
| Crítica | `sev: crítica` | No arranca, se pierden datos o hay fallo de seguridad |
| Alta | `sev: alta` | Una funcionalidad principal no funciona y no hay alternativa |
| Media | `sev: media` | Falla algo, pero se puede seguir usando |
| Baja | `sev: baja` | Detalle visual o de texto |

## Reglas de seguridad

- Nunca subas `config.properties`, claves, contraseñas ni certificados.
- Si añades un parámetro de configuración, añádelo a `config.properties.example`
  con un valor de ejemplo.
- No escribas datos sensibles en los logs.
- No subas datos de los usuarios reales de las pruebas de usabilidad.
