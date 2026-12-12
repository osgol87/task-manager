# Instrucciones para Copilot: Gestor de tareas

## Descripción del proyecto

Aplicación web sencilla de gestión de tareas para un único usuario, ejecutada en local, con persistencia en una base de datos SQLite. No hay autenticación, usuarios ni despliegue externo. Es un proyecto académico: todo el código se genera con el asistente, así que prioriza código claro, correcto y fácil de ejecutar sobre soluciones sofisticadas.

## Stack tecnológico

- **Backend:** Java 21, Spring Boot 4.x, Gradle (Groovy DSL) con Gradle Wrapper.
- **Dependencias del backend (definidas en `backend/build.gradle`):** `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `hibernate-community-dialects`, `sqlite-jdbc` (org.xerial) y los starters de test correspondientes con JUnit 5.
- **Base de datos:** SQLite en el fichero local `backend/data/tareas.db`.
- **Frontend:** React con Vite (JavaScript, sin TypeScript), en la carpeta `frontend/`.
- **Comunicación:** API REST con JSON. El backend escucha en el puerto 8080 y el frontend en el 5173, con un proxy de `/api` hacia `http://localhost:8080` en `vite.config.js`.
- **Versiones:** el proyecto usa Spring Boot 4.x, no 3.x. No propongas dependencias, nombres de starters, imports ni anotaciones de Spring Boot 3 sin comprobar que existen en la versión que usa `build.gradle`. Si hay dudas, consulta ese fichero antes de generar código. No añadas dependencias nuevas sin justificarlas.
- **Sin Lombok:** escribe explícitamente constructores, getters y setters.

## Estructura del repositorio

```text
gestor-tareas/
├── .github/copilot-instructions.md
├── docs/ (conversaciones/, capturas/)
├── backend/
│   ├── build.gradle, settings.gradle, gradlew
│   ├── data/                     (tareas.db, no se versiona)
│   └── src/
│       ├── main/java/com/gestortareas/
│       │   ├── config/           CorsConfig
│       │   ├── controller/       TareaController
│       │   ├── service/          TareaService
│       │   ├── repository/       TareaRepository
│       │   ├── model/            Tarea, Estado, Prioridad
│       │   ├── dto/              TareaRequest
│       │   └── exception/        GlobalExceptionHandler, TareaNoEncontradaException
│       ├── main/resources/       application.properties, schema.sql
│       └── test/java/com/gestortareas/
└── frontend/
    └── src/
        ├── api/                  tareasApi.js
        ├── components/           TareaForm, TareaList, TareaItem, FiltroTareas
        └── styles/               App.css
```

## Arquitectura por capas (backend)

Respeta siempre esta separación de responsabilidades y el sentido de las dependencias `controller → service → repository`:

- **controller:** expone los endpoints REST, recibe y devuelve JSON y delega en el servicio. No contiene lógica de negocio ni accede al repositorio.
- **service:** contiene las reglas de negocio y las validaciones que no se pueden expresar con anotaciones. Es el único que usa el repositorio.
- **repository:** acceso a datos con Spring Data JPA.
- **model:** entidad `Tarea` y enumeraciones `Estado` y `Prioridad`.
- **dto:** objetos de entrada y salida de la API; no expongas directamente la entidad si hace falta un formato distinto.
- **exception:** excepciones propias y un `@RestControllerAdvice` global que devuelva errores en JSON con un código HTTP adecuado (400 para validación, 404 si no existe la tarea).

## Modelo de datos

Una única entidad, `Tarea`, mapeada a la tabla `tareas`:

| Campo Java | Columna SQLite | Tipo Java | Restricciones |
| --- | --- | --- | --- |
| `id` | `id` | `Long` | Clave primaria, autoincremental |
| `titulo` | `titulo` | `String` | Obligatorio, de 1 a 100 caracteres |
| `descripcion` | `descripcion` | `String` | Opcional |
| `estado` | `estado` | `Estado` | Obligatorio, por defecto `PENDIENTE` |
| `prioridad` | `prioridad` | `Prioridad` | Obligatorio, por defecto `MEDIA` |
| `fechaLimite` | `fecha_limite` | `LocalDate` | Opcional, formato ISO (AAAA-MM-DD) |
| `fechaCreacion` | `fecha_creacion` | `LocalDateTime` | Obligatorio, asignada automáticamente |
| `fechaActualizacion` | `fecha_actualizacion` | `LocalDateTime` | Obligatorio, actualizada en cada modificación |

- `Estado`: `PENDIENTE`, `EN_PROGRESO`, `COMPLETADA`.
- `Prioridad`: `BAJA`, `MEDIA`, `ALTA`.
- Las enumeraciones se persisten como texto con `@Enumerated(EnumType.STRING)`.
- Método de dominio `estaVencida()`: es `true` si la fecha límite existe, es anterior a hoy y el estado no es `COMPLETADA`. No se persiste.

## Persistencia con SQLite

- El esquema se define en `src/main/resources/schema.sql` y se ejecuta al arrancar (`spring.sql.init.mode=always`). Usa siempre `spring.jpa.hibernate.ddl-auto=none`: Hibernate no crea ni modifica tablas.
- SQLite no tiene tipos de fecha ni enumerados: las fechas se guardan como `TEXT` en formato ISO-8601 (si hace falta, mediante `AttributeConverter`) y los valores controlados se refuerzan con restricciones `CHECK`.
- Las fechas de creación y actualización las asigna Java (`@PrePersist` y `@PreUpdate`), no el `DEFAULT` de SQL, para mantener un único formato.

## API REST

| Método | Ruta | Descripción |
| --- | --- | --- |
| GET | `/api/tareas?estado=&prioridad=&q=&orden=` | Lista con filtros opcionales, búsqueda de texto y ordenación |
| GET | `/api/tareas/{id}` | Obtiene una tarea |
| POST | `/api/tareas` | Crea una tarea |
| PUT | `/api/tareas/{id}` | Edita una tarea |
| PATCH | `/api/tareas/{id}/estado` | Cambia solo el estado |
| DELETE | `/api/tareas/{id}` | Elimina una tarea |

## Reglas de negocio

- El título no puede estar vacío y tiene un máximo de 100 caracteres.
- La fecha límite, si se indica, no puede ser anterior a la fecha actual al crear la tarea.
- Una tarea nueva es `PENDIENTE` con prioridad `MEDIA` si no se indica otra cosa.

## Reglas de calidad y seguridad

1. **Valida todas las entradas**, en el servidor con Bean Validation (`@Valid`, `@NotBlank`, `@Size`, etc.) y en el cliente en los formularios de React. Devuelve mensajes de error comprensibles.
2. **Consultas parametrizadas siempre.** Nunca concatenes datos del usuario en una consulta SQL o JPQL; usa parámetros con nombre (`@Param`) o métodos derivados de Spring Data.
3. **Maneja los errores** de forma explícita en el backend (excepciones propias y manejador global) y en el frontend (mensajes visibles cuando falla una llamada a la API).
4. **CORS** limitado a `http://localhost:5173`.
5. **Pruebas:** incluye pruebas unitarias con JUnit 5 para la lógica del servicio y, cuando se pida, para los endpoints. Se ejecutan con `./gradlew test`.

## Convenciones de código

- **Nombres de dominio en español:** `Tarea`, `titulo`, `fechaLimite`, `estaVencida`, `TareaService`, `TareaController`, `TareaRepository`, `TareaRequest`, etc.
- Los nombres técnicos del framework se mantienen en inglés (`findAll`, `save`, `deleteById`, `@RestController`).
- Comentarios, mensajes de error y textos de la interfaz en español.
- Paquete base `com.gestortareas`. Clases en `PascalCase`, métodos y variables en `camelCase`, constantes en `MAYUSCULAS_CON_GUION_BAJO`; columnas SQL en `snake_case`.
- En el frontend, componentes de función con hooks, un componente por fichero y toda llamada HTTP centralizada en `src/api/tareasApi.js`.
- Código sencillo y legible: no introduzcas abstracciones, patrones ni librerías innecesarias.

## Forma de trabajar

- Haz un cambio pequeño y completo por petición y no modifiques archivos que no estén relacionados con lo pedido.
- Entrega los archivos completos cuando los modifiques, no fragmentos sueltos.
- Cuando generes código que se pueda ejecutar, indica cómo probarlo (por ejemplo, `./gradlew bootRun`, `./gradlew test`, `npm run dev`).
- Si un requisito es ambiguo, indica la suposición que haces en lugar de inventar funcionalidades adicionales.
- Fuera de alcance: autenticación, gestión de usuarios, trabajo colaborativo, notificaciones y despliegue en servidores externos.
