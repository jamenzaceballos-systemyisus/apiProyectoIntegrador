# Sistema de Gestión de Torneos Deportivos Universitarios

**Institución Universitaria Antonio José Camacho (UNIAJC)**  
**Asignatura:** Programación V

API REST en Spring Boot para administrar torneos deportivos universitarios (equipos, jugadores, inscripciones, partidos, resultados, y tabla de posiciones).

## Tecnologías y características principales

- **Java 17** y **Spring Boot 4.1.2**
- **Arquitectura Hexagonal** (`domain`, `application`, `infrastructure`)
- **Base de datos:** PostgreSQL (Neon) con Spring Data JPA
- **Seguridad:** Spring Security + JWT (`ROLE_ADMIN`, `ROLE_ARBITRO`, `ROLE_ESTUDIANTE`)
- **Caché:** Spring Cache con **Redis** (`tablaPosiciones`, `torneos`, `roles`)
- **Tareas programadas:** `@Scheduled` para inicio/cierre automático de torneos y limpieza de caché
- **Mensajería:** RabbitMQ (`torneos.exchange`, colas de partidos, inscripciones y auditoría)
- **Documentación y pruebas:** Swagger/OpenAPI y pruebas unitarias con JUnit 5 + Mockito

## Estructura del proyecto

```text
src/main/java/com/example/torneosdeportivosuniversitarios/
├── domain/
│   ├── model/              # Modelos de dominio, enums y eventos
│   ├── service/            # Servicios de dominio (cálculo de tabla y estados de torneo)
│   └── exception/          # Excepciones de negocio
├── application/
│   ├── port/in/            # Casos de uso
│   ├── port/out/           # Puertos hacia persistencia, tokens, caché y mensajería
│   └── services/           # Implementación de casos de uso
└── infrastructure/
    ├── adapter/in/
    │   ├── rest/           # Controladores, DTOs, mappers y manejo global de errores
    │   ├── scheduler/      # Cron jobs (TorneoCronJobAdapter)
    │   └── messaging/      # Consumidor RabbitMQ (RabbitMQEventConsumer)
    ├── adapter/out/
    │   ├── persistence/    # Entidades JPA, repositorios, mappers y adaptadores
    │   ├── messaging/      # Publicador RabbitMQ
    │   └── cache/          # Adaptador de limpieza de caché
    ├── security/           # Filtro JWT, proveedor de tokens y SecurityConfig
    └── config/             # RedisConfig, RabbitMQConfig, SchedulingConfig, OpenApiConfig, DataInitializer
```

## Tareas programadas (Cron)

Definidas en [TorneoCronJobAdapter.java](file:///src/main/java/com/example/torneosdeportivosuniversitarios/infrastructure/adapter/in/scheduler/TorneoCronJobAdapter.java) y configurables desde [application.yaml](file:///src/main/resources/application.yaml):

- **Inicio automático:** pasa torneos `PLANIFICADO` a `EN_CURSO` cuando llega `fecha_inicio`.
- **Cierre automático:** pasa torneos `EN_CURSO` a `FINALIZADO` cuando vence `fecha_fin`.
- **Limpieza de caché:** limpia las cachés de Redis de forma preventiva.

## Colas AMQP (RabbitMQ)

Configurado en [RabbitMQConfig.java](file:///src/main/java/com/example/torneosdeportivosuniversitarios/infrastructure/config/RabbitMQConfig.java):

- **Exchange:** `torneos.exchange` (`TopicExchange`)
- **Colas:**
  - `torneos.partidos.queue` (`torneos.partido.resultado`)
  - `torneos.inscripciones.queue` (`torneos.inscripcion.nueva`)
  - `torneos.auditoria.queue` (`torneos.#`)

## Caché con Redis

Configurado en [RedisConfig.java](file:///src/main/java/com/example/torneosdeportivosuniversitarios/infrastructure/config/RedisConfig.java) con TTL de 10 minutos y serialización JSON para:

- `tablaPosiciones` (se invalida al registrar resultados o modificar torneos)
- `torneos` (consulta por ID)
- `roles`

## Seguridad y roles

- **Públicos:** `POST /api/auth/registro`, `POST /api/auth/login`, `/swagger-ui/**`
  - El registro público siempre crea usuarios con `ROLE_ESTUDIANTE`. Solo un ADMIN autenticado (enviando su JWT) puede registrar usuarios con otro rol (por ejemplo, árbitros) o vincularlos a un jugador existente.
- **`ROLE_ADMIN`:** gestión de roles, torneos, equipos, jugadores, programación de partidos y automatizaciones.
- **`ROLE_ARBITRO`:** registro de marcadores en `PUT /api/partidos/{id}/registrar-resultado`.
- **`ROLE_ESTUDIANTE`:** registro, consulta de torneos/tablas, creación de **su propio** jugador (queda vinculado a su cuenta; solo uno) e inscripción **de ese jugador** en torneos.
- Usuario inicial creado en [DataInitializer.java](file:///src/main/java/com/example/torneosdeportivosuniversitarios/infrastructure/config/DataInitializer.java): `admin` / `admin123`.

## Ejecución local

Requisitos: Java 17, Redis en `localhost:6379` y RabbitMQ en `localhost:5672` (opcional si se desactiva el auto-startup).

```bash
./mvnw spring-boot:run
```

- **Puerto:** `9098`
- **Swagger UI:** `http://localhost:9098/swagger-ui.html`
- **Script SQL:** [schema.sql](file:///src/main/resources/schema.sql)

Pruebas unitarias:

```bash
./mvnw test
```

## Credenciales para autenticarse
{
    "username": "admin",
    "password": "admin123"
}