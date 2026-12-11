package com.epiis.sportmanager.domain.model.valueobjects;

import java.util.UUID;

/**
 * Identificador unico de una categoria dentro de un campeonato.
 *
 * <p>Value Object inmutable basado en UUID.</p>
 */
public record CategoriaId(UUID valor) {

    public CategoriaId {
        if (valor == null) {
            throw new IllegalArgumentException("CategoriaId no puede ser nulo");
        }
    }

    public static CategoriaId generar() {
        return new CategoriaId(UUID.randomUUID());
    }

    public static CategoriaId de(UUID valor) {
        return new CategoriaId(valor);
    }

    public static CategoriaId de(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("CategoriaId no puede ser nulo");
        }
        return new CategoriaId(UUID.fromString(valor));
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
