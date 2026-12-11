package com.epiis.sportmanager.domain.model.valueobjects;

import java.util.UUID;

/**
 * Identificador unico de un partido dentro del campeonato.
 *
 * <p>Value Object inmutable basado en UUID. Su tipado fuerte evita
 * confusiones con otros identificadores (EquipoId, CategoriaId,
 * ResultadoId) en firmas de metodos del dominio.</p>
 */
public record PartidoId(UUID valor) {

    public PartidoId {
        if (valor == null) {
            throw new IllegalArgumentException("PartidoId no puede ser nulo");
        }
    }

    public static PartidoId generar() {
        return new PartidoId(UUID.randomUUID());
    }

    public static PartidoId de(UUID valor) {
        return new PartidoId(valor);
    }

    public static PartidoId de(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("PartidoId no puede ser nulo");
        }
        return new PartidoId(UUID.fromString(valor));
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
