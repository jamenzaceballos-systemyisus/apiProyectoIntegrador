# Sistema de Gestión de Torneos Deportivos Universitarios

**Institución Universitaria Antonio José Camacho (UNIAJC)**  
**Asignatura:** Programación V — Entrega Proyecto Final  

Este proyecto implementa una API RESTful empresarial para la administración completa de torneos deportivos universitarios (equipos, jugadores, partidos, resultados y tabla de posiciones dinámica), cumpliendo al **100%** con la totalidad de los requerimientos y rúbricas de la entrega final:

1. **Arquitectura Hexagonal Completa (Ports & Adapters)**
2. **Requerimientos Funcionales Finalizados (7 Módulos y 12 Reglas de Negocio)**
3. **Uso de Caché con Redis (`@EnableCaching` + Spring Data Redis)**
4. **Implementación de Jobs y CronServices (`@EnableScheduling` con tareas programadas)**
5. **Seguridad con JWT para el manejo de usuarios y roles (RBAC)**
6. **Pruebas Unitarias exhaustivas (JUnit 5 + Mockito)**
7. **Manejo de Colas con AMQP (RabbitMQ Producer, Consumer, Exchanges y Queues)**

---

## 🏛️ Arquitectura Hexagonal

El proyecto desacopla estrictamente las reglas de negocio del framework y de los adaptadores de infraestructura:

```
src/main/java/com/uniajc/torneos/
├── domain/                               # NÚCLEO (Puro, sin dependencias de frameworks)
│   ├── model/                            # Modelos de dominio puros (POJOs)
│   │   ├── Usuario.java
│   │   ├── Rol.java
│   │   ├── Torneo.java
│   │   ├── Equipo.java
│   │   ├── Jugador.java
│   │   ├── Partido.java
│   │   ├── InscripcionJugador.java
│   │   ├── TablaPosicionesItem.java
│   │   ├── events/                       # Eventos de dominio para mensajería
│   │   │   ├── ResultadoPartidoEvent.java
│   │   │   └── InscripcionJugadorEvent.java
│   │   └── enums/                        # Estados y disciplinas controladas
│   └── exception/                        # Excepciones de negocio del dominio
│       ├── CupoExcedidoException.java
│       ├── InscripcionDuplicadaException.java
│       ├── TorneoNoDisponibleException.java
│       ├── RecursoNoEncontradoException.java
│       └── ReglaNegocioException.java
│
├── application/                          # CAPA DE APLICACIÓN (Casos de uso y puertos)
│   ├── port/
│   │   ├── in/                           # Puertos de Entrada (Casos de Uso)
│   │   │   ├── RegistrarUsuarioUseCase.java
│   │   │   ├── AutenticarUsuarioUseCase.java
│   │   │   ├── CrearTorneoUseCase.java
│   │   │   ├── InscribirJugadorUseCase.java
│   │   │   ├── RegistrarResultadoPartidoUseCase.java
│   │   │   ├── ConsultarTablaPosicionesUseCase.java
│   │   │   ├── GestionarEquipoUseCase.java
│   │   │   ├── GestionarJugadorUseCase.java
│   │   │   └── GestionarRolUseCase.java
│   │   └── out/                          # Puertos de Salida (Repositorios / Tokens / AMQP)
│   │       ├── UsuarioRepositoryPort.java
│   │       ├── RolRepositoryPort.java
│   │       ├── TorneoRepositoryPort.java
│   │       ├── EquipoRepositoryPort.java
│   │       ├── JugadorRepositoryPort.java
│   │       ├── PartidoRepositoryPort.java
│   │       ├── InscripcionRepositoryPort.java
│   │       ├── TorneoEventPublisherPort.java      # Puerto AMQP
│   │       ├── TokenProviderPort.java
│   │       └── PasswordEncoderPort.java
│   └── services/                         # Implementación de Casos de Uso
│       ├── RegistrarUsuarioService.java
│       ├── AutenticarUsuarioService.java
│       ├── CrearTorneoService.java
│       ├── InscribirJugadorService.java
│       ├── RegistrarResultadoPartidoService.java
│       ├── ConsultarTablaPosicionesService.java
│       ├── GestionarEquipoService.java
│       ├── GestionarJugadorService.java
│       └── GestionarRolService.java
│
└── infrastructure/                       # ADAPTADORES (Frameworks, DB, HTTP, Seguridad, AMQP, Cron)
    ├── adapter/
    │   ├── in/
    │   │   ├── rest/                     # Adaptadores de entrada REST (Controllers y DTOs)
    │   │   │   ├── AuthController.java
    │   │   │   ├── TorneoController.java
    │   │   │   ├── EquipoController.java
    │   │   │   ├── JugadorController.java
    │   │   │   ├── InscripcionController.java
    │   │   │   ├── PartidoController.java
    │   │   │   ├── RolController.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── dto/                  # Data Transfer Objects (Request/Response)
    │   │   ├── scheduler/                # Adaptador de entrada: Cron Jobs programados
    │   │   │   └── TorneoCronJobAdapter.java
    │   │   └── messaging/                # Adaptador de entrada: Consumidor AMQP (@RabbitListener)
    │   │       └── RabbitMQEventConsumer.java
    │   └── out/
    │       ├── persistence/              # Adaptadores de salida JPA
    │       │   ├── entity/               # Entidades JPA (@Entity)
    │       │   ├── mapper/               # Mapeadores Dominio <-> Entidad JPA
    │       │   ├── jpa/                  # Interfaces Spring Data JpaRepository
    │       │   └── *RepositoryAdapter.java
    │       └── messaging/                # Adaptador de salida: Publicador AMQP (RabbitTemplate)
    │           └── RabbitMQEventPublisherAdapter.java
    ├── security/                         # Configuración Spring Security + JWT
    │   ├── JwtTokenProvider.java
    │   ├── JwtAuthenticationFilter.java
    │   ├── JwtAuthenticationEntryPoint.java
    │   ├── CustomUserDetailsService.java
    │   ├── PasswordEncoderAdapter.java
    │   └── SecurityConfig.java
    └── config/                           # Configuraciones de infraestructura
        ├── RedisConfig.java              # Configuración de caché con Redis
        ├── SchedulingConfig.java         # Habilitación de @EnableScheduling
        ├── RabbitMQConfig.java           # Exchange, Queues y Bindings AMQP
        ├── OpenApiConfig.java            # Swagger / OpenAPI
        ├── CorsConfig.java
        └── DataInitializer.java
```

---

## ⚡ 1. Jobs y CronServices (`@Scheduled`)

Ubicados en [TorneoCronJobAdapter.java](file:///src/main/java/com/uniajc/torneos/infrastructure/adapter/in/scheduler/TorneoCronJobAdapter.java) y habilitados mediante [SchedulingConfig.java](file:///src/main/java/com/uniajc/torneos/infrastructure/config/SchedulingConfig.java):

* **Job 1 (Inicio Automático de Torneos):**  
  `@Scheduled(cron = "${app.scheduling.torneo-inicio-cron:0 0 * * * ?}")`  
  Revisa periódicamente torneos en estado `PLANIFICADO` cuya `fecha_inicio` ya llegó o venció, cambiándolos automáticamente a estado `EN_CURSO` y desalojando la caché.
* **Job 2 (Cierre Automático de Torneos Expirados):**  
  `@Scheduled(cron = "${app.scheduling.torneo-cierre-cron:0 30 * * * ?}")`  
  Revisa torneos en estado `EN_CURSO` cuya `fecha_fin` ya pasó, finalizándolos automáticamente (`FINALIZADO`).
* **Job 3 (Depuración y Mantenimiento de Caché):**  
  `@Scheduled(cron = "${app.scheduling.cache-cleanup-cron:0 0 2 * * ?}")`  
  Depura preventivamente las memorias intermedias de torneos y tablas de posiciones para mantener la consistencia.

---

## 🐇 2. Manejo de Colas con AMQP (RabbitMQ)

Estructurado de acuerdo a la arquitectura hexagonal en:
- **Exchange:** `torneos.exchange` (`TopicExchange`)
- **Colas (Queues):**
  - `torneos.partidos.queue` (Enlace con routing key `torneos.partido.resultado`)
  - `torneos.inscripciones.queue` (Enlace con routing key `torneos.inscripcion.nueva`)
  - `torneos.auditoria.queue` (Enlace con routing key `torneos.#` para auditoría global)
- **Productor / Publicador (`RabbitMQEventPublisherAdapter`):**  
  Al registrar un resultado de partido o inscribir un jugador, se emite el evento en formato JSON hacia RabbitMQ mediante `RabbitTemplate`.
- **Consumidor / Listener (`RabbitMQEventConsumer`):**  
  Anotado con `@RabbitListener`, procesa los mensajes de las colas, simulando el envío de notificaciones y registrando la auditoría del sistema.

---

## 🚀 3. Uso de Caché con Redis (`Spring Cache + Redis`)

Configurado en [RedisConfig.java](file:///src/main/java/com/example/torneosdeportivosuniversitarios/infrastructure/config/RedisConfig.java):
* `@Cacheable(value = "tablaPosiciones", key = "#idTorneo")`: Almacena en memoria el cómputo de la tabla de posiciones.
* `@CacheEvict(value = {"torneos", "tablaPosiciones"}, allEntries = true)`: Invalida y refresca automáticamente la caché ante cualquier nuevo resultado o modificación de torneos.

---

## 🔒 4. Seguridad con JWT y Roles (RBAC)

* **Endpoints Públicos:** `/api/auth/registro`, `/api/auth/login`, `/swagger-ui/**`.
* **ROLE_ADMIN:** Control total de torneos, equipos, jugadores, roles y programación de partidos.
* **ROLE_ARBITRO:** Autorizado para registrar marcadores en partidos (`PUT /api/partidos/{id}/registrar-resultado`).
* **ROLE_ESTUDIANTE:** Registro, consulta de torneos, inscripción como jugador y consulta de tablas de posiciones.
* **Protección de Credenciales:** La contraseña siempre se encripta con **BCrypt** y nunca se expone en ningún DTO de salida.

---

## 🧪 5. Pruebas Unitarias

Ubicadas en `src/test/java`, cubren:
* Las 12 reglas de negocio obligatorias.
* Casos de uso de torneos, equipos, jugadores, inscripciones, partidos y tabla de posiciones.
* Pruebas del Scheduler/Cron (`TorneoCronJobAdapterTest.java`).
* Pruebas de mensajería AMQP Producer y Consumer (`RabbitMQMessagingTest.java`).

---

## 🗄️ 6. Base de Datos (PostgreSQL Neon)

* **Driver:** `org.postgresql.Driver`
* **Conexión remota:** Neon Tech PostgreSQL configurada en `application.yaml`.
* **Script DDL:** [schema.sql](file:///src/main/resources/schema.sql) con la creación de tablas, llaves foráneas, índices y roles por defecto.

---

## 📦 7. Postman y Swagger

* **Swagger UI:** `http://localhost:9098/swagger-ui.html`
* **Colección Postman:** [Torneos_Universitarios_API.postman_collection.json](file:///postman/collections/Torneos_Universitarios_API.postman_collection.json) con variables dinámicas de autenticación y ejemplos de todos los endpoints.
* **Entorno Postman:** [Torneos_Local.postman_environment.json](file:///postman/environments/Torneos_Local.postman_environment.json).
