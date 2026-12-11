package com.epiis.sportmanager.application.usecase;

import com.epiis.sportmanager.application.dto.MarcadorVivoDTO;
import com.epiis.sportmanager.application.dto.PublicarMarcadorVivoCommand;
import com.epiis.sportmanager.application.ports.in.PublicarMarcadorVivoUseCase;
import com.epiis.sportmanager.application.ports.out.PublicadorVivo;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioResultadosEnVivo;
import com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementacion del caso de uso {@code PublicarMarcadorVivo}.
 *
 * <p>Actualiza el marcador en vivo de un partido y publica el evento
 * al bus de eventos. La publicacion en vivo es el camino critico de
 * P-05 (Cap. I Tabla 1): tolerar fallos transitorios del bus sin
 * degradar la experiencia del publico.</p>
 *
 * <p>Estrategia de resiliencia (TC-03 del Cap. III):</p>
 * <ol>
 *   <li>Actualiza el agregado {@link ResultadoEnVivo} — emite evento
 *       {@code ResultadoMarcadorActualizado}.</li>
 *   <li>Persiste el agregado via {@code RepositorioResultadosEnVivo.guardar}
 *       (patron Outbox: el evento se persiste en la misma transaccion ACID).</li>
 *   <li>Publica el marcador via {@link PublicadorVivo}: el adaptador
 *       FASE 3 aplica Resilience4j Circuit Breaker sobre este puerto.
 *       Si RabbitMQ o el WebSocket gateway fallan, el circuito abre y
 *       las publicaciones se encolan en el Outbox hasta recuperarse.</li>
 * </ol>
 *
 * <p>La idempotencia por {@code correlationId} se garantiza en el
 * consumidor (control P-04 Tabla 5 Cap. III): si el mismo evento se
 * publica dos veces por reintento, el receptor lo descarta.</p>
 */
public final class PublicarMarcadorVivoUseCaseImpl
    implements PublicarMarcadorVivoUseCase {

    private static final Logger log =
        Logger.getLogger(PublicarMarcadorVivoUseCaseImpl.class.getName());

    private final RepositorioResultadosEnVivo repositorioVivo;
    private final RepositorioPartidos repositorioPartidos;
    private final PublicadorVivo publicadorVivo;

    public PublicarMarcadorVivoUseCaseImpl(
        RepositorioResultadosEnVivo repositorioVivo,
        RepositorioPartidos repositorioPartidos,
        PublicadorVivo publicadorVivo) {
        this.repositorioVivo = Objects.requireNonNull(repositorioVivo);
        this.repositorioPartidos = Objects.requireNonNull(repositorioPartidos);
        this.publicadorVivo = Objects.requireNonNull(publicadorVivo);
    }

    @Override
    public MarcadorVivoDTO ejecutar(PublicarMarcadorVivoCommand command) {
        Objects.requireNonNull(command, "command");

        // 1. Recupera el resultado en vivo existente o lo crea si no existe.
        ResultadoEnVivo vivo = repositorioVivo.buscarPorPartido(command.partidoId())
            .orElseGet(() -> crearNuevoResultadoEnVivo(command.partidoId()));

        // 2. Actualiza el marcador: emite evento ResultadoMarcadorActualizado.
        Marcador nuevoMarcador = command.marcador();
        vivo.actualizarMarcador(nuevoMarcador, command.correlationId());

        // 3. Persiste (Outbox): el evento queda en el log append-only.
        repositorioVivo.guardar(vivo);

        // 4. Publica al portal publico via WebSocket con Circuit Breaker.
        //    Si el publicador falla, el evento ya esta persistido y se
        //    reprocesara asincronamente desde el Outbox. La publicacion
        //    en vivo nunca debe perder el marcador ya persistido (TC-03).
        try {
            publicadorVivo.publicarMarcador(command.partidoId(), nuevoMarcador);
        } catch (RuntimeException ex) {
            log.log(Level.WARNING, "Fallo al publicar marcador en vivo del partido "
                + command.partidoId() + " (" + nuevoMarcador.golesLocal() + "-"
                + nuevoMarcador.golesVisitante() + "). El evento queda en Outbox "
                + "para reintento: " + ex.getMessage());
        }

        // 5. Devuelve DTO con el instante del ultimo evento emitido.
        Instant actualizadoEn = vivo.eventos().stream()
            .map(EventoDominio::ocurridoEn)
            .reduce((first, second) -> second)
            .orElse(Instant.now());

        return new MarcadorVivoDTO(
            command.partidoId(),
            nuevoMarcador.golesLocal(),
            nuevoMarcador.golesVisitante(),
            actualizadoEn);
    }

    private ResultadoEnVivo crearNuevoResultadoEnVivo(
        com.epiis.sportmanager.domain.model.valueobjects.PartidoId partidoId) {
        Partido partido = repositorioPartidos.buscarPorId(partidoId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Partido no encontrado: " + partidoId));
        Deporte deporte = partido.deporte();
        // La verificacion de soporte del deporte la realiza ReglaPuntuacionFactory
        // en el caso de uso CalcularTablaPosiciones. Aqui solo se crea el
        // resultado en vivo; si el deporte no tiene regla, el calculo de
        // posiciones fallara mas tarde, pero la publicacion en vivo no se bloquea.
        return ResultadoEnVivo.crear(partidoId, deporte);
    }
}
