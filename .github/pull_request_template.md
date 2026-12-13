<!-- INSTRUCCIONES
- Rellenar cada sección antes de pedir revisión.
- Rama destino: SIEMPRE develop, nunca main.
- Nombre de tu rama: feature/..., fix/.... , docs/...
- Necesaria una aprobación para poder fusionar.
-->
## Descripción
<!-- Explicar en 2-3 frases cual es el cambio y el motivo. -->

## Issue relacionado
<!-- Escribe el número del Issue que resuelves. P.E: Closes #12 
      Al fusionar la PR, ese Issue se cerrará de forma automática. -->
Closes #

## Tipo de cambio
<!-- Marca con una x dentro de los corchetes: -->
- [ ] Nueva funcionalidad (feature)
- [ ] Corrección de error (fix)
- [ ] Documentación (docs)
- [ ] Refactorización (refactor)
- [ ] Pruebas (test)

## Capa afectada
<!-- Marca todas las capas que toque tu cambio (basado en el diagrama UML).-->
- [ ] Modelo / Entidades
- [ ] Repositorio / DAO
- [ ] Servicios
- [ ] Controladores JavaFX / Vistas
- [ ] Seguridad
- [ ] IA

## Tests realizados
<!-- Indicar los tests ejecutados (JUnit, TestFX) o que se ha comprobado a mano.-->

## Checklist antes de pedir revisión
<!-- Marcar cada punto con una x. Si alguno no se cumple explicar el motivo. -->
- [ ] El proyecto compila sin errores
- [ ] Todos los tests pasan
- [ ] El código nuevo tiene comentarios Javadoc
- [ ] No se incluyen claves, contraseñas ni el archivo `config.properties`
- [ ] Si hay un parámetro de configuración nuevo, está añadido a `config.properties.example`
- [ ] La rama destino es `develop`

## Captura (si es preciso)
<!-- Si se cambian pantallas JavaFX, adjuntar capturas del antes y después. -->

## Notas para el revisor
<!-- Informa si hay algo en lo que la persona que revisa deba fijarse especialmente, 
     dudas o partes pendientes para otra PR. -->
