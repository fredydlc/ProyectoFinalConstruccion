-- ============================================================
-- SportManager - Esquema PostgreSQL (FASE 3)
-- Caso 07 - IS-388
-- ============================================================
-- Principios:
--   1. ResultadoOficial: tabla append-only con eventos versionados (P-04).
--   2. Outbox: tabla separada para publicacion asincrona de eventos.
--   3. Bloqueo optimista via @Version en todas las entidades mutables.
--   4. Auditoria: correlation_id y ocurrido_en en cada evento.
-- ============================================================

CREATE TABLE IF NOT EXISTS categorias (
    id              UUID PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    deporte         VARCHAR(20)  NOT NULL CHECK (deporte IN ('FUTBOL','VOLEIBOL','TENIS')),
    maximo_equipos  INTEGER      NOT NULL CHECK (maximo_equipos > 1),
    abierta         BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS equipos (
    id              UUID PRIMARY KEY,
    categoria_id    UUID NOT NULL REFERENCES categorias(id),
    nombre          VARCHAR(100) NOT NULL,
    delegado        VARCHAR(100) NOT NULL,
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_equipos_nombre UNIQUE (categoria_id, nombre)
);
CREATE INDEX IF NOT EXISTS idx_equipos_categoria ON equipos(categoria_id);

CREATE TABLE IF NOT EXISTS partidos (
    id                  UUID PRIMARY KEY,
    equipo_local_id     UUID NOT NULL REFERENCES equipos(id),
    equipo_visitante_id UUID NOT NULL REFERENCES equipos(id),
    categoria_id        UUID NOT NULL REFERENCES categorias(id),
    deporte             VARCHAR(20) NOT NULL,
    programado_para     TIMESTAMP NOT NULL,
    estado              VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADO'
                          CHECK (estado IN ('PROGRAMADO','EN_CURSO','FINALIZADO','SUSPENDIDO')),
    marcador_local      INTEGER NOT NULL DEFAULT 0,
    marcador_visitante  INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_partidos_categoria ON partidos(categoria_id);
CREATE INDEX IF NOT EXISTS idx_partidos_estado ON partidos(estado);

-- Tabla append-only para ResultadoOficial (P-04, Cap. III §3.4)
-- Una vez insertado, un resultado oficial NO se modifica: la restriccion
-- de negocio "no modificar resultados oficiales sin autorizacion ni historial"
-- se materializa como propiedad estructural del esquema.
CREATE TABLE IF NOT EXISTS resultados_oficiales (
    id                  UUID PRIMARY KEY,
    partido_id          UUID NOT NULL REFERENCES partidos(id),
    deporte             VARCHAR(20) NOT NULL,
    marcador_local      INTEGER NOT NULL CHECK (marcador_local >= 0),
    marcador_visitante  INTEGER NOT NULL CHECK (marcador_visitante >= 0),
    correlation_id      UUID NOT NULL,
    publicado_en        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_resultado_partido UNIQUE (partido_id)
);
CREATE INDEX IF NOT EXISTS idx_resultados_partido ON resultados_oficiales(partido_id);

-- Tabla mutable para ResultadoEnVivo (ciclo de vida acotado al partido)
CREATE TABLE IF NOT EXISTS resultados_en_vivo (
    id                  UUID PRIMARY KEY,
    partido_id          UUID NOT NULL REFERENCES partidos(id),
    deporte             VARCHAR(20) NOT NULL,
    marcador_local      INTEGER NOT NULL DEFAULT 0,
    marcador_visitante  INTEGER NOT NULL DEFAULT 0,
    publicado           BOOLEAN NOT NULL DEFAULT FALSE,
    revocado            BOOLEAN NOT NULL DEFAULT FALSE,
    version             BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_vivo_partido UNIQUE (partido_id)
);
CREATE INDEX IF NOT EXISTS idx_vivo_partido ON resultados_en_vivo(partido_id);

-- Tabla de posiciones (mutable con bloqueo optimista)
CREATE TABLE IF NOT EXISTS posiciones (
    equipo_id           UUID NOT NULL,
    categoria_id        UUID NOT NULL REFERENCES categorias(id),
    deporte             VARCHAR(20) NOT NULL,
    partidos_jugados    INTEGER NOT NULL DEFAULT 0,
    partidos_ganados    INTEGER NOT NULL DEFAULT 0,
    partidos_empatados  INTEGER NOT NULL DEFAULT 0,
    partidos_perdidos   INTEGER NOT NULL DEFAULT 0,
    puntos_a_favor      INTEGER NOT NULL DEFAULT 0,
    puntos_en_contra    INTEGER NOT NULL DEFAULT 0,
    puntos_tabla        INTEGER NOT NULL DEFAULT 0,
    version             BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (equipo_id, categoria_id)
);
CREATE INDEX IF NOT EXISTS idx_posiciones_categoria ON posiciones(categoria_id);

-- ============================================================
-- Tabla Outbox para publicacion transaccional de eventos (P-04)
-- Los eventos se insertan en la misma transaccion ACID que el
-- agregado; un procesador asincrono los publica al bus RabbitMQ.
-- Idempotencia por correlation_id: el consumidor descarta duplicados.
-- ============================================================
CREATE TABLE IF NOT EXISTS outbox_eventos (
    id              BIGSERIAL PRIMARY KEY,
    aggregate_type  VARCHAR(50)  NOT NULL,
    aggregate_id    UUID         NOT NULL,
    event_type      VARCHAR(80)  NOT NULL,
    payload         JSONB        NOT NULL,
    correlation_id  UUID         NOT NULL,
    ocurrido_en     TIMESTAMP    NOT NULL,
    publicado       BOOLEAN      NOT NULL DEFAULT FALSE,
    publicado_en    TIMESTAMP,
    intentos        INTEGER      NOT NULL DEFAULT 0,
    creado_en       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_outbox_no_publicado ON outbox_eventos(publicado) WHERE publicado = FALSE;
CREATE INDEX IF NOT EXISTS idx_outbox_correlation ON outbox_eventos(correlation_id);
CREATE INDEX IF NOT EXISTS idx_outbox_aggregate ON outbox_eventos(aggregate_type, aggregate_id);

-- ============================================================
-- Usuarios y roles para JWT/RBAC (Cap. III §3.4 - seguridad)
-- ============================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id              UUID PRIMARY KEY,
    username        VARCHAR(50) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    rol             VARCHAR(20) NOT NULL CHECK (rol IN ('ORGANIZADOR','ARBITRO','DELEGADO','PUBLICO')),
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
