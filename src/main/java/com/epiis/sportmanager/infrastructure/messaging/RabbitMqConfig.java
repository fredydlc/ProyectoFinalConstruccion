package com.epiis.sportmanager.infrastructure.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Configuracion RabbitMQ (Cap. III §3.4 - comunicacion async).
 *
 * <p>Define el exchange {@code sportmanager.eventos} (direct, durable) y
 * las colas para cada tipo de evento. Las colas son durables para
 * sobrevivir reinicios del broker; el ack es manual para garantizar
 * procesamiento al menos una vez.</p>
 */
@Configuration
public class RabbitMqConfig {

    @Value("${sportmanager.rabbitmq.exchange}")
    private String exchange;

    @Value("${sportmanager.rabbitmq.routing-key-resultado-oficial}")
    private String routingKeyResultadoOficial;

    @Value("${sportmanager.rabbitmq.routing-key-marcador-vivo}")
    private String routingKeyMarcadorVivo;

    @Value("${sportmanager.rabbitmq.queue-resultado-oficial}")
    private String queueResultadoOficial;

    @Value("${sportmanager.rabbitmq.queue-marcador-vivo}")
    private String queueMarcadorVivo;

    @Bean
    public DirectExchange sportmanagerExchange() {
        return new DirectExchange(exchange, true, false);
    }

    @Bean
    public Queue queueResultadoOficial() {
        return QueueBuilder.durable(queueResultadoOficial).build();
    }

    @Bean
    public Queue queueMarcadorVivo() {
        return QueueBuilder.durable(queueMarcadorVivo).build();
    }

    @Bean
    public Binding bindingResultadoOficial(Queue queueResultadoOficial,
                                            DirectExchange sportmanagerExchange) {
        return BindingBuilder.bind(queueResultadoOficial)
            .to(sportmanagerExchange)
            .with(routingKeyResultadoOficial);
    }

    @Bean
    public Binding bindingMarcadorVivo(Queue queueMarcadorVivo,
                                        DirectExchange sportmanagerExchange) {
        return BindingBuilder.bind(queueMarcadorVivo)
            .to(sportmanagerExchange)
            .with(routingKeyMarcadorVivo);
    }

    /**
     * Convierte los eventos de dominio a JSON.
     *
     * <p>Los eventos del dominio son clases de Java puro sin anotaciones
     * Jackson y exponen sus datos mediante metodos {@code campo()}, no
     * mediante getters JavaBean. Por eso se habilita la visibilidad de
     * campos, manteniendo el dominio libre de dependencias externas.</p>
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = JsonMapper.builder()
            .visibility(PropertyAccessor.FIELD, Visibility.ANY)
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();
        return new Jackson2JsonMessageConverter(mapper);
    }
}
