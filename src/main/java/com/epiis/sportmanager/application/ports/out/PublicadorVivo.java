package com.epiis.sportmanager.application.ports.out;

import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

/**
 * Puerto de salida: publicador de marcadores en vivo via WebSocket.
 *
 * <p>Adaptador especializado para la publicacion en vivo que el portal
 * publico consume via WebSocket fan-out. La publicacion en vivo es
 * el camino critico de P-05 (Tabla 1 del Cap. I): tolerar fallos
 * transitorios del bus de eventos sin degradar la experiencia del
 * publico.</p>
 *
 * <p>La implementacion (FASE 3) aplicara Resilience4j Circuit Breaker
 * sobre este puerto: si RabbitMQ o el gateway WebSocket fallan
 * repetidamente, el circuito abre y las publicaciones se encolan en
 * el Outbox hasta que el circuito se recupere.</p>
 */
public interface PublicadorVivo {

    /**
     * Publica un marcador actualizado a los suscriptores del partido.
     *
     * @param partidoId partido cuyo marcador se actualiza.
     * @param marcador marcador actual.
     */
    void publicarMarcador(PartidoId partidoId, Marcador marcador);
}
