package com.epiis.sportmanager.domain.model.events;

import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;

import java.time.Instant;

/**
 * Contrato comun de todos los eventos de dominio emitidos por los
 * agregados de SportManager.
 *
 * <p>Los eventos de dominio modelan hechos relevantes del negocio ya
 * ocurridos (past tense): {@code ResultadoOficialPublicado},
 * {@code ResultadoMarcadorActualizado}, {@code ResultadoRevocado}.
 * Son inmutables y portan un {@link CorrelationId} para trazabilidad
 * de extremo a extremo.</p>
 *
 * <p>El agregado emisor los acumula en una lista interna hasta que el
 * caso de uso los publica al bus de eventos (patron Outbox) en la
 * misma transaccion ACID que la persistencia, garantizando entrega al
 * menos una vez sin doble publicacion (control P-04 de la Tabla 5).</p>
 */
public interface EventoDominio {

    CorrelationId correlationId();

    Instant ocurridoEn();

    String tipo();

    default String nombreTipo() {
        return getClass().getSimpleName();
    }
}
