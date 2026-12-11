package com.epiis.sportmanager.domain.model.valueobjects;

import java.util.UUID;

/**
 * Identificador de correlacion para trazabilidad de extremo a extremo.
 *
 * <p>Value Object inmutable basado en UUID. Se propaga desde el
 * adaptador primario (REST Controller) hasta los adaptadores
 * secundarios (RepositorioResultados, BusEventos, PublicadorVivo)
 * y se incluye en cada {@link com.epiis.sportmanager.domain.model.events.EventoDominio}
 * emitido, conforme al requerimiento de observabilidad del Cap. III
 * (logs estructurados con correlation ID).</p>
 *
 * <p>El caso de prueba TC-03 del Cap. III verifica la idempotencia
 * por correlation ID en el consumidor del bus de eventos.</p>
 */
public record CorrelationId(UUID valor) {

    public CorrelationId {
        if (valor == null) {
            throw new IllegalArgumentException("CorrelationId no puede ser nulo");
        }
    }

    public static CorrelationId generar() {
        return new CorrelationId(UUID.randomUUID());
    }

    public static CorrelationId de(UUID valor) {
        return new CorrelationId(valor);
    }

    public static CorrelationId de(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("CorrelationId no puede ser nulo");
        }
        return new CorrelationId(UUID.fromString(valor));
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
