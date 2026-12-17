# Eventos UPeU — API de gestión de eventos universitarios

API REST para gestionar los eventos de la Universidad Peruana Unión: creación de eventos y fechas, inscripción de estudiantes, control de asistencia, pagos y reportes. La usa el frontend en Angular [EventosUpeuFrontend](https://github.com/DayronAR/EventosUpeuFrontend).

Proyecto individual del curso de Lenguajes de Programación 2, UPeU campus Juliaca (2025).

## Qué hace

- Inicio de sesión y registro con **JWT** y roles (administrador, coordinador, estudiante) usando Spring Security.
- Gestión de eventos, fechas de evento e inscripciones.
- Registro de asistencia de los estudiantes.
- Métodos de pago por evento y registro de pagos.
- Reportes, registro de actividad (log) y carga de archivos.

## Tecnologías

Java · Spring Boot (Web, Data JPA, Security, Validation) · JWT (jjwt) · MapStruct · Lombok · MySQL · Maven

## Cómo correrlo

1. Crea una base de datos MySQL y configura la conexión en `src/main/resources/application.properties`.
2. Ejecuta:

```bash
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080`.
