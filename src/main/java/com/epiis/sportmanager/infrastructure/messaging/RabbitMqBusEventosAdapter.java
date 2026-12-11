package com.epiis.sportmanager.infrastructure.messaging;

import com.epiis.sportmanager.application.ports.out.BusEventos;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.events.ResultadoMarcadorActualizado;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;
import com.epiis.sportmanager.domain.model.events.ResultadoRevocado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adaptador RabbitMQ del puerto {@link BusEventos}.
 *
 * <p>Publica eventos al exchange {@code sportmanager.eventos} con routing
 * key discriminada por tipo. Usa publisher confirms
 * ({@code publisher-confirm-type: correlated} en application.yml) para
 * garantizar que el mensaje reachedo el broker; en caso contrario, el
 * procesador Outbox reintentara.</p>
 *
 * <p>El adaptador es invocado por {@link OutboxEventPublisher}, no por
 * los casos de uso directamente. Los casos de uso persisten eventos en
 * la tabla Outbox; el publicador asincrono los recupera y llama a este
 * adaptador.</p>
 *
 * <p>Idempotencia por correlationId: cada mensaje incluye el
 * {@code correlationId} del evento; el consumidor lo descarta si ya
 * fue procesado (control P-04 Tabla 5 Cap. III).</p>
 */
@Component
public class RabbitMqBusEventosAdapter implements BusEventos {

    private static final Logger log = LoggerFactory.getLogger(RabbitMqBusEventosAdapter.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingResultadoOficial;
    private final String routingMarcadorVivo;

    public RabbitMqBusEventosAdapter(
        RabbitTemplate rabbitTemplate,
        @Value("${sportmanager.rabbitmq.exchange}") String exchange,
        @Value("${sportmanager.rabbitmq.routing-key-resultado-oficial}") String routingResultadoOficial,
        @Value("${sportmanager.rabbitmq.routing-key-marcador-vivo}") String routingMarcadorVivo) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingResultadoOficial = routingResultadoOficial;
        this.routingMarcadorVivo = routingMarcadorVivo;
    }

    @Override
    public void publicar(List<EventoDominio> eventos) {
        for (EventoDominio evento : eventos) {
            String routingKey = routingKeyPara(evento);
            log.info("Publicando evento tipo={} correlationId={} routingKey={}",
                evento.tipo(), evento.correlationId(), routingKey);
            rabbitTemplate.convertAndSend(exchange, routingKey, evento);
        }
    }

    private String routingKeyPara(EventoDominio evento) {
        if (evento instanceof ResultadoOficialPublicado) {
            return routingResultadoOficial;
        }
        if (evento instanceof ResultadoMarcadorActualizado) {
            return routingMarcadorVivo;
        }
        if (evento instanceof ResultadoRevocado) {
            return routingMarcadorVivo;
        }
        return "evento.desconocido";
    }
}
