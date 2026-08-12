# alumnos-service (Gradle)

Microservicio **REST en Java 21 + Spring Boot 3** para gestionar alumnos, construido con **Gradle**. Implementa Clean Architecture y expone Swagger UI, Redoc, OpenAPI y consola H2.

Esta versión es funcionalmente idéntica a `alumnos-maven`, que usa Maven como sistema de build; el código fuente es el mismo.

---

## Objetivo

Proveer una API REST CRUD de alumnos con validaciones, documentación OpenAPI interactiva y base de datos H2 en memoria, demostrando una arquitectura limpia y dos sistemas de build equivalentes.

## Arquitectura (Clean Architecture)

Dependencias dirigidas hacia el dominio: el dominio no conoce Spring, JPA ni infraestructura.

```text
src/main/java/com/example/alumnos/
│
├── domain/                          # núcleo: modelos y puertos (sin dependencias)
│   ├── model/Alumno.java            # modelo de dominio (POJO puro)
│   └── repository/AlumnoRepository.java   # puerto (interfaz)
│
├── application/                     # casos de uso y reglas de negocio
│   ├── usecase/                     # interfaces de casos de uso
│   │   ├── CrearAlumnoUseCase.java
│   │   ├── ObtenerAlumnoUseCase.java
│   │   ├── ListarAlumnosUseCase.java
│   │   ├── ActualizarAlumnoUseCase.java
│   │   └── EliminarAlumnoUseCase.java
│   ├── service/AlumnoService.java   # orquesta los casos de uso
│   └── exception/                   # excepciones de negocio (404/409)
│
├── infrastructure/                  # adaptadores a tecnologías externas
│   ├── persistence/
│   │   ├── entity/AlumnoEntity.java        # entidad JPA
│   │   ├── repository/AlumnoJpaRepository.java
│   │   └── adapter/AlumnoRepositoryAdapter.java  # puerto -> JPA
│   └── config/
│       └── DataInitializer.java     # carga 5 alumnos de prueba
│
└── presentation/                    # HTTP: controllers, DTOs, errores
    ├── controller/AlumnoController.java
    ├── controller/InfoController.java
    ├── controller/RedocController.java
    ├── dto/AlumnoRequest.java
    ├── dto/AlumnoResponse.java
    └── exception/GlobalExceptionHandler.java
```

Flujo de una petición:

```text
HTTP -> AlumnoController -> AlumnoService (casos de uso) -> AlumnoRepository (puerto)
                                                                    |
                                                    AlumnoRepositoryAdapter -> Spring Data JPA -> H2
```

## Tecnologías

- Java 21
- Spring Boot 3.5.3 (Spring Web, Spring Data JPA, Validation)
- H2 en memoria
- OpenAPI 3 + springdoc + Swagger UI
- Redoc (bundle local, sin CDN)
- JUnit 5 + Mockito (+ MockMvc para integración)
- Gradle 8.14 con wrapper (`./gradlew`)

## Estructura del proyecto

```text
alumnos-gradle/
├── build.gradle
├── settings.gradle
├── Dockerfile
├── README.md
├── gradlew
├── gradlew.bat
├── gradle/wrapper/       <- configuración del wrapper
└── src/
    ├── main/java/...     <- código fuente (arquitectura limpia)
    ├── main/resources/
    │   ├── application.yml
    │   └── static/
    │       ├── openapi.yaml                  <- especificación OpenAPI (fuente de verdad)
    │       ├── redoc.html                    <- carga /openapi.yaml
    │       └── vendor/redoc.standalone.js    <- Redoc offline
    └── test/java/...     <- tests unitarios y de integración
```

## Cómo ejecutar

```bash
# Requisito: Java 21
./gradlew bootRun
```

El servicio queda en `http://localhost:8080`.

## Cómo ejecutar tests

```bash
./gradlew test
```

(30 tests: 12 unitarios con Mockito + 18 de integración con MockMvc)

## Cómo construir

```bash
./gradlew clean build
```

Genera `build/libs/alumnos-service-1.0.0.jar` (ejecutable boot jar). Para ejecutar el jar:

```bash
java -jar build/libs/alumnos-service-1.0.0.jar
```

## Cómo ejecutar con Docker

```bash
docker build -t alumnos-service-gradle .
docker run -p 8080:8080 alumnos-service-gradle
```

El build es multi-stage: compila con `gradle:8-jdk21` y corre sobre `eclipse-temurin:21-jre` (imagen ligera).

## Cómo ejecutar con Docker Compose

```bash
docker compose up -d --build
docker compose ps
docker compose logs -f
docker compose down
```

El servicio queda en `http://localhost:8080`.

## Endpoints REST

```text
GET    /api/alumnos          -> 200  Lista de alumnos
GET    /api/alumnos/{id}     -> 200 | 404
POST   /api/alumnos          -> 201 | 400 | 409
PUT    /api/alumnos/{id}     -> 200 | 400 | 404 | 409
DELETE /api/alumnos/{id}     -> 204 | 404
```

Ejemplo de body (POST y PUT):

```json
{
  "nombre": "Juan",
  "apellido": "Perez",
  "email": "juan.perez@duocuc.cl",
  "codigo": "jperez"
}
```

Los errores devuelven un cuerpo `ApiError`:

```json
{ "status": 404, "error": "Not Found", "message": "Alumno con id 99 no encontrado" }
```

## Swagger UI

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger UI está configurado para usar la especificación `/openapi.yaml` (fuente de verdad).

## OpenAPI

La especificación completa se encuentra en:

```text
http://localhost:8080/openapi.yaml
```

Describe endpoints, parámetros, request bodies, responses, códigos HTTP, modelos, ejemplos y errores.

## Redoc

Redoc usa la misma especificación `/openapi.yaml` (sin duplicar endpoints):

```text
http://localhost:8080/redoc
```

El bundle de Redoc está incluido en el repositorio (`static/vendor/`), por lo que funciona sin conexión a Internet.

## Consola H2

```text
http://localhost:8080/h2-console
```

Datos de conexión:

| Campo         | Valor                     |
|---------------|---------------------------|
| JDBC URL      | `jdbc:h2:mem:alumnosdb`   |
| User Name     | `sa`                      |
| Password      | *(vacío)*                 |

Al arrancar se crean las tablas automáticamente (`ddl-auto: create-drop`) y se cargan 5 alumnos de prueba.

## Equipo
-Ignacio (Duoc uc) - taller DevOps - agosto 2026