package com.epiis.sportmanager.domain.model.valueobjects;

import java.util.UUID;

/**
 * Identificador unico de un resultado (oficial o en vivo).
 *
 * <p>Value Object inmutable basado en UUID. Se distingue de
 * {@link PartidoId} porque un mismo partido puede tener un
 * {@code ResultadoEnVivo} mutable y, tras el cierre, un
 * {@code ResultadoOficial} inmutable con identificadores distintos.</p>
 */
public record ResultadoId(UUID valor) {

    public ResultadoId {
        if (valor == null) {
            throw new IllegalArgumentException("ResultadoId no puede ser nulo");
        }
    }

    public static ResultadoId generar() {
        return new ResultadoId(UUID.randomUUID());
    }

    public static ResultadoId de(UUID valor) {
        return new ResultadoId(valor);
    }

    public static ResultadoId de(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("ResultadoId no puede ser nulo");
        }
        return new ResultadoId(UUID.fromString(valor));
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
