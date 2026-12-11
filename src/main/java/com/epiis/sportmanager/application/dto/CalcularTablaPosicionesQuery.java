package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;

import java.util.Objects;

/**
 * Query de entrada para {@code CalcularTablaPosicionesUseCase}.
 *
 * <p>Solicita el recalculo de la tabla de posiciones de una categoria
 * concreta. El caso de uso aplica los resultados oficiales
 * persistidos a las posiciones de cada equipo usando
 * {@code ReglaPuntuacion}.</p>
 *
 * @param categoriaId categoria cuyo recalcular.
 * @param deporte deporte de la categoria (para seleccionar la regla).
 */
public record CalcularTablaPosicionesQuery(
    CategoriaId categoriaId,
    Deporte deporte
) {
    public CalcularTablaPosicionesQuery {
        Objects.requireNonNull(categoriaId, "categoriaId");
        Objects.requireNonNull(deporte, "deporte");
    }
}
