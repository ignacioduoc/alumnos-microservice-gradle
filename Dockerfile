# Build stage: empaqueta el microservicio con Gradle dentro de la imagen.
FROM gradle:8-jdk21 AS build

WORKDIR /app

# Descarga dependencias primero (mejor cache de capas).
COPY build.gradle settings.gradle ./
RUN gradle --no-daemon dependencies

COPY src ./src
RUN gradle --no-daemon clean bootJar

# Runtime stage: solo JRE.
FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /app/build/libs/alumnos-service-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]