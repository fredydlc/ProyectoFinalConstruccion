package com.epiis.sportmanager.domain.model.valueobjects;

import java.util.UUID;

/**
 * Identificador unico de un equipo dentro de una categoria.
 *
 * <p>Value Object inmutable basado en UUID.</p>
 */
public record EquipoId(UUID valor) {

    public EquipoId {
        if (valor == null) {
            throw new IllegalArgumentException("EquipoId no puede ser nulo");
        }
    }

    public static EquipoId generar() {
        return new EquipoId(UUID.randomUUID());
    }

    public static EquipoId de(UUID valor) {
        return new EquipoId(valor);
    }

    public static EquipoId de(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("EquipoId no puede ser nulo");
        }
        return new EquipoId(UUID.fromString(valor));
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
