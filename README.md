# SportManager — Caso 07 (IS-388)

Implementación modernizada de la plataforma de gestión de campeonatos **SportManager**,
basada estrictamente en el informe técnico de los Capítulos I–IV del Trabajo Final del
curso **Construcción y Evolución de Software (IS-388)**.

## Stack tecnológico

| Componente          | Tecnología                                  |
|---------------------|---------------------------------------------|
| Lenguaje            | Java 21 (records, sealed classes, pattern matching) |
| Framework           | Spring Boot 3.2.5                           |
| Base de datos       | PostgreSQL (FASE 3)                         |
| Mensajería          | RabbitMQ (FASE 3)                           |
| Seguridad           | JWT + OAuth2 (FASE 3)                       |
| Resiliencia         | Resilience4j (FASE 3)                       |
| Empaquetado         | Docker + docker-compose (FASE 4)            |

> El núcleo de dominio (paquete `com.epiis.sportmanager.domain`) **no depende de Spring
> ni de ninguna librería externa**: es Java 21 puro. La separación refleja el diagrama
> TO-BE Hexagonal del Capítulo II del informe.

## Árbol del proyecto

```
sportmanager/
├── pom.xml                                            # Maven + Spring Boot 3.2.5 + JaCoCo coverage gate
├── Dockerfile                                         # Multi-stage build (Cap. III Figura 4 Gate 6)
├── docker-compose.yml                                 # PostgreSQL + RabbitMQ + app (Cap. III §3.4)
├── .dockerignore
├── .gitignore
├── .github/workflows/ci-cd.yml                        # Pipeline 6 gates + staging + canary
├── README.md                                          # Este archivo
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── application.yml                        # PostgreSQL + RabbitMQ + JWT + Resilience4j
    │   │   └── schema.sql                             # Esquema append-only + Outbox + usuarios
    │   └── java/com/epiis/sportmanager/
    │       ├── SportManagerApplication.java
    │       ├── domain/                                # ═══ FASE 1: NÚCLEO DE DOMINIO ═══
    │       │   ├── DemoDominio.java                   # Demo FASE 1
    │       │   ├── DemoAplicacion.java                # Demo FASE 2 (con fake adapters)
    │       │   ├── exceptions/                        # 6 excepciones
    │       │   └── model/{aggregates,valueobjects,events,reglas}
    │       ├── application/                           # ═══ FASE 2: APLICACIÓN ═══
    │       │   ├── ports/{in,out}/                    # 4 use case + 6 output ports
    │       │   ├── dto/                               # 9 DTOs (records Java 21)
    │       │   ├── mapper/                            # 2 mappers
    │       │   └── usecase/                           # 4 implementaciones
    │       └── infrastructure/                        # ═══ FASE 3: INFRAESTRUCTURA ═══
    │           ├── config/SecurityConfig.java
    │           ├── web/                               # 4 REST controllers + GlobalExceptionHandler
    │           ├── persistence/{entity,repository,adapter}  # 7 entities + 5 JPA + 4 adapters
    │           ├── messaging/                         # RabbitMQ + OutboxEventPublisher
    │           ├── websocket/                         # WebSocket + Circuit Breaker
    │           └── security/                          # JWT + Rol + Filter
    └── test/java/com/epiis/sportmanager/              # ═══ FASE 4: TESTING ═══
        ├── domain/model/aggregates/ResultadoOficialTest.java       # TC-01 (6 tests)
        ├── domain/model/reglas/ReglaPuntuacionLspTest.java         # TC-02 (11 tests)
        └── application/usecase/
            ├── RegistrarResultadoOficialUseCaseTest.java           # TC-01 integration (4 tests)
            ├── PublicarMarcadorVivoUseCaseTest.java                # TC-03 (4 tests)
            └── CalcularTablaPosicionesUseCaseTest.java             # P-03 (3 tests)
```

## Cumplimiento arquitectural (Cap. II del informe)

| Principio / Patrón | Aplicación concreta en FASE 1 |
|---|---|
| **OCP + DIP** (Cap. II §2.1) | `ResultadoService` y `PosicionService` (FASE 2) dependerán de `ReglaPuntuacion` (abstracción), no de implementaciones concretas. `ReglaPuntuacionFactory` es el único punto que conoce el catálogo. |
| **LSP** (Cap. II §2.1) | `Resultado` es `sealed` con `permits ResultadoEnVivo, ResultadoOficial`. Ambos subtipos satisfacen el contrato del supertype (`publicar()` → estado observable + trazable). `ResultadoOficial` refuerza la postcondición con irreversibilidad. |
| **Factory** (Cap. II §2.2) | `ReglaPuntuacionFactory.crear(Deporte)` encapsula la instanciación. `registrar(ReglaPuntuacion)` permite incorporar disciplinas sin modificar consumidores. |
| **Strategy** (Cap. II §2.2) | `ReglaPuntuacion` es una familia de algoritmos intercambiables. `FutbolReglaPuntuacion` y `VoleibolReglaPuntuacion` modelan reglas estructuralmente distintas. |
| **Adapter** (Cap. II §2.2) | DESCARTADO en FASE 1 — se reabre en FASE 3 si se integra streaming externo. |
| **Regla de dependencia** (Cap. II §2.3) | `domain.*` no importa Spring ni JPA. Compila con `javac` puro. |
| **Restricción de negocio** (Caso) | `ResultadoOficial.actualizarMarcador()` lanza `ResultadoOficialInmutableException`. `ResultadoOficial.publicar()` es one-shot (lanza `ResultadoYaPublicadoException`). |
| **Event Sourcing + CorrelationId** (Cap. III §3.4) | Cada evento porta `CorrelationId` y `Instant`. `Resultado.extraerEventos()` los prepara para el patrón Outbox (FASE 3). |
| **Bloqueo optimista** (Cap. III §3.4) | `Version` incrementa en cada mutación. El repositorio append-only (FASE 3) validará la versión esperada. |

## Casos de prueba cubiertos por DemoDominio y DemoAplicacion

| ID | Escenario | Demo | Verificación |
|---|---|---|---|
| TC-01 | Publicación irreversible de `ResultadoOficial` | DemoDominio + DemoAplicacion | `ResultadoYaPublicadoException` y `ResultadoOficialInmutableException` lanzadas; evento `ResultadoOficialPublicado` emitido |
| TC-02 | LSP al incorporar TENIS | DemoDominio (registro directo) + DemoAplicacion (registro por reflexión vía use case) | `TenisReglaPuntuacion` registrada sin tocar consumidores; `calcular(6-4)` devuelve `Puntos[1,0]` |
| TC-03 | Publicación en vivo sobrevive a fallo del bus | DemoAplicacion | 3 actualizaciones de marcador → 3 publicaciones WebSocket + eventos persistidos en Outbox |
| P-03 | Cálculo unificado de tabla de posiciones | DemoAplicacion | `CalcularTablaPosicionesUseCase` usa `ReglaPuntuacion.calcular()` sin duplicar lógica |

## Cómo construir y ejecutar

### Opción A — Sin Maven (verificación rápida de dominio + aplicación)

Requiere JDK 21 en el PATH (o `JAVA_HOME` apuntando a un JDK 21):

```bash
# Compilar capa de dominio + aplicación (Java puro, sin Spring)
mkdir -p target/classes
find src/main/java/com/epiis/sportmanager/domain \
     src/main/java/com/epiis/sportmanager/application \
     -name "*.java" > sources.txt
javac -d target/classes --release 21 @sources.txt

# Ejecutar demo FASE 1 (solo dominio)
java -cp target/classes com.epiis.sportmanager.domain.DemoDominio

# Ejecutar demo FASE 2 (use cases con fake adapters)
java -cp target/classes com.epiis.sportmanager.domain.DemoAplicacion
```

### Opción B — Con Maven (build completo Spring Boot)

```bash
mvn clean compile          # Compila todas las clases (incluyendo SportManagerApplication)
mvn test                   # Ejecuta tests JUnit (FASE 4) + JaCoCo coverage gate >= 80% dominio
mvn verify                 # Tests + coverage check + package
mvn spring-boot:run        # Arranca la aplicación Spring Boot
mvn package                # Genera JAR ejecutable target/sportmanager-1.0.0.jar
```

### Opción C — Con Docker (entorno completo PostgreSQL + RabbitMQ + app)

```bash
# Build y arranque del entorno completo
docker-compose up -d --build

# Ver logs
docker-compose logs -f app

# Health check
curl http://localhost:8080/actuator/health

# Consola web de demostracion (login + tabla + health)
# Abrir en el navegador: http://localhost:8080/

# Tabla de posiciones (endpoint público)
curl "http://localhost:8080/api/categorias/11111111-1111-1111-1111-111111111111/tabla?deporte=FUTBOL"

# Detener y limpiar
docker-compose down
```

### Datos de demostración y autenticación JWT

Al arrancar, `SeedDataInitializer` siembra de forma **idempotente**
(`ON CONFLICT DO NOTHING`) una categoría de fútbol con cuatro equipos,
partidos y resultados oficiales. Usuarios disponibles (clave BCrypt):

| Usuario | Contraseña | Rol |
|---|---|---|
| `organizador` | `admin123` | ORGANIZADOR |
| `arbitro` | `arbitro123` | ARBITRO |
| `delegado` | `delegado123` | DELEGADO |
| `publico` | `publico123` | PUBLICO |

```bash
# 1) Login -> devuelve el JWT
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"arbitro","password":"arbitro123"}'

# 2) Consultar el rol del token
curl http://localhost:8080/api/auth/me -H "Authorization: Bearer <token>"

# 3) Registrar resultado oficial (rol ARBITRO)
curl -X POST http://localhost:8080/api/resultados/oficiales \
  -H "Content-Type: application/json" -H "Authorization: Bearer <token>" \
  -d '{"partidoId":"bbbbbbbb-0000-0000-0000-000000000004","golesLocal":3,"golesVisitante":0}'

# 4) Actualizar marcador en vivo (rol ARBITRO)
curl -X POST http://localhost:8080/api/partidos/bbbbbbbb-0000-0000-0000-000000000003/marcador-vivo \
  -H "Content-Type: application/json" -H "Authorization: Bearer <token>" \
  -d '{"golesLocal":2,"golesVisitante":1}'

# 5) Incorporar disciplina nueva en runtime (rol ORGANIZADOR, OCP/LSP)
curl -X POST http://localhost:8080/api/disciplinas \
  -H "Content-Type: application/json" -H "Authorization: Bearer <token>" \
  -d '{"deporte":"TENIS","claseImplementacion":"com.epiis.sportmanager.domain.model.reglas.TenisReglaPuntuacion"}'
```

Los eventos de dominio se publican a RabbitMQ
(`q.resultado.oficial.publicado`, `q.resultado.vivo.actualizado`) mediante
el patrón Outbox. La UI de RabbitMQ está en http://localhost:15672
(`sportmanager` / `sportmanager`).

### Opción D — Pipeline CI/CD (GitHub Actions)

El pipeline en `.github/workflows/ci-cd.yml` ejecuta automáticamente en
cada push o PR:

1. **Gate 1**: Compilación Maven
2. **Gate 2**: Tests unitarios + JaCoCo coverage gate (>= 80% dominio)
3. **Gate 3**: Tests de integración (Spring Boot Test)
4. **Gate 4**: SonarQube análisis estático
5. **Gate 5**: CodeQL SAST + dependencias CVE
6. **Gate 6**: Build imagen Docker etiquetada con SHA
7. **CD Staging**: Deploy blue-green + smoke tests + aprobación manual
8. **CD Producción**: Deploy canary 10% + observabilidad 15 min + rollback automático si KPI fuera de umbral

## Verificación de compilación

La capa de dominio compila limpiamente con JDK 21 puro (sin warnings relevantes):

```
javac -d target/classes --release 21 -Xlint:all @sources.txt
# 3 warnings benignos sobre campos no-transient en excepciones
# (records implementan Serializable por defecto; javac lint no lo reconoce)
# 0 errores
```

Salida esperada de `DemoDominio`:

```
[1] Factory + Strategy: reglas de puntuacion por deporte
    Disciplinas registradas: 2
    ...
[2] TC-01: ResultadoOficial inmutable tras publicacion
    ResultadoYaPublicadoException capturada: ...
    ResultadoOficialInmutableException capturada: ...
[3] ResultadoEnVivo: mutable durante el partido
    tras actualizacion 1-0: marcador=Marcador[golesLocal=1, golesVisitante=0], publicado=true, eventos=1
[4] TC-02: LSP al incorporar disciplina nueva (TENIS)
    reglaTenis.calcular(6-4) = Puntos[local=1, visitante=0]
    postcondicion no negativo: local=1, visitante=0 -> true
[5] Calculo de tabla de posiciones unificado contra ReglaPuntuacion
    Posicion Equipo A: J=1 G=1 E=0 P=0 pts=3
[6] Excepcion DeporteNoSoportadoException
    Excepcion capturada: Deporte TENIS enumerado pero sin implementacion...
```

## Próximas fases

| Fase | Contenido | Estado |
|---|---|---|
| **FASE 1** | Estructura del proyecto + Capa de Dominio | ✅ Completada |
| **FASE 2** | Capa de Aplicación: puertos de entrada (use cases), puertos de salida (repositorios), DTOs, mappers, orquestación de transacciones + patrón Outbox | ✅ Completada |
| **FASE 3** | Capa de Infraestructura: REST controllers, adaptadores JPA + PostgreSQL, RabbitMQ + Resilience4j (Circuit Breaker), JWT/OAuth2 RBAC | ✅ Completada |
| **FASE 4** | Calidad + DevOps: tests JUnit (TC-01/02/03), Dockerfile, docker-compose.yml, pipeline CI/CD GitHub Actions | ✅ Completada |

## Trazabilidad con el informe

Cada clase, interfaz y método del dominio utiliza exactamente la nomenclatura del
informe técnico:

- `ReglaPuntuacion` (Figura 3 derecha, Cap. II)
- `ReglaPuntuacionFactory` (Figura 3 derecha, Cap. II)
- `FutbolReglaPuntuacion`, `VoleibolReglaPuntuacion` (Cap. II §2.1 Aplicación 1)
- `Resultado` aggregate root con subtipos `ResultadoEnVivo` / `ResultadoOficial` (Cap. II §2.1 Aplicación 2)
- Eventos `ResultadoOficialPublicado`, `ResultadoMarcadorActualizado` (Cap. II §2.1)
- `CorrelationId` (Cap. III §3.4 — observabilidad)
- `Version` para bloqueo optimista (Cap. III §3.4 — control P-04)
