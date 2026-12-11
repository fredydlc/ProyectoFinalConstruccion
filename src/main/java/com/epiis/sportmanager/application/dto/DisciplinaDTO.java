package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.Deporte;

import java.util.Objects;

/**
 * DTO de salida del caso de uso {@code IncorporarDisciplina}.
 *
 * <p>Confirma el registro de la nueva disciplina en la fabrica e
 * informa cuantas reglas estan disponibles tras la incorporacion.</p>
 */
public record DisciplinaDTO(
    Deporte deporte,
    String claseImplementacion,
    int totalReglasRegistradas
) {
    public DisciplinaDTO {
        Objects.requireNonNull(deporte, "deporte");
        if (claseImplementacion == null || claseImplementacion.isBlank()) {
            throw new IllegalArgumentException(
                "claseImplementacion no puede ser vacia");
        }
    }
}
