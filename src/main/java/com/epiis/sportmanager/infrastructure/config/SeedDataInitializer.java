package com.epiis.sportmanager.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Siembra idempotente de datos de demostracion.
 *
 * <p>Se ejecuta al arrancar la aplicacion y solo inserta registros que
 * aun no existen ({@code ON CONFLICT DO NOTHING}), por lo que puede
 * ejecutarse en cada reinicio sin duplicar informacion. Incluye:</p>
 * <ul>
 *   <li>Cuatro usuarios, uno por rol del caso (clave BCrypt).</li>
 *   <li>Una categoria de futbol con cuatro equipos.</li>
 *   <li>Partidos finalizados con resultado oficial (para la tabla de
 *       posiciones) y partidos de prueba sin resultado.</li>
 * </ul>
 *
 * <p>Se desactiva con el perfil {@code test} para no interferir en
 * pruebas de integracion.</p>
 */
@Component
@Profile("!test")
public class SeedDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDataInitializer.class);

    static final UUID CATEGORIA_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    static final UUID EQUIPO_ALPHA = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    static final UUID EQUIPO_BETA = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");
    static final UUID EQUIPO_GAMMA = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000003");
    static final UUID EQUIPO_DELTA = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000004");
    static final UUID PARTIDO_ALPHA_BETA = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000001");
    static final UUID PARTIDO_GAMMA_DELTA = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000002");
    static final UUID PARTIDO_EN_VIVO = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000003");
    static final UUID PARTIDO_SIN_RESULTADO = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000004");
    static final UUID RESULTADO_ALPHA_BETA = UUID.fromString("cccccccc-0000-0000-0000-000000000001");
    static final UUID RESULTADO_GAMMA_DELTA = UUID.fromString("cccccccc-0000-0000-0000-000000000002");
    static final UUID CORRELACION_1 = UUID.fromString("dddddddd-0000-0000-0000-000000000001");
    static final UUID CORRELACION_2 = UUID.fromString("dddddddd-0000-0000-0000-000000000002");

    static final UUID CATEGORIA_VOLEY_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    static final UUID EQUIPO_VOLEY_1 = UUID.fromString("aaaaaaaa-1111-0000-0000-000000000001");
    static final UUID EQUIPO_VOLEY_2 = UUID.fromString("aaaaaaaa-1111-0000-0000-000000000002");
    static final UUID PARTIDO_VOLEY_1 = UUID.fromString("bbbbbbbb-1111-0000-0000-000000000001");
    static final UUID PARTIDO_VOLEY_2 = UUID.fromString("bbbbbbbb-1111-0000-0000-000000000002");
    static final UUID RESULTADO_VOLEY_1 = UUID.fromString("cccccccc-1111-0000-0000-000000000001");
    static final UUID CORRELACION_VOLEY_1 = UUID.fromString("dddddddd-1111-0000-0000-000000000001");

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public SeedDataInitializer(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        sembrarUsuarios();
        sembrarDatosFutbol();
        sembrarDatosVoleibol();
        log.info("Datos demo disponibles: usuarios organizador/arbitro/delegado/publico, "
            + "categorias {} (FUTBOL) y {} (VOLEIBOL)", CATEGORIA_ID, CATEGORIA_VOLEY_ID);
    }

    private void sembrarUsuarios() {
        crearUsuario("e0000000-0000-0000-0000-000000000001",
            "organizador", "admin123", "ORGANIZADOR");
        crearUsuario("e0000000-0000-0000-0000-000000000002",
            "arbitro", "arbitro123", "ARBITRO");
        crearUsuario("e0000000-0000-0000-0000-000000000003",
            "delegado", "delegado123", "DELEGADO");
        crearUsuario("e0000000-0000-0000-0000-000000000004",
            "publico", "publico123", "PUBLICO");
    }

    private void crearUsuario(String id, String username, String password, String rol) {
        jdbcTemplate.update(
            "INSERT INTO usuarios (id, username, password_hash, rol, activo, creado_en) "
                + "VALUES (?, ?, ?, ?, TRUE, ?) ON CONFLICT (username) DO NOTHING",
            UUID.fromString(id),
            username,
            passwordEncoder.encode(password),
            rol,
            Timestamp.from(Instant.now()));
    }

    private void sembrarDatosFutbol() {
        Instant ahora = Instant.now();

        jdbcTemplate.update(
            "INSERT INTO categorias (id, nombre, deporte, maximo_equipos, abierta) "
                + "VALUES (?, ?, 'FUTBOL', 8, TRUE) ON CONFLICT DO NOTHING",
            CATEGORIA_ID, "Primera Division Futbol");

        crearEquipo(EQUIPO_ALPHA, "Alpha FC", "Delegado Alpha");
        crearEquipo(EQUIPO_BETA, "Beta FC", "Delegado Beta");
        crearEquipo(EQUIPO_GAMMA, "Gamma FC", "Delegado Gamma");
        crearEquipo(EQUIPO_DELTA, "Delta FC", "Delegado Delta");

        crearPartido(PARTIDO_ALPHA_BETA, EQUIPO_ALPHA, EQUIPO_BETA,
            ahora.minus(10, ChronoUnit.DAYS), "FINALIZADO", 2, 1);
        crearPartido(PARTIDO_GAMMA_DELTA, EQUIPO_GAMMA, EQUIPO_DELTA,
            ahora.minus(9, ChronoUnit.DAYS), "FINALIZADO", 1, 1);
        crearPartido(PARTIDO_EN_VIVO, EQUIPO_ALPHA, EQUIPO_GAMMA,
            ahora.plus(1, ChronoUnit.DAYS), "PROGRAMADO", 0, 0);
        // Partido finalizado SIN resultado oficial: ideal para probar
        // POST /api/resultados/oficiales y ver el efecto en la tabla.
        crearPartido(PARTIDO_SIN_RESULTADO, EQUIPO_GAMMA, EQUIPO_ALPHA,
            ahora.minus(8, ChronoUnit.DAYS), "FINALIZADO", 3, 0);

        crearResultadoOficial(RESULTADO_ALPHA_BETA, PARTIDO_ALPHA_BETA,
            2, 1, CORRELACION_1, ahora.minus(10, ChronoUnit.DAYS));
        crearResultadoOficial(RESULTADO_GAMMA_DELTA, PARTIDO_GAMMA_DELTA,
            1, 1, CORRELACION_2, ahora.minus(9, ChronoUnit.DAYS));
    }

    private void sembrarDatosVoleibol() {
        Instant ahora = Instant.now();

        jdbcTemplate.update(
            "INSERT INTO categorias (id, nombre, deporte, maximo_equipos, abierta) "
                + "VALUES (?, ?, 'VOLEIBOL', 8, TRUE) ON CONFLICT DO NOTHING",
            CATEGORIA_VOLEY_ID, "Liga Superior Voleibol");

        jdbcTemplate.update(
            "INSERT INTO equipos (id, categoria_id, nombre, delegado, activo) "
                + "VALUES (?, ?, ?, ?, TRUE) ON CONFLICT DO NOTHING",
            EQUIPO_VOLEY_1, CATEGORIA_VOLEY_ID, "Voley Norte", "Delegado Norte");
        jdbcTemplate.update(
            "INSERT INTO equipos (id, categoria_id, nombre, delegado, activo) "
                + "VALUES (?, ?, ?, ?, TRUE) ON CONFLICT DO NOTHING",
            EQUIPO_VOLEY_2, CATEGORIA_VOLEY_ID, "Voley Sur", "Delegado Sur");

        jdbcTemplate.update(
            "INSERT INTO partidos (id, equipo_local_id, equipo_visitante_id, categoria_id, "
                + "deporte, programado_para, estado, marcador_local, marcador_visitante) "
                + "VALUES (?, ?, ?, ?, 'VOLEIBOL', ?, 'FINALIZADO', 3, 2) ON CONFLICT DO NOTHING",
            PARTIDO_VOLEY_1, EQUIPO_VOLEY_1, EQUIPO_VOLEY_2, CATEGORIA_VOLEY_ID,
            Timestamp.from(ahora.minus(3, ChronoUnit.DAYS)));
        jdbcTemplate.update(
            "INSERT INTO partidos (id, equipo_local_id, equipo_visitante_id, categoria_id, "
                + "deporte, programado_para, estado, marcador_local, marcador_visitante) "
                + "VALUES (?, ?, ?, ?, 'VOLEIBOL', ?, 'PROGRAMADO', 0, 0) ON CONFLICT DO NOTHING",
            PARTIDO_VOLEY_2, EQUIPO_VOLEY_2, EQUIPO_VOLEY_1, CATEGORIA_VOLEY_ID,
            Timestamp.from(ahora.plus(2, ChronoUnit.HOURS)));

        jdbcTemplate.update(
            "INSERT INTO resultados_oficiales (id, partido_id, deporte, marcador_local, "
                + "marcador_visitante, correlation_id, publicado_en, version) "
                + "VALUES (?, ?, 'VOLEIBOL', 3, 2, ?, ?, 0) ON CONFLICT DO NOTHING",
            RESULTADO_VOLEY_1, PARTIDO_VOLEY_1, CORRELACION_VOLEY_1,
            Timestamp.from(ahora.minus(3, ChronoUnit.DAYS)));
    }

    private void crearEquipo(UUID id, String nombre, String delegado) {
        jdbcTemplate.update(
            "INSERT INTO equipos (id, categoria_id, nombre, delegado, activo) "
                + "VALUES (?, ?, ?, ?, TRUE) ON CONFLICT DO NOTHING",
            id, CATEGORIA_ID, nombre, delegado);
    }

    private void crearPartido(UUID id, UUID local, UUID visitante, Instant programado,
                              String estado, int golesLocal, int golesVisitante) {
        jdbcTemplate.update(
            "INSERT INTO partidos (id, equipo_local_id, equipo_visitante_id, categoria_id, "
                + "deporte, programado_para, estado, marcador_local, marcador_visitante) "
                + "VALUES (?, ?, ?, ?, 'FUTBOL', ?, ?, ?, ?) ON CONFLICT DO NOTHING",
            id, local, visitante, CATEGORIA_ID, Timestamp.from(programado),
            estado, golesLocal, golesVisitante);
    }

    private void crearResultadoOficial(UUID id, UUID partidoId, int golesLocal,
                                       int golesVisitante, UUID correlationId,
                                       Instant publicadoEn) {
        jdbcTemplate.update(
            "INSERT INTO resultados_oficiales (id, partido_id, deporte, marcador_local, "
                + "marcador_visitante, correlation_id, publicado_en, version) "
                + "VALUES (?, ?, 'FUTBOL', ?, ?, ?, ?, 0) ON CONFLICT DO NOTHING",
            id, partidoId, golesLocal, golesVisitante, correlationId,
            Timestamp.from(publicadoEn));
    }
}
