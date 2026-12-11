package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.Deporte;

import java.util.Objects;

/**
 * Comando de entrada para {@code IncorporarDisciplinaUseCase}.
 *
 * <p>Solicita el registro de una nueva implementacion de
 * {@code ReglaPuntuacion}. La implementacion se identifica por el
 * nombre cualificado de la clase; el caso de uso la carga por
 * reflexion y la registra en {@code ReglaPuntuacionFactory}.</p>
 *
 * <p>Alternativamente, el comando puede recibir directamente una
 * instancia de {@code ReglaPuntuacion} cuando el modulo de la nueva
 * disciplina esta en el classpath (path preferido en FASE 3 con
 * configuracion Spring).</p>
 *
 * @param deporte disciplina a registrar.
 * @param claseImplementacion nombre cualificado de la clase que
 *                            implementa {@code ReglaPuntuacion}.
 */
public record IncorporarDisciplinaCommand(
    Deporte deporte,
    String claseImplementacion
) {
    public IncorporarDisciplinaCommand {
        Objects.requireNonNull(deporte, "deporte");
        if (claseImplementacion == null || claseImplementacion.isBlank()) {
            throw new IllegalArgumentException(
                "claseImplementacion no puede ser vacia");
        }
    }
}
