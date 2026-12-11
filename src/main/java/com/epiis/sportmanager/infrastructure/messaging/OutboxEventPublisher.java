package com.epiis.sportmanager.infrastructure.messaging;

import com.epiis.sportmanager.application.ports.out.BusEventos;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.events.ResultadoMarcadorActualizado;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;
import com.epiis.sportmanager.domain.model.events.ResultadoRevocado;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.infrastructure.persistence.entity.OutboxEventoEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.OutboxEventoJpaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Procesador asincrono del Outbox.
 *
 * <p>Lee periodicamente los eventos no publicados de la tabla
 * {@code outbox_eventos} y los envia al bus RabbitMQ via
 * {@link BusEventos}. Tras confirmar la publicacion, marca el evento
 * como publicado.</p>
 *
 * <p>Si la publicacion falla (broker caido, error de red), el evento
 * permanece {@code publicado=false} y se reintenta en el siguiente ciclo
 * con backoff exponencial implicito (controlado por el contador
 * {@code intentos}).</p>
 *
 * <p>Vinculado al caso de prueba TC-03 del Cap. III: la publicacion en
 * vivo sobrevive a fallos transitorios del bus porque los eventos
 * quedan persistidos en el Outbox y se reprocesan automaticamente.</p>
 */
@Component
@ConditionalOnProperty(name = "sportmanager.outbox.scheduler-enabled", havingValue = "true", matchIfMissing = true)
public class OutboxEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxEventPublisher.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final OutboxEventoJpaRepository outboxRepo;
    private final BusEventos busEventos;

    public OutboxEventPublisher(OutboxEventoJpaRepository outboxRepo, BusEventos busEventos) {
        this.outboxRepo = outboxRepo;
        this.busEventos = busEventos;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void procesarPendientes() {
        List<OutboxEventoEntity> pendientes = outboxRepo.findPendientes();
        if (pendientes.isEmpty()) {
            return;
        }
        log.debug("Procesando {} eventos pendientes del Outbox", pendientes.size());
        for (OutboxEventoEntity outbox : pendientes) {
            try {
                EventoDominio evento = desserializar(outbox);
                busEventos.publicar(List.of(evento));
                outboxRepo.marcarPublicado(outbox.getId(), Instant.now());
                log.info("Evento id={} tipo={} publicado al bus", outbox.getId(), outbox.getEventType());
            } catch (Exception ex) {
                outboxRepo.registrarIntentoFallido(outbox.getId());
                log.warn("Fallo publicando evento id={} intentos={} error={}",
                    outbox.getId(), outbox.getIntentos() + 1, ex.getMessage(), ex);
            }
        }
    }

    private EventoDominio desserializar(OutboxEventoEntity outbox) {
        JsonNode payload = leerPayload(outbox.getPayload());
        ResultadoId resultadoId = ResultadoId.de(outbox.getAggregateId());
        PartidoId partidoId = extraerPartidoId(payload, outbox);
        Deporte deporte = extraerDeporte(payload);
        Marcador marcador = Marcador.de(
            payload.path("marcadorLocal").asInt(0),
            payload.path("marcadorVisitante").asInt(0));
        CorrelationId correlationId = CorrelationId.de(outbox.getCorrelationId());

        return switch (outbox.getEventType()) {
            case "ResultadoOficialPublicado" -> new ResultadoOficialPublicado(
                resultadoId, partidoId, marcador, deporte, correlationId);
            case "ResultadoMarcadorActualizado" -> new ResultadoMarcadorActualizado(
                resultadoId, partidoId, marcador, deporte, correlationId);
            case "ResultadoRevocado" -> new ResultadoRevocado(
                resultadoId, partidoId, deporte, correlationId);
            default -> throw new IllegalStateException(
                "Tipo de evento desconocido: " + outbox.getEventType());
        };
    }

    private JsonNode leerPayload(String payload) {
        try {
            return JSON.readTree(payload);
        } catch (Exception ex) {
            throw new IllegalStateException(
                "Payload Outbox invalido: " + ex.getMessage(), ex);
        }
    }

    private PartidoId extraerPartidoId(JsonNode payload, OutboxEventoEntity outbox) {
        String partidoId = payload.path("partidoId").asText(null);
        if (partidoId == null || partidoId.isBlank()) {
            throw new IllegalStateException(
                "Evento Outbox id=" + outbox.getId() + " sin partidoId en el payload");
        }
        return PartidoId.de(partidoId);
    }

    private Deporte extraerDeporte(JsonNode payload) {
        String deporte = payload.path("deporte").asText(null);
        return (deporte == null || deporte.isBlank())
            ? Deporte.FUTBOL
            : Deporte.valueOf(deporte);
    }
}
