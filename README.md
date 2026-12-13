# Oishii
![Java](https://img.shields.io/badge/Java-21-F77F00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-UI-1B4332?style=for-the-badge)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-servidor-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-cifrada-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Licencia](https://img.shields.io/badge/licencia-MIT-F4ACB7?style=for-the-badge)

**Aplicación de escritorio para gestión de recetas, planificador de menús y recibir recomendaciones con IA.**

Proyecto final de DAM en Instituto FOC.

>[!NOTE]
>Proyecto en desarrollo.

## Funcionalidades

- **Acceso seguro** Contraseña y verificación en dos pasos.
- **Explorador de recetas** búsqueda con filtros por ingredientes y etiquetas.
- **Planificador de menús** Menús con exportación de la lista de la compra.
- **Recomendador con IA** Sugerencia de recetas según ingredientes.
- **Perfiles de usuario** Usuario estándar, Plus y chef creador con permisos de publicación.
- **Accesibilidad**: modo claro y oscuro con constraste.

## Arquitectura

Aplicación cliente-servidor:

- **Cliente**: JavaFX con patrón MVC (vistas FXML + controladores).
- **Servidor**: Spring Boot sobre HTTPS, soporte para varios usuarios simultáneos.
- **Persistencia**: SQLite cifrada, accedida mediante Hibernate.
- **Capas**: Modelo, repositorio (DAO), servicios, controladores, seguridad e IA.

  > [!NOTE]
  > Próximamente: diagrama de clases UML con la estructura completa de paquetes.


  ## Tecnologías

  | Lenguaje | Java
  | Interfaz | JavaFX, FXML, CSS |
  | Backend | Spring Boot, Hibernate |
  | Base de datos | SQLite |
  | Seguridad | Argon2id, TOTP, HTTPS |
  | Pruebas | JUnit 5, TestFX, JaCoCo |
  | Herramientas | Maven, Logback, jpackage, GitHub Actions |

  ## Desarrolladores

  **Requisitos:** JDK 21, Maven 3.9 o superior y NetBeans.

  1. Clona el repositorio.
  2. Copia `config.properties.example` como `config.properties` y rellena los valores.

  ```
  mvn clean install
  mvn javafx: run
  ```

  ## Pruebas
  > [!NOTE]
  > En desarrollo.

  ## Documentación
  - [Guía de contribución](CONTRIBUTING.md): ramas, commits y Pull Requests.
  - Documentación técnica (Javadoc): se genera con `mvn javadoc:javadoc`.
  - Manual de usuario: próximamente.
  - Manual técnico: próximamente.

  ## Estado del proyecto
  - [X] Repositorio, plantillas y flujo de trabajo
  - [ ] Diagrama de clases UML
  - [ ] Modelo de datos y seguridad (MFA)
  - [ ] Interfaz JavaFX
  - [ ] Recomendador con IA
  - [ ] Pruebas (cobertura > 70%)
  - [ ] Instalador para Windows

  ## Licencia
  Distribuido bajo licencia MIT. Consultar el archivo [LICENSE](LICENSE).
