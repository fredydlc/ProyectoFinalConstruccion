package com.epiis.sportmanager.infrastructure.websocket;

import com.epiis.sportmanager.application.ports.out.PublicadorVivo;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptador WebSocket del puerto {@link PublicadorVivo} con
 * Resilience4j Circuit Breaker + Retry.
 *
 * <p>Publica marcadores en vivo a los suscriptores del portal publico
 * via WebSocket fan-out (topic {@code /topic/partido/{partidoId}}).</p>
 *
 * <p>Resiliencia (Cap. III §3.4 - control P-05 Tabla 5):</p>
 * <ul>
 *   <li>{@code @CircuitBreaker} abre tras 50% de fallos en ventana de
 *       20 llamadas; permanece abierto 30s antes de pasar a half-open.</li>
 *   <li>{@code @Retry} reintenta 3 veces con backoff exponencial si el
 *       WebSocket gateway falla transitoriamente.</li>
 *   <li>Si el circuito esta abierto, las publicaciones se descartan
 *       silenciosamente: el evento ya esta persistido en el Outbox y
 *       se reprocesara cuando el circuito se recupere (TC-03).</li>
 * </ul>
 */
@Component
public class WebSocketPublicadorVivoAdapter implements PublicadorVivo {

    private static final Logger log = LoggerFactory.getLogger(WebSocketPublicadorVivoAdapter.class);

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketPublicadorVivoAdapter(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @CircuitBreaker(name = "publicadorVivoCB", fallbackMethod = "fallbackPublicar")
    @Retry(name = "publicadorVivoRetry")
    public void publicarMarcador(PartidoId partidoId, Marcador marcador) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("partidoId", partidoId.toString());
        payload.put("golesLocal", marcador.golesLocal());
        payload.put("golesVisitante", marcador.golesVisitante());
        payload.put("actualizadoEn", java.time.Instant.now().toString());

        String destination = "/topic/partido/" + partidoId;
        messagingTemplate.convertAndSend(destination, payload);
        log.debug("Marcador publicado via WebSocket a {}: {}-{}",
            destination, marcador.golesLocal(), marcador.golesVisitante());
    }

    /**
     * Fallback del Circuit Breaker: cuando el circuito esta abierto,
     * las publicaciones se descartan silenciosamente.
     *
     * <p>El evento ya fue persistido en el Outbox por el caso de uso;
     * cuando el circuito se recupere, el procesador Outbox reprocesara
     * los eventos pendientes y la publicacion al WebSocket se reanudara.</p>
     */
    @SuppressWarnings("unused")
    public void fallbackPublicar(PartidoId partidoId, Marcador marcador, Throwable ex) {
        log.warn("Circuit Breaker abierto: marcador {}-{} para partido {} descartado al WebSocket. "
            + "El evento persistira en Outbox y se reprocesara al recuperar el circuito. Error: {}",
            marcador.golesLocal(), marcador.golesVisitante(), partidoId, ex.getMessage());
    }
}
