package com.epiis.sportmanager.application.ports.out;

import com.epiis.sportmanager.domain.model.events.EventoDominio;

import java.util.List;

/**
 * Puerto de salida: bus de eventos para publicacion asincrona.
 *
 * <p>Abstrae el adaptador RabbitMQ (FASE 3). La publicacion al bus es
 * asincrona y se realiza mediante el patron Outbox: los eventos se
 * persisten en la misma transaccion ACID que el agregado, y un
 * procesador dedicado los publica al bus garantizando entrega al
 * menos una vez.</p>
 *
 * <p>La idempotencia por {@code correlationId} (control P-04 Tabla 5
 * del Cap. III) se implementa en el consumidor, no en el productor:
 * cada evento portador del mismo {@code correlationId} se descarta
 * por el receptor, evitando doble procesamiento ante reintentos.</p>
 *
 * <p>Vinculado al caso de prueba TC-03 del Cap. III: publicacion en
 * vivo sobrevive a fallo transitorio del bus de eventos.</p>
 */
public interface BusEventos {

    /**
     * Publica una lista de eventos de dominio al bus.
     *
     * <p>La implementacion RabbitMQ usa {@code publisher confirms} para
     * garantizar que el mensaje reachedo el broker; si el broker esta
     * caido, el procesador Outbox reintentara la publicacion con
     * backoff exponencial.</p>
     *
     * @param eventos eventos a publicar; nunca {@code null} ni vacio.
     */
    void publicar(List<EventoDominio> eventos);
}
